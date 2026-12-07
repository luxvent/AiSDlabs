package lab12

import java.nio.file.Files
import java.nio.file.Path

fun main() {
    val samples = loadFiles(listOf(
        "ChainHashTable.txt",
        "ВишневыйСад",
        "logger_all.log"
    ))
    val outputDirectory = Path.of("src", "lab12", "generated")
    Files.createDirectories(outputDirectory)

    println("12.3 Статический словарь для текстовых файлов")
    println("%30s %12s %14s %14s %14s %12s".format(
        "Файл", "Исх., байт", "H исходного", "Словарь, байт", "H словаря", "Сжатие"
    ))

    for (sample in samples) {
        val compressed = staticDictionaryEncode(sample.data)
        Files.write(outputDirectory.resolve("${sample.name}.dict"), compressed)
        println("%30s %12d %14.4f %14d %14.4f %12.3f".format(
            sample.name,
            sample.data.size,
            byteEntropy(sample.data),
            compressed.size,
            byteEntropy(compressed),
            sample.data.size.toDouble() / compressed.size
        ))
    }
}
