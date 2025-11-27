package com.cyberguardian.app.ml

import android.content.Context
import com.cyberguardian.app.domain.model.AnalysisResult
import com.cyberguardian.app.domain.model.SeverityLevel
import com.cyberguardian.app.domain.model.ToxicityScores
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.tensorflow.lite.Interpreter
import java.io.FileInputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.MappedByteBuffer
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max

@Singleton
class MLAnalyzer @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private var toxicityInterpreter: Interpreter? = null
    private var sentimentInterpreter: Interpreter? = null
    private val tokenizer = SimpleTokenizer()

    init {
        loadModels()
    }

    private fun loadModels() {
        try {
            toxicityInterpreter = Interpreter(loadModelFile("toxicity_model.tflite"))
            sentimentInterpreter = Interpreter(loadModelFile("sentiment_model.tflite"))
        } catch (e: Exception) {
            // Models not found - will use fallback heuristics
        }
    }

    private fun loadModelFile(filename: String): MappedByteBuffer {
        val fileDescriptor = context.assets.openFd(filename)
        val inputStream = FileInputStream(fileDescriptor.fileDescriptor)
        val fileChannel = inputStream.channel
        val startOffset = fileDescriptor.startOffset
        val declaredLength = fileDescriptor.declaredLength
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength)
    }

    suspend fun analyze(text: String, sensitivityLevel: Float): AnalysisResult = withContext(Dispatchers.Default) {
        val toxicityScores = analyzeToxicity(text)
        val sentiment = analyzeSentiment(text)
        val offenseScore = computeOffenseScore(toxicityScores, sentiment, sensitivityLevel)
        val severityLevel = determineSeverity(offenseScore)
        val type = determineType(toxicityScores)
        val needsCloudEnhancement = offenseScore in 0.4f..0.6f

        AnalysisResult(
            offenseScore = offenseScore,
            sentiment = sentiment,
            toxicityScores = toxicityScores,
            severityLevel = severityLevel,
            type = type,
            needsCloudEnhancement = needsCloudEnhancement
        )
    }

    private fun analyzeToxicity(text: String): ToxicityScores {
        return if (toxicityInterpreter != null) {
            runToxicityModel(text)
        } else {
            // Fallback heuristic-based analysis
            heuristicToxicityAnalysis(text)
        }
    }

    private fun runToxicityModel(text: String): ToxicityScores {
        val inputBuffer = preprocessText(text)
        val outputArray = Array(1) { FloatArray(6) }
        
        toxicityInterpreter?.run(inputBuffer, outputArray)
        
        val scores = outputArray[0]
        return ToxicityScores(
            toxic = scores[0],
            severeToxic = scores[1],
            insult = scores[2],
            harassment = scores[3],
            threat = scores[4],
            hateSpeech = scores[5]
        )
    }

    private fun heuristicToxicityAnalysis(text: String): ToxicityScores {
        val lowerText = text.lowercase()
        
        val toxicKeywords = listOf("hate", "stupid", "idiot", "dumb", "loser", "ugly")
        val severeKeywords = listOf("kill", "die", "death", "hurt")
        val insultKeywords = listOf("stupid", "idiot", "moron", "fool", "dumb")
        val harassmentKeywords = listOf("stalk", "follow", "watch", "obsess")
        val threatKeywords = listOf("kill", "hurt", "attack", "destroy", "harm")
        val hateKeywords = listOf("hate", "racist", "sexist", "bigot")

        fun countMatches(keywords: List<String>) = 
            keywords.count { lowerText.contains(it) }.toFloat() / keywords.size

        return ToxicityScores(
            toxic = countMatches(toxicKeywords),
            severeToxic = countMatches(severeKeywords),
            insult = countMatches(insultKeywords),
            harassment = countMatches(harassmentKeywords),
            threat = countMatches(threatKeywords),
            hateSpeech = countMatches(hateKeywords)
        )
    }

    private fun analyzeSentiment(text: String): Float {
        return if (sentimentInterpreter != null) {
            runSentimentModel(text)
        } else {
            heuristicSentimentAnalysis(text)
        }
    }

    private fun runSentimentModel(text: String): Float {
        val inputBuffer = preprocessText(text)
        val outputArray = Array(1) { FloatArray(1) }
        
        sentimentInterpreter?.run(inputBuffer, outputArray)
        
        return outputArray[0][0]
    }

    private fun heuristicSentimentAnalysis(text: String): Float {
        val lowerText = text.lowercase()
        val negativeWords = listOf("bad", "terrible", "awful", "hate", "worst", "horrible")
        val positiveWords = listOf("good", "great", "love", "best", "awesome", "wonderful")
        
        val negativeCount = negativeWords.count { lowerText.contains(it) }
        val positiveCount = positiveWords.count { lowerText.contains(it) }
        
        return when {
            negativeCount > positiveCount -> -0.5f
            positiveCount > negativeCount -> 0.5f
            else -> 0f
        }
    }

    private fun preprocessText(text: String): ByteBuffer {
        val tokens = tokenizer.tokenize(text)
        val maxLen = 128
        val buffer = ByteBuffer.allocateDirect(maxLen * 4).order(ByteOrder.nativeOrder())
        
        tokens.take(maxLen).forEach { buffer.putFloat(it.toFloat()) }
        while (buffer.position() < maxLen * 4) {
            buffer.putFloat(0f)
        }
        
        buffer.rewind()
        return buffer
    }

    private fun computeOffenseScore(
        toxicity: ToxicityScores,
        sentiment: Float,
        sensitivityLevel: Float
    ): Float {
        val maxToxicity = maxOf(
            toxicity.toxic,
            toxicity.severeToxic,
            toxicity.insult,
            toxicity.harassment,
            toxicity.threat,
            toxicity.hateSpeech
        )
        
        val avgToxicity = (toxicity.toxic + toxicity.severeToxic + toxicity.insult +
                toxicity.harassment + toxicity.threat + toxicity.hateSpeech) / 6f
        
        val sentimentFactor = if (sentiment < 0) 1.2f else 1.0f
        
        val baseScore = (maxToxicity * 0.6f + avgToxicity * 0.4f) * sentimentFactor
        
        return (baseScore * (0.5f + sensitivityLevel * 0.5f)).coerceIn(0f, 1f)
    }

    private fun determineSeverity(offenseScore: Float): SeverityLevel {
        return when {
            offenseScore >= 0.75f -> SeverityLevel.HIGH
            offenseScore >= 0.40f -> SeverityLevel.MEDIUM
            else -> SeverityLevel.LOW
        }
    }

    private fun determineType(toxicity: ToxicityScores): String {
        val scores = mapOf(
            "toxic" to toxicity.toxic,
            "severe_toxic" to toxicity.severeToxic,
            "insult" to toxicity.insult,
            "harassment" to toxicity.harassment,
            "threat" to toxicity.threat,
            "hate_speech" to toxicity.hateSpeech
        )
        
        return scores.maxByOrNull { it.value }?.key ?: "unknown"
    }

    fun cleanup() {
        toxicityInterpreter?.close()
        sentimentInterpreter?.close()
    }
}

class SimpleTokenizer {
    private val vocab = mutableMapOf<String, Int>()
    private var nextId = 1

    fun tokenize(text: String): List<Int> {
        return text.lowercase()
            .split(Regex("\\W+"))
            .filter { it.isNotEmpty() }
            .map { word ->
                vocab.getOrPut(word) { nextId++ }
            }
    }
}
