package com.example.core

import java.io.IOException
import java.net.SocketException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeoutException

internal enum class GeminiFailureKind {
    APP_CHECK, AUTHENTICATION, QUOTA, NETWORK, TIMEOUT, SERVER, SAFETY_BLOCKED, OUTPUT_LIMIT, INVALID_REQUEST, INVALID_RESPONSE, UNKNOWN
}

internal data class GeminiFailureDiagnostic(
    val kind: GeminiFailureKind,
    val messageFa: String,
    val safeLog: String,
)

internal object GeminiFailureClassifier {
    private val httpStatusRegex = Regex("""\b(400|401|403|408|429|500|502|503|504)\b""")

    fun classify(error: Throwable, appCheckSource: String = appCheckSourceLabel): GeminiFailureDiagnostic {
        val chain = generateSequence(error) { it.cause }.take(8).toList()
        val details = chain.joinToString(" ") {
            "${it.javaClass.simpleName} ${it.message.orEmpty()}"
        }.lowercase()
        val status = httpStatusRegex.find(details)?.groupValues?.getOrNull(1)
        val names = chain.map { it.javaClass.simpleName.ifBlank { "Throwable" } }.distinct()

        val kind = when {
            listOf("app check", "appcheck", "attestation", "recaptcha", "integrity token").any { it in details } ->
                GeminiFailureKind.APP_CHECK
            chain.any { it.javaClass.simpleName == "PromptBlockedException" } ||
                listOf("promptblockedexception", "prompt blocked", "safety filter", "blocked by safety").any { it in details } ->
                GeminiFailureKind.SAFETY_BLOCKED
            chain.any { it.javaClass.simpleName == "ResponseStoppedException" } ||
                listOf("responsestoppedexception", "max_tokens", "maxoutputtokens", "max output tokens", "token limit").any { it in details } ->
                GeminiFailureKind.OUTPUT_LIMIT
            status == "401" || status == "403" ||
                listOf("unauthenticated", "permission_denied", "invalid api key", "api_key_invalid", "not authorized").any { it in details } ->
                GeminiFailureKind.AUTHENTICATION
            status == "429" || listOf("quota", "resource_exhausted", "rate limit", "too many requests").any { it in details } ->
                GeminiFailureKind.QUOTA
            status == "408" || chain.any { it is TimeoutException || it is SocketTimeoutException } ||
                listOf("timed out", "timeout", "deadline exceeded").any { it in details } ->
                GeminiFailureKind.TIMEOUT
            chain.any { it is UnknownHostException || (it is SocketException && it !is SocketTimeoutException) || (it is IOException && it !is SocketTimeoutException) } ||
                listOf("unable to resolve host", "failed to connect", "network is unreachable", "no internet").any { it in details } ->
                GeminiFailureKind.NETWORK
            status in setOf("500", "502", "503", "504") ||
                listOf("service unavailable", "overloaded", "internal server error", "high demand").any { it in details } ->
                GeminiFailureKind.SERVER
            status == "400" || listOf("invalid_argument", "bad request", "unsupported model").any { it in details } ->
                GeminiFailureKind.INVALID_REQUEST
            chain.any { it is org.json.JSONException } ||
                listOf("jsonexception", "malformed json", "failed to parse json").any { it in details } ->
                GeminiFailureKind.INVALID_RESPONSE
            else -> GeminiFailureKind.UNKNOWN
        }

        val message = when (kind) {
            GeminiFailureKind.APP_CHECK ->
                "Firebase درخواست را از نظر App Check تأیید نکرد. تنظیمات App Check و کلید reCAPTCHA را بررسی کنید. [منبع کلید: $appCheckSource]"
            GeminiFailureKind.AUTHENTICATION ->
                "احراز هویت Firebase یا مجوز API رد شد (401/403). تنظیمات پروژه و کلید API را بررسی کنید. [منبع کلید: $appCheckSource]"
            GeminiFailureKind.QUOTA ->
                "سهمیه یا محدودیت درخواست Gemini تمام شده؛ کمی بعد دوباره امتحان کنید."
            GeminiFailureKind.NETWORK ->
                "ارتباط شبکه با Firebase برقرار نشد؛ اینترنت، DNS یا اتصال شبکه را بررسی کنید."
            GeminiFailureKind.TIMEOUT ->
                "پاسخ Gemini دیر رسید و زمان انتظار تمام شد؛ دوباره تلاش کنید."
            GeminiFailureKind.SERVER ->
                "سرویس Gemini موقتاً پاسخ‌گو نیست؛ کمی بعد دوباره تلاش کنید."
            GeminiFailureKind.SAFETY_BLOCKED ->
                "درخواست توسط فیلتر ایمنی Gemini متوقف شد؛ متن درخواست را ساده‌تر یا متفاوت کنید."
            GeminiFailureKind.OUTPUT_LIMIT ->
                "پاسخ Gemini به سقف خروجی رسید و کامل نشد؛ دوباره تلاش کنید یا درخواست کوتاه‌تری بسازید."
            GeminiFailureKind.INVALID_REQUEST ->
                "درخواست ارسالی به Gemini نامعتبر است؛ تنظیمات مدل و قالب پاسخ باید بررسی شود."
            GeminiFailureKind.INVALID_RESPONSE ->
                "پاسخ Gemini دریافت شد، اما قالب داده معتبر نبود؛ از کارت‌های داخلی استفاده کنید."
            GeminiFailureKind.UNKNOWN ->
                "درخواست Gemini ناموفق شد. گزارش تشخیصی با برچسب GeminiCardGen ثبت شده؛ کارت‌های آفلاین در دسترس‌اند."
        }
        return GeminiFailureDiagnostic(
            kind = kind,
            messageFa = message,
            safeLog = "category=${kind.name} httpStatus=${status ?: "none"} exceptionChain=${names.joinToString("->")}",
        )
    }
}
