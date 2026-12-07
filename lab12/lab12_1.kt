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

    println("12.1 LZW-сжатие файлов разных типов")
    println("%30s %12s %12s %14s %12s %12s".format(
        "Файл", "Тип", "Энтропия", "LZW, байт", "Сжатие", "H(LZW)"
    ))

    for (sample in samples) {
        val compressed = lzwEncode(sample.data)
        Files.write(outputDirectory.resolve("${sample.name}.lzw"), compressed)
        val ratio = sample.data.size.toDouble() / compressed.size
        println("%30s %12s %12.4f %14d %12.3f %12.4f".format(
            sample.name,
            fileType(sample.name),
            byteEntropy(sample.data),
            compressed.size,
            ratio,
            byteEntropy(compressed)
        ))
    }
}

internal fun loadFiles(names: List<String>): List<FileSample> {
    val sourceDirectory = Path.of("src", "lab12", "data")
    val runtimeDirectory = Path.of("lab12", "data")
    val directory = if (Files.isDirectory(sourceDirectory)) sourceDirectory else runtimeDirectory
    return names.map { name ->
        val file = directory.resolve(name)
        check(Files.isRegularFile(file)) { "Не найден файл: $file" }
        FileSample(name, Files.readAllBytes(file))
    }
}

private fun fileType(name: String): String = when {
    name.endsWith(".txt") -> "текст"
    name.endsWith(".bmp") -> "BMP"
    name.endsWith(".png") -> "PNG"
    name.endsWith(".jpg") -> "JPEG"
    name.endsWith(".mp4") -> "видео"
    else -> "файл"
}
