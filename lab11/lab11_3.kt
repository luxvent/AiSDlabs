package lab11

private data class LcgParameters(
    val modulus: Int,
    val a: Int,
    val c: Int,
    val seed: Int,
    val period: Int
)
fun main() {
    val classes = listOf(
        "Очень маленький",
        "Большой, меньше модуля",
        "Равный модулю"
    )

    println("11.3 Линейный конгруэнтный генератор")
    println("x(n+1) = (a*x(n) + c) mod m")
    println("Условия Халла—Добелла: 1) gcd(c,m)=1; 2) каждый простой делитель m делит a-1;")
    println("3) если 4 делит m, то 4 делит a-1.")
    println("%26s %8s %8s %8s %8s %12s %12s %12s %12s".format(
        "Класс", "m", "a", "c", "seed", "Период",
        "Условие 1", "Условие 2", "Условие 3"
    ))

    for (name in classes) {
        val parameters = findParameters(name)
        for (item in parameters) {
            val conditions = hullDobellConditions(item.modulus, item.a, item.c)
            println("%26s %8d %8d %8d %8d %12d %12s %12s %12s".format(
                name,
                item.modulus,
                item.a,
                item.c,
                item.seed,
                item.period,
                conditions[0],
                conditions[1],
                conditions[2]
            ))
        }
    }
}

private fun findParameters(name: String): List<LcgParameters> {
    val result = mutableListOf<LcgParameters>()
    val moduli = if (name == "Равный модулю") listOf(16, 32, 64) else listOf(16, 32, 64, 128, 256)

    for (modulus in moduli) {
        if (result.size >= 3) break
        for (a in 0..modulus) {
            for (c in 0..modulus) {
                for (seed in 1 until modulus) {
                    val period = lcgPeriod(modulus, a, c, seed)
                    val suitable = when (name) {
                        "Очень маленький" -> period in 1..2
                        "Большой, меньше модуля" -> period >= 16 && period < modulus
                        else -> period == modulus
                    }
                    if (suitable && result.none { it.modulus == modulus }) {
                        result += LcgParameters(modulus, a, c, seed, period)
                        break
                    }
                }
                if (result.any { it.modulus == modulus }) break
            }
            if (result.any { it.modulus == modulus }) break
        }
    }
    return result.take(3)
}

private fun lcgPeriod(modulus: Int, a: Int, c: Int, seed: Int): Int {
    val seen = HashSet<Int>()
    var value = seed

    while (seen.add(value)) {
        value = ((a.toLong() * value + c) % modulus).toInt()
    }
    return seen.size
}

private fun hullDobellConditions(modulus: Int, a: Int, c: Int): List<Boolean> {
    val conditionOne = gcd(c, modulus) == 1
    val primeFactors = primeFactors(modulus)
    val conditionTwo = primeFactors.all { (a - 1) % it == 0 }
    val conditionThree = modulus % 4 != 0 || (a - 1) % 4 == 0
    return listOf(conditionOne, conditionTwo, conditionThree)
}

private fun primeFactors(value: Int): Set<Int> {
    val result = mutableSetOf<Int>()
    var remainder = value
    var divisor = 2
    while (divisor.toLong() * divisor <= remainder) {
        if (remainder % divisor == 0) {
            result += divisor
            while (remainder % divisor == 0) remainder /= divisor
        }
        divisor++
    }
    if (remainder > 1) result += remainder
    return result
}

private fun gcd(first: Int, second: Int): Int {
    var a = first
    var b = second
    while (b != 0) {
        val remainder = a % b
        a = b
        b = remainder
    }
    return kotlin.math.abs(a)
}
