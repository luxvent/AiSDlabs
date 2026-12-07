package lab11

import lab12.huffmanEncode
import lab9.entropy
import lab9.frequencies
import java.nio.ByteBuffer
import java.nio.file.Files
import java.nio.file.Path
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.ChaCha20ParameterSpec
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

// Другие поточные и блочные шифры в режиме счетчика + поточный истинно

fun main() {
    val width = 256
    val height = 256
    val size = width * height * 3
    val directory = Path.of("src", "lab11", "generated")

    val sequences = listOf(
        "sha256" to sha256Sequence(size),
        "aes_block" to aesBlockSequence(size),
        "aes_ctr" to aesCtrSequence(size),
        "sha512_library" to sha512Sequence(size),
        "aes_ofb_library" to aesOfbSequence(size),
        "chacha20_library" to chaCha20Sequence(size)
    )

    println("11.2 Псевдослучайные последовательности")
    println("%18s %14s %18s %18s %14s".format(
        "Источник", "Энтропия", "Хаффман, байт", "Коэф. полный", "Изменение, %"
    ))

    for ((name, pixels) in sequences) {
        writeBmp(directory, "$name.bmp", width, height, pixels)
        val frequencies = frequencies(pixels)
        val huffman = huffmanEncode(pixels)
        val entropyValue = entropy(frequencies, pixels.size)
        val huffmanFile = directory.resolve("$name.huff")
        Files.write(huffmanFile, huffman.data)
        val coefficient = pixels.size.toDouble() / huffman.data.size
        val sizeChange = (huffman.data.size.toDouble() / pixels.size - 1.0) * 100.0

        println("%18s %14.6f %18d %18.6f %14.3f".format(
            name, entropyValue, huffman.data.size, coefficient, sizeChange
        ))
    }
    println("Коэффициент учитывает заголовок таблицы частот; отрицательная экономия означает увеличение файла.")
}

private fun sha256Sequence(size: Int): ByteArray {
    val result = ByteArray(size)
    val digest = MessageDigest.getInstance("SHA-256")
    var position = 0
    var block = 0L
    while (position < size) {
        val input = ByteBuffer.allocate(8).putLong(block).array()
        val part = digest.digest(input)
        val copySize = kotlin.math.min(part.size, size - position)
        part.copyInto(result, position, 0, copySize)
        position += copySize
        block++
    }
    return result
}

private fun aesBlockSequence(size: Int): ByteArray {
    val key = SecretKeySpec(ByteArray(16) { (it * 17).toByte() }, "AES")
    val cipher = Cipher.getInstance("AES/ECB/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, key)

    val result = ByteArray(size)
    var position = 0
    var counter = 0L
    while (position < size) {
        val block = ByteBuffer.allocate(16).putLong(counter).array()
        val encrypted = cipher.doFinal(block)
        val copySize = kotlin.math.min(encrypted.size, size - position)
        encrypted.copyInto(result, position, 0, copySize)
        position += copySize
        counter++
    }
    return result
}

private fun aesCtrSequence(size: Int): ByteArray {
    val key = SecretKeySpec(ByteArray(16) { (it * 29).toByte() }, "AES")
    val cipher = Cipher.getInstance("AES/CTR/NoPadding")
    val iv = ByteArray(16)
    cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))

    val zeros = ByteArray(size)
    val encrypted = cipher.doFinal(zeros)
    return encrypted
}

private fun sha512Sequence(size: Int): ByteArray {
    val result = ByteArray(size)
    val digest = MessageDigest.getInstance("SHA-512")
    var position = 0
    var block = 0L

    while (position < size) {
        val hash = digest.digest(ByteBuffer.allocate(8).putLong(block).array())
        val copySize = minOf(hash.size, size - position)
        hash.copyInto(result, position, 0, copySize)
        position += copySize
        block++
    }
    return result
}

private fun aesOfbSequence(size: Int): ByteArray {
    val key = SecretKeySpec(ByteArray(16) { (it * 31).toByte() }, "AES")
    val cipher = Cipher.getInstance("AES/OFB/NoPadding")
    cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(ByteArray(16)))
    return cipher.doFinal(ByteArray(size))
}

private fun chaCha20Sequence(size: Int): ByteArray {
    val key = SecretKeySpec(ByteArray(32) { (it * 13).toByte() }, "ChaCha20")
    val nonce = ByteArray(12) { (it * 7).toByte() }
    val cipher = Cipher.getInstance("ChaCha20")
    cipher.init(Cipher.ENCRYPT_MODE, key, ChaCha20ParameterSpec(nonce, 1))
    return cipher.doFinal(ByteArray(size))
}
