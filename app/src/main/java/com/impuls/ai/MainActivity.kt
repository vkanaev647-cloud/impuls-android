private fun calculate(msg: String): String {
    val pattern = Regex(
        """^\s*(-?\d+(?:[.,]\d+)?)\s*([+\-*/])\s*(-?\d+(?:[.,]\d+)?)\s*$"""
    )

    val match = pattern.matchEntire(msg)
        ?: return "Я пока умею решать простые примеры из двух чисел. Например: 25 + 17"

    val a = match.groupValues[1].replace(",", ".").toDouble()
    val op = match.groupValues[2]
    val b = match.groupValues[3].replace(",", ".").toDouble()

    return when (op) {
        "+" -> "Решение:\n1. Записываем пример: $a + $b\n2. Складываем числа.\nОтвет: ${a + b}"

        "-" -> "Решение:\n1. Записываем пример: $a - $b\n2. Вычитаем второе число из первого.\nОтвет: ${a - b}"

        "*" -> "Решение:\n1. Записываем пример: $a × $b\n2. Перемножаем числа.\nОтвет: ${a * b}"

        "/" -> if (b == 0.0) {
            "На ноль делить нельзя."
        } else {
            "Решение:\n1. Записываем пример: $a ÷ $b\n2. Делим первое число на второе.\nОтвет: ${a / b}"
        }

        else -> "Не удалось решить пример."
    }
}
