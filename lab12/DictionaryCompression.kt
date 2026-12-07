package lab12

import java.io.ByteArrayOutputStream
import java.util.PriorityQueue
import kotlin.math.log2

data class FileSample(val name: String, val data: ByteArray)

data class HuffmanResult(val data: ByteArray, val payloadBits: Long)

fun byteEntropy(data: ByteArray): Double {
    if (data.isEmpty()) return 0.0
    val frequencies = LongArray(256)
    data.forEach { frequencies[it.toInt() and 255]++ }
    return frequencies.filter { it > 0 }.sumOf {
        val probability = it.toDouble() / data.size
        -probability * log2(probability)
    }
}

fun lzwEncode(data: ByteArray): ByteArray {
    if (data.isEmpty()) return ByteArray(0)

    val dictionary = HashMap<Long, Int>()
    for (symbol in 0..255) dictionary[symbol.toLong()] = symbol

    val output = BitOutput()
    var nextCode = 256
    var prefix = data[0].toInt() and 255

    for (index in 1 until data.size) {
        val symbol = data[index].toInt() and 255
        val key = (prefix.toLong() shl 8) or symbol.toLong()
        val found = dictionary[key]
        if (found != null) {
            prefix = found
        } else {
            output.write(prefix, 12)
            if (nextCode < 4096) dictionary[key] = nextCode++
            prefix = symbol
        }
    }
    output.write(prefix, 12)
    return output.toByteArray()
}

fun huffmanEncode(data: ByteArray): HuffmanResult {
    if (data.isEmpty()) return HuffmanResult(ByteArray(2), 0)

    val frequencies = LongArray(256)
    data.forEach { frequencies[it.toInt() and 255]++ }
    val queue = PriorityQueue<HuffmanNode>(compareBy { it.frequency })
    frequencies.forEachIndexed { symbol, frequency ->
        if (frequency > 0) queue.add(HuffmanNode(frequency, symbol))
    }

    if (queue.size == 1) {
        val symbol = queue.remove().symbol!!
        val header = frequencyHeader(frequencies)
        val output = BitOutput()
        repeat(data.size) { output.write(0, 1) }
        return HuffmanResult(header + output.toByteArray(), data.size.toLong())
    }

    while (queue.size > 1) {
        val left = queue.remove()
        val right = queue.remove()
        queue.add(HuffmanNode(left.frequency + right.frequency, left = left, right = right))
    }

    val codes = arrayOfNulls<String>(256)
    createCodes(queue.remove(), "", codes)

    val output = BitOutput()
    for (byte in data) {
        val code = codes[byte.toInt() and 255]!!
        code.forEach { output.write(if (it == '1') 1 else 0, 1) }
    }
    val encoded = frequencyHeader(frequencies) + output.toByteArray()
    val bitCount = frequencies.indices.sumOf { symbol ->
        frequencies[symbol] * (codes[symbol]?.length ?: 0)
    }
    return HuffmanResult(encoded, bitCount)
}

fun staticDictionaryEncode(data: ByteArray): ByteArray {
    val dictionary = listOf(

        "private val ", "private fun ", "fun ", "return ", "class ",
        "val ", "var ", "counter?.steps++", "HashCounter", "bucketCount",
        "hashFunction", "ArrayList", "buckets[", "node.left", "node.right",
        "value < ", "value > ", " == ", " != ", " = ", " ?: ", "!!",
        "for (", "if (", "while (", " in ", "List<T>", "): Boolean",
        "iterator.", "chain.", "joinToString", "maxOf",

        " и ", " в ", " не ", " на ", " что ", " он ", " с ", " а ",
        " как ", " это ", " по ", " но ", " для ", " был ", " его ",
        " они ", " так ", " же ", " все ", " из ", " от ", " она ",
        " их ", " то ", " когда ", " потому ", " сказал ", " этого ",
        " которой ", " который ", " которая ", " чтобы ", " потому что ",
        "Любовь Андреевна", "Лопахин", "Варя", "Гаев", "Дуняша", "Фирс",
        "вишневый сад", "вишневые деревья", "в этой комнате",

        "colcon.colcon_core.", "Level 1:colcon.", "package_identification:",
        "package_discovery:", "_identify(", " by extensions ",
        " by extension '", " check parameters", " discover_packages(",
        " discover", " ignored", " check", " extensions ",
        "colcon_core.", "colcon.colcon_", "extension '", " extensions",
        "package_identification", "package_discovery", "discover_packages",
        "colcon_core.package_identification", "colcon_core.package_discovery",
        "colcon_core.event_reactor", "colcon_core.plugin_system",
        "colcon_core.shell", "colcon_core.environment",
        "colcon_parallel_executor", "parallel_executor.executor",
        "DEBUG:", "INFO:", "WARNING:", "ERROR:", "DEBUG:colcon.",
        "INFO:colcon.", "Level 1:", "Namespace(", " by extension",
        "check parameters\n", "Crawling recursively", "by extensions",
        "'/workspace'", "('/workspace')", "build'", "'ignore'",
        "'python'", "'cmake'", "'ros'", "console_direct+", "build"
    ).map { it.toByteArray(Charsets.UTF_8) }
        .sortedByDescending { it.size }

    val output = ByteArrayOutputStream()
    var index = 0
    while (index < data.size) {
        var match = -1
        for (dictionaryIndex in dictionary.indices) {
            val phrase = dictionary[dictionaryIndex]
            if (phrase.size > data.size - index) continue
            var matches = true
            for (offset in phrase.indices) {
                if (data[index + offset] != phrase[offset]) {
                    matches = false
                    break
                }
            }
            if (matches) {
                match = dictionaryIndex
                break
            }
        }

        if (match >= 0) {
            output.write(255)
            output.write(match)
            index += dictionary[match].size
        } else {
            val value = data[index].toInt() and 255
            if (value == 255) {
                output.write(255)
                output.write(255)
            } else {
                output.write(value)
            }
            index++
        }
    }
    return output.toByteArray()
}

private data class HuffmanNode(
    val frequency: Long,
    val symbol: Int? = null,
    val left: HuffmanNode? = null,
    val right: HuffmanNode? = null
)

private fun createCodes(node: HuffmanNode, prefix: String, codes: Array<String?>) {
    node.symbol?.let {
        codes[it] = if (prefix.isEmpty()) "0" else prefix
        return
    }
    createCodes(node.left!!, prefix + "0", codes)
    createCodes(node.right!!, prefix + "1", codes)
}

private fun frequencyHeader(frequencies: LongArray): ByteArray {
    val symbols = frequencies.indices.filter { frequencies[it] > 0 }
    val result = ByteArray(2 + symbols.size * 5)
    result[0] = symbols.size.toByte()
    result[1] = (symbols.size shr 8).toByte()
    symbols.forEachIndexed { index, symbol ->
        val offset = 2 + index * 5
        val frequency = frequencies[symbol].toInt()
        result[offset] = symbol.toByte()
        result[offset + 1] = frequency.toByte()
        result[offset + 2] = (frequency shr 8).toByte()
        result[offset + 3] = (frequency shr 16).toByte()
        result[offset + 4] = (frequency shr 24).toByte()
    }
    return result
}

private class BitOutput {
    private val output = ByteArrayOutputStream()
    private var currentByte = 0
    private var bitsInByte = 0

    fun write(value: Int, bitCount: Int) {
        for (bit in bitCount - 1 downTo 0) {
            currentByte = (currentByte shl 1) or ((value shr bit) and 1)
            bitsInByte++
            if (bitsInByte == 8) {
                output.write(currentByte)
                currentByte = 0
                bitsInByte = 0
            }
        }
    }

    fun toByteArray(): ByteArray {
        if (bitsInByte > 0) output.write(currentByte shl (8 - bitsInByte))
        return output.toByteArray()
    }
}
