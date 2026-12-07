package lab11

import java.nio.file.Path
import kotlin.random.Random
// Внедрение в 2 из трех компонент

fun main() {
    val width = 256
    val height = 256
    val directory = Path.of("src", "lab11", "generated")
    val probabilities = listOf(0.05, 0.10, 0.15, 0.25, 0.50, 0.75, 0.95)
    val componentPairs = listOf(
        "rg" to setOf(0, 1),
        "rb" to setOf(0, 2),
        "gb" to setOf(1, 2)
    )

    println("11.1 Схема Бернулли")
    println("%8s %18s %18s %18s %18s %18s".format(
        "p", "Ч/б BMP", "RGB BMP", "RGB (RG)", "RGB (RB)", "RGB (GB)"
    ))

    for (probability in probabilities) {
        val random = Random((probability * 1000).toLong())
        val bwPixels = blackWhitePixels(width, height, probability, random)

        val pName = probability.toString().replace('.', '_')
        val bwName = "bw_p_${pName}.bmp"
        val rgbName = "rgb_p_${pName}.bmp"
        writeBmp(directory, "bw_p_${pName}.bmp", width, height, bwPixels)

        val colorRandom = Random((probability * 1000).toLong() + 100_000)
        val colorPixels = colorPixels(width, height, probability, colorRandom, setOf(0, 1, 2))
        writeBmp(directory, rgbName, width, height, colorPixels)

        val pairNames = componentPairs.mapIndexed { index, (name, channels) ->
            val pairRandom = Random((probability * 1000).toLong() + 200_000 + index)
            val pairPixels = colorPixels(width, height, probability, pairRandom, channels)
            val fileName = "rgb_${name}_p_${pName}.bmp"
            writeBmp(directory, fileName, width, height, pairPixels)
            fileName
        }

        println("%8.2f %18s %18s %18s %18s %18s".format(
            probability, bwName, rgbName, pairNames[0], pairNames[1], pairNames[2]
        ))
    }

    println("Папка с BMP: src/lab11/generated")
    println("В RGB-вариантах с RG/RB/GB третий канал оставлен нулевым.")
}

private fun blackWhitePixels(
    width: Int,
    height: Int,
    probability: Double,
    random: Random
): ByteArray {
    val pixels = ByteArray(width * height * 3)
    for (index in pixels.indices step 3) {
        val value = nextByte(probability, random)
        val grayscale = value //if ((value.toInt() and 255) >= 128) 255 else 0
        pixels[index] = grayscale
        pixels[index + 1] = grayscale
        pixels[index + 2] = grayscale
    }
    return pixels
}

private fun colorPixels(
    width: Int,
    height: Int,
    probability: Double,
    random: Random,
    channels: Set<Int>
): ByteArray {
    val pixels = ByteArray(width * height * 3)
    for (pixel in 0 until width * height) {
        for (channel in channels) {
            pixels[pixel * 3 + channel] = nextByte(probability, random)
        }
    }
    return pixels
}

private fun nextByte(probability: Double, random: Random): Byte {
    var value = 0
    for (bit in 0 until 8) {
        val nextBit = if (random.nextDouble() < probability) 1 else 0
        value = (value shl 1) or nextBit
    }
    return value.toByte()
}
