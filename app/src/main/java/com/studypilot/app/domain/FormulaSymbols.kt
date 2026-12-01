package com.studypilot.app.domain

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

object FormulaSymbols {
    val operators = listOf("+", "−", "×", "÷", "=", "(", ")", "/", "^", "√", "½", "±", "≠", "≈", "≤", "≥", "<", ">", "°", "%")
    val powers = listOf("²", "³", "ⁿ", "⁻¹", "₀", "₁", "₂", "₃", "ₙ")
    val greek = listOf("π", "θ", "α", "β", "γ", "Δ", "λ", "μ", "σ", "ω", "Ω", "ρ", "φ", "∑", "∫", "∞", "∂", "→")

    fun insert(value: TextFieldValue, symbol: String, maxLength: Int): TextFieldValue {
        val start = value.selection.min
        val end = value.selection.max
        val result = value.text.substring(0, start) + symbol + value.text.substring(end)
        if (result.length > maxLength) return value
        return TextFieldValue(result, TextRange(start + symbol.length))
    }
}
