package com.example.core

import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class GeminiFailureClassifierTest {
    @Test
    fun appCheckRejectionIsIdentified() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("App Check token rejected with HTTP 403")
        )
        assertEquals(GeminiFailureKind.APP_CHECK, result.kind)
    }

    @Test
    fun quotaErrorsAreIdentified() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("RESOURCE_EXHAUSTED: quota exceeded (429)")
        )
        assertEquals(GeminiFailureKind.QUOTA, result.kind)
    }

    @Test
    fun networkErrorsAreIdentified() {
        val result = GeminiFailureClassifier.classify(IOException("network is unreachable"))
        assertEquals(GeminiFailureKind.NETWORK, result.kind)
    }

    @Test
    fun serverErrorsAreIdentified() {
        val result = GeminiFailureClassifier.classify(IllegalStateException("service unavailable 503"))
        assertEquals(GeminiFailureKind.SERVER, result.kind)
    }

    @Test
    fun safetyBlockedPromptsAreIdentified() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("PromptBlockedException: safety filter")
        )
        assertEquals(GeminiFailureKind.SAFETY_BLOCKED, result.kind)
    }

    @Test
    fun stoppedResponsesDueToTokenLimitAreIdentified() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("ResponseStoppedException: MAX_TOKENS")
        )
        assertEquals(GeminiFailureKind.OUTPUT_LIMIT, result.kind)
    }

    @Test
    fun genericForbiddenResponseIsNotMisclassifiedAsAppCheck() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("Permission denied with HTTP 403")
        )
        assertEquals(GeminiFailureKind.AUTHENTICATION, result.kind)
    }

    @Test
    fun appCheckFailureMessageIncludesActiveKeySource() {
        val result = GeminiFailureClassifier.classify(
            IllegalStateException("App Check token rejected with HTTP 403"),
            appCheckSource = "BuildConfig.RECAPTCHA_SITE_KEY (...ABC123)"
        )
        org.junit.Assert.assertTrue(result.messageFa.contains("BuildConfig.RECAPTCHA_SITE_KEY (...ABC123)"))
    }

    @Test
    fun safeLogDoesNotIncludeExceptionMessage() {
        val result = GeminiFailureClassifier.classify(IllegalStateException("API_KEY=do-not-log-this"))
        assertEquals(false, result.safeLog.contains("do-not-log-this"))
    }
}
