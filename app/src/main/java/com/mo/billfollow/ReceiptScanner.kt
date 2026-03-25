package com.mo.billfollow

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.coroutines.suspendCoroutine

data class ReceiptScanResult(
    val storeName: String,
    val totalAmount: Double?,
    val fullText: String
)

object ReceiptScanner {

    suspend fun scanReceiptFromUri(
        context: Context,
        uri: Uri
    ): ReceiptScanResult {
        val image = InputImage.fromFilePath(context, uri)
        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)

        val visionText = suspendCoroutine { cont ->
            recognizer.process(image)
                .addOnSuccessListener { result -> cont.resume(result) }
                .addOnFailureListener { e -> cont.resumeWithException(e) }
        }

        val lines = visionText.text
            .lines()
            .map { it.trim() }
            .filter { it.isNotBlank() }

        val storeName = extractStoreName(lines)
        val totalAmount = extractTotal(lines)

        return ReceiptScanResult(
            storeName = storeName,
            totalAmount = totalAmount,
            fullText = visionText.text
        )
    }

    private fun extractStoreName(lines: List<String>): String {
        if (lines.isEmpty()) return "Unknown Store"

        val ignoredWords = listOf(
            "receipt", "invoice", "tax", "total", "subtotal", "change",
            "cash", "visa", "mastercard", "thank", "welcome", "www", "phone"
        )

        for (line in lines.take(5)) {
            val lower = line.lowercase(Locale.getDefault())
            val hasDigit = line.any { it.isDigit() }
            val ignored = ignoredWords.any { lower.contains(it) }

            if (!hasDigit && !ignored && line.length >= 3) {
                return line
            }
        }

        return lines.firstOrNull() ?: "Unknown Store"
    }

    private fun extractTotal(lines: List<String>): Double? {
        var bestTotal: Double? = null

        val totalKeywords = listOf(
            "total", "grand total", "amount due", "amount", "balance due"
        )

        for (line in lines) {
            val lower = line.lowercase(Locale.getDefault())

            if (totalKeywords.any { lower.contains(it) } &&
                !lower.contains("subtotal")
            ) {
                val numbers = extractMoneyValues(line)
                if (numbers.isNotEmpty()) {
                    val candidate = numbers.maxOrNull()
                    if (candidate != null) {
                        bestTotal = maxOf(bestTotal ?: 0.0, candidate)
                    }
                }
            }
        }

        if (bestTotal != null) return bestTotal

        val allNumbers = lines.flatMap { extractMoneyValues(it) }
        return allNumbers.maxOrNull()
    }

    private fun extractMoneyValues(text: String): List<Double> {
        val regex = Regex("""\d+[.,]\d{2}|\d+""")
        return regex.findAll(text)
            .mapNotNull { match ->
                match.value.replace(",", ".").toDoubleOrNull()
            }
            .filter { it > 0.0 }
            .toList()
    }
}