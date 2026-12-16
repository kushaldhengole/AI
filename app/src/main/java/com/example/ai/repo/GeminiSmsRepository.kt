package com.example.ai.repo

import com.example.ai.models.SmsExtractionResult
import com.example.ai.utils.LocalSmsParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeminiSmsRepository @Inject constructor(
    private val onDeviceAiRepository: OnDeviceAiRepository
) {

    suspend fun parseSmsMessage(smsText: String): Result<SmsExtractionResult> =
        withContext(Dispatchers.IO) {
            // 1. Try On-Device AI (Gemini Nano) first
            val onDeviceResult = onDeviceAiRepository.parseSmsOnDevice(smsText)
            if (onDeviceResult.isSuccess) {
                return@withContext onDeviceResult
            }

            // 2. If On-Device AI fails/unavailable, fallback to 100% Local Regex Parser (NO Web/Cloud API call)
            runCatching {
                LocalSmsParser.parseSmsLocally(smsText)
            }
        }
}
