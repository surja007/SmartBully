package com.cyberguardian.app.ml

import android.content.Context
import android.content.res.AssetManager
import com.cyberguardian.app.domain.model.SeverityLevel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

class MLAnalyzerTest {

    @Mock
    private lateinit var context: Context

    @Mock
    private lateinit var assetManager: AssetManager

    private lateinit var mlAnalyzer: MLAnalyzer

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Mockito.`when`(context.assets).thenReturn(assetManager)
        mlAnalyzer = MLAnalyzer(context)
    }

    @Test
    fun `analyze toxic message returns high severity`() = runTest {
        val toxicMessage = "I hate you and I will hurt you"
        val result = mlAnalyzer.analyze(toxicMessage, 0.5f)

        assertTrue(result.offenseScore > 0.5f)
        assertTrue(result.severityLevel == SeverityLevel.HIGH || result.severityLevel == SeverityLevel.MEDIUM)
    }

    @Test
    fun `analyze normal message returns low severity`() = runTest {
        val normalMessage = "Hello, how are you doing today?"
        val result = mlAnalyzer.analyze(normalMessage, 0.5f)

        assertTrue(result.offenseScore < 0.4f)
        assertEquals(SeverityLevel.LOW, result.severityLevel)
    }

    @Test
    fun `higher sensitivity increases offense score`() = runTest {
        val message = "You are stupid"
        
        val lowSensitivity = mlAnalyzer.analyze(message, 0.2f)
        val highSensitivity = mlAnalyzer.analyze(message, 0.9f)

        assertTrue(highSensitivity.offenseScore > lowSensitivity.offenseScore)
    }

    @Test
    fun `borderline cases need cloud enhancement`() = runTest {
        val message = "You're not very smart"
        val result = mlAnalyzer.analyze(message, 0.5f)

        if (result.offenseScore in 0.4f..0.6f) {
            assertTrue(result.needsCloudEnhancement)
        }
    }
}
