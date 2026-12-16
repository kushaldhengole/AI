package com.example.ai.utils

import com.example.ai.models.SmsExtractionResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.regex.Pattern

object LocalSmsParser {

    fun parseSmsLocally(smsText: String, dateSent: Long = System.currentTimeMillis()): SmsExtractionResult {
        val lowerText = smsText.lowercase(Locale.getDefault())

        // 1. Transaction Type (DEBIT vs CREDIT)
        val isCredit = lowerText.contains("credited") ||
                lowerText.contains("received") ||
                lowerText.contains("deposited") ||
                lowerText.contains("salary") ||
                lowerText.contains("refund") ||
                lowerText.contains(" cr ") ||
                lowerText.endsWith(" cr")

        val transactionType = if (isCredit) "CREDIT" else "DEBIT"

        // 2. Amount Extraction
        val amount = extractAmount(smsText)

        // 3. Payment Method
        val paymentMethod = when {
            lowerText.contains("upi") || lowerText.contains("vpa") || lowerText.contains("gpay") || lowerText.contains("phonepe") || lowerText.contains("paytm") -> "UPI"
            lowerText.contains("card") || lowerText.contains("pos") || lowerText.contains("ending") -> "CARD"
            lowerText.contains("neft") || lowerText.contains("rtgs") || lowerText.contains("imps") || lowerText.contains("netbanking") -> "NET_BANKING"
            lowerText.contains("atm") || lowerText.contains("cash") -> "CASH"
            else -> "UPI"
        }

        // 4. Merchant / Sender Extraction
        val merchantOrSender = extractMerchantOrSender(smsText, lowerText)

        // 5. Category Categorization
        val category = categorizeTransaction(lowerText, merchantOrSender)

        // 6. Date formatting
        val dateFormatted = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(dateSent))

        return SmsExtractionResult(
            amount = amount,
            transactionType = transactionType,
            merchantOrSender = merchantOrSender,
            paymentMethod = paymentMethod,
            category = category,
            date = dateFormatted
        )
    }

    private fun extractAmount(text: String): Double {
        val patterns = arrayOf(
            Pattern.compile("(?i)(?:rs|inr|inr\\.|rs\\.)\\s*([0-9,]+(?:\\.[0-9]{1,2})?)"),
            Pattern.compile("(?i)(?:debited|credited|spent|paid|received)\\s+(?:by|of)?\\s*(?:rs|inr|inr\\.|rs\\.)?\\s*([0-9,]+(?:\\.[0-9]{1,2})?)"),
            Pattern.compile("([0-9]+(?:\\.[0-9]{1,2})?)\\s*(?:rs|inr)")
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val amountStr = matcher.group(1)?.replace(",", "")
                val parsed = amountStr?.toDoubleOrNull()
                if (parsed != null && parsed > 0) {
                    return parsed
                }
            }
        }
        return 0.0
    }

    private fun extractMerchantOrSender(text: String, lowerText: String): String {
        val patterns = arrayOf(
            Pattern.compile("(?i)(?:at|to|vpa|info|for|from)\\s+([A-Za-z0-9&\\s.-]{3,20})(?:\\s+on|\\s+ref|\\s+via|\\s+bal|\\s+date|\\.|$)"),
            Pattern.compile("(?i)(?:paid to|received from|sent to)\\s+([A-Za-z0-9&\\s.-]{3,20})")
        )

        for (pattern in patterns) {
            val matcher = pattern.matcher(text)
            if (matcher.find()) {
                val candidate = matcher.group(1)?.trim()
                if (!candidate.isNullOrBlank() && !isNoise(candidate)) {
                    return candidate.capitalizeWords()
                }
            }
        }

        return when {
            lowerText.contains("swiggy") -> "Swiggy"
            lowerText.contains("zomato") -> "Zomato"
            lowerText.contains("amazon") -> "Amazon"
            lowerText.contains("flipkart") -> "Flipkart"
            lowerText.contains("uber") -> "Uber"
            lowerText.contains("ola") -> "Ola"
            lowerText.contains("salary") -> "Company Salary"
            else -> "Bank Transaction"
        }
    }

    private fun isNoise(text: String): Boolean {
        val lower = text.lowercase(Locale.getDefault())
        return lower.contains("your a/c") || lower.contains("account") || lower.contains("bank") || lower.contains("ref")
    }

    private fun categorizeTransaction(lowerText: String, merchant: String): String {
        val combined = "$lowerText ${merchant.lowercase(Locale.getDefault())}"
        return when {
            combined.contains("swiggy") || combined.contains("zomato") || combined.contains("food") || combined.contains("cafe") || combined.contains("restaurant") || combined.contains("dine") -> "Food"
            combined.contains("amazon") || combined.contains("flipkart") || combined.contains("myntra") || combined.contains("store") || combined.contains("shop") || combined.contains("mart") -> "Shopping"
            combined.contains("bill") || combined.contains("recharge") || combined.contains("electricity") || combined.contains("airtel") || combined.contains("jio") || combined.contains("wifi") -> "Bills"
            combined.contains("salary") || combined.contains("payroll") || combined.contains("stipend") -> "Salary"
            combined.contains("transfer") || combined.contains("sent to") || combined.contains("self") -> "Transfer"
            else -> "General"
        }
    }

    private fun String.capitalizeWords(): String {
        return split(" ").joinToString(" ") { word ->
            word.lowercase(Locale.getDefault()).replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString() }
        }
    }
}
