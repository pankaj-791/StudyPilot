package com.studypilot.app.domain

object FormulaFilter {
    fun matches(name: String, expression: String, notes: String, query: String): Boolean {
        val q = query.trim()
        if (q.isEmpty()) return true
        return name.contains(q, ignoreCase = true) ||
            expression.contains(q, ignoreCase = true) ||
            notes.contains(q, ignoreCase = true)
    }
}

class StarterFormula(val name: String, val expression: String, val notes: String)

object StarterFormulas {
    val all: List<StarterFormula> = listOf(
        StarterFormula("Quadratic formula", "x = (-b ± √(b² - 4ac)) / (2a)", "Solves ax² + bx + c = 0."),
        StarterFormula("Pythagoras theorem", "a² + b² = c²", "Right-angled triangle. c is the hypotenuse."),
        StarterFormula("Area of a circle", "A = πr²", "r is the radius."),
        StarterFormula("Circumference of a circle", "C = 2πr", "r is the radius."),
        StarterFormula("Trigonometric identity", "sin²θ + cos²θ = 1", "True for every angle θ."),
        StarterFormula("First equation of motion", "v = u + at", "Constant acceleration. u = initial velocity, v = final velocity, a = acceleration, t = time."),
        StarterFormula("Second equation of motion", "s = ut + ½at²", "Constant acceleration. s = displacement."),
        StarterFormula("Third equation of motion", "v² = u² + 2as", "Constant acceleration. Useful when time is not given."),
        StarterFormula("Newton's second law", "F = ma", "Force = mass x acceleration."),
        StarterFormula("Ohm's law", "V = IR", "Voltage = current x resistance."),
        StarterFormula("Ideal gas law", "PV = nRT", "P pressure, V volume, n moles, R gas constant, T temperature in kelvin."),
        StarterFormula("Kinetic energy", "KE = ½mv²", "m = mass, v = speed.")
    )
}
