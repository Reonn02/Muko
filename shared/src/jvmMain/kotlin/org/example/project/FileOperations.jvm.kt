package org.example.project

import java.io.File
import java.awt.FileDialog
import java.awt.Frame

/**
 * JVM implementation of file operations using Swing's JFileChooser.
 */

actual fun openFileDialog(): FileResult? {
    val dialog = FileDialog(null as Frame?, "Open Text File", FileDialog.LOAD)
    dialog.file = "*.txt"
    dialog.isVisible = true
    
    val fileName = dialog.file ?: return null
    val directory = dialog.directory ?: return null
    val file = File(directory, fileName)
    return try {
        FileResult(
            fileName = file.name,
            content = file.readText(Charsets.UTF_8)
        )
    } catch (e: Exception) {
        null
    }
}

actual fun saveFileDialog(defaultName: String, content: String): String? {
    val dialog = FileDialog(null as Frame?, "Save Text File", FileDialog.SAVE)
    dialog.file = defaultName
    dialog.isVisible = true
    
    val fileName = dialog.file ?: return null
    val directory = dialog.directory ?: return null
    var file = File(directory, fileName)

    // Ensure .txt extension
    if (!file.name.endsWith(".txt", ignoreCase = true)) {
        file = File(file.absolutePath + ".txt")
    }

    return try {
        file.writeText(content, Charsets.UTF_8)
        file.name
    } catch (e: Exception) {
        null
    }
}

actual fun getUploadsDirectory(type: String): String {
    val userHome = System.getProperty("user.home")
    val dir = File(userHome, ".muko/uploads/$type")
    if (!dir.exists()) {
        dir.mkdirs()
    }
    return dir.absolutePath
}

actual fun selectMediaFileDialog(isAudio: Boolean): String? {
    val dialog = FileDialog(null as Frame?, if (isAudio) "Select Audio File" else "Select Animation File", FileDialog.LOAD)
    dialog.file = if (isAudio) "*.mp3;*.wav" else "*.gif"
    dialog.isVisible = true
    
    val fileName = dialog.file ?: return null
    val directory = dialog.directory ?: return null
    return File(directory, fileName).absolutePath
}

actual fun saveFileToUploads(sourcePath: String, isAudio: Boolean): String? {
    try {
        val sourceFile = File(sourcePath)
        if (!sourceFile.exists()) return null
        
        val type = if (isAudio) "audio" else "animation"
        val dir = File(getUploadsDirectory(type))
        val destFile = File(dir, sourceFile.name)
        
        sourceFile.copyTo(destFile, overwrite = true)
        return destFile.name
    } catch (e: Exception) {
        e.printStackTrace()
        return null
    }
}

actual fun deleteUploadFile(fileName: String, isAudio: Boolean): Boolean {
    try {
        val type = if (isAudio) "audio" else "animation"
        val dir = File(getUploadsDirectory(type))
        val file = File(dir, fileName)
        return if (file.exists()) file.delete() else false
    } catch (e: Exception) {
        e.printStackTrace()
        return false
    }
}

actual fun listUploadedFiles(isAudio: Boolean): List<String> {
    try {
        val type = if (isAudio) "audio" else "animation"
        val dir = File(getUploadsDirectory(type))
        return dir.listFiles()?.filter { it.isFile }?.map { it.name } ?: emptyList()
    } catch (e: Exception) {
        e.printStackTrace()
        return emptyList()
    }
}

actual suspend fun readBytesFromUploads(fileName: String, isAudio: Boolean): ByteArray? {
    return try {
        val type = if (isAudio) "audio" else "animation"
        val dir = File(getUploadsDirectory(type))
        val file = File(dir, fileName)
        if (file.exists()) file.readBytes() else null
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

actual suspend fun saveBytesToUploads(fileName: String, bytes: ByteArray, isAudio: Boolean): Boolean {
    return try {
        val type = if (isAudio) "audio" else "animation"
        val dir = File(getUploadsDirectory(type))
        val file = File(dir, fileName)
        file.writeBytes(bytes)
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

actual fun isBundledFilesExtracted(): Boolean {
    val userHome = System.getProperty("user.home")
    val markerFile = File(userHome, ".muko/.bundled_extracted")
    return markerFile.exists()
}

actual fun setBundledFilesExtracted() {
    try {
        val userHome = System.getProperty("user.home")
        val dir = File(userHome, ".muko")
        if (!dir.exists()) dir.mkdirs()
        File(dir, ".bundled_extracted").createNewFile()
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
