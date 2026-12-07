package lab11

import java.nio.file.Files
import java.nio.file.Path

fun createBmp(width: Int, height: Int, pixels: ByteArray): ByteArray {
    require(pixels.size == width * height * 3)

    val rowSize = (width * 3 + 3) and 3.inv()
    val pixelSize = rowSize * height
    val fileSize = 54 + pixelSize
    val bmp = ByteArray(fileSize)

    bmp[0] = 'B'.code.toByte()
    bmp[1] = 'M'.code.toByte()
    writeInt(bmp, 2, fileSize)
    writeInt(bmp, 10, 54)
    writeInt(bmp, 14, 40)
    writeInt(bmp, 18, width)
    writeInt(bmp, 22, height)
    writeShort(bmp, 26, 1)
    writeShort(bmp, 28, 24)
    writeInt(bmp, 34, pixelSize)

    for (y in 0 until height) {
        for (x in 0 until width) {
            val source = ((height - 1 - y) * width + x) * 3
            val target = 54 + y * rowSize + x * 3
            val red = pixels[source].toInt() and 255
            val green = pixels[source + 1].toInt() and 255
            val blue = pixels[source + 2].toInt() and 255

            bmp[target] = blue.toByte()
            bmp[target + 1] = green.toByte()
            bmp[target + 2] = red.toByte()
        }
    }
    return bmp
}

fun writeBmp(directory: Path, fileName: String, width: Int, height: Int, pixels: ByteArray) {
    Files.createDirectories(directory)
    Files.write(directory.resolve(fileName), createBmp(width, height, pixels))
}

private fun writeShort(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 255).toByte()
    data[offset + 1] = ((value shr 8) and 255).toByte()
}

private fun writeInt(data: ByteArray, offset: Int, value: Int) {
    data[offset] = (value and 255).toByte()
    data[offset + 1] = ((value shr 8) and 255).toByte()
    data[offset + 2] = ((value shr 16) and 255).toByte()
    data[offset + 3] = ((value shr 24) and 255).toByte()
}
