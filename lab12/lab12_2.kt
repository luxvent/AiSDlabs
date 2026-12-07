package lab12

import java.nio.file.Files
import java.nio.file.Path

fun main() {
    val samples = loadFiles(listOf(
        "Текстовый файл.txt",
        "lena.bmp",
        "lena.png",
        "tiny.jpg",
        "Лабораторная работа 9.pdf"
    ))
    val outputDirectory = Path.of("src", "lab12", "generated")
    Files.createDirectories(outputDirectory)

    println("12.2 LZW + Хаффман (упрощённый DEFLATE)")
    println("%30s %12s %14s %14s %18s".format(
        "Файл", "Этап", "Размер, байт", "Энтропия", "Коэф. к исходному"
    ))

    for (sample in samples) {
        val lzw = lzwEncode(sample.data)
        val huffman = huffmanEncode(lzw)
        Files.write(outputDirectory.resolve("${sample.name}.lzw"), lzw)
        Files.write(outputDirectory.resolve("${sample.name}.lzh"), huffman.data)

        printStage(sample.name, "Исходный", sample.data, 1.0)
        printStage(
            sample.name,
            "LZW",
            lzw,
            sample.data.size.toDouble() / lzw.size
        )
        printStage(
            sample.name,
            "LZW+Huff",
            huffman.data,
            sample.data.size.toDouble() / huffman.data.size
        )
    }
}

private fun printStage(
    name: String,
    stage: String,
    data: ByteArray,
    ratio: Double
) {
    println("%30s %12s %14d %14.4f %18.3f".format(
        name,
        stage,
        data.size,
        byteEntropy(data),
        ratio
    ))
}
