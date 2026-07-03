package org.example.project

/**
 * Platform-specific file operations for the Notes feature.
 *
 * Each platform (JVM, etc.) provides its own implementation
 * using the appropriate file-chooser and I/O APIs.
 */

/**
 * Result of a file operation (open or save).
 */
data class FileResult(
    /** The file name (e.g. "myNotes.txt") */
    val fileName: String,
    /** The full file content (for open) or the path that was saved to (for save) */
    val content: String
)

/**
 * Show a native "Open File" dialog and return the selected file's
 * name and content, or null if the user cancelled.
 */
expect fun openFileDialog(): FileResult?

/**
 * Show a native "Save File" dialog and write [content] to the chosen path.
 *
 * @param defaultName  suggested file name shown in the dialog
 * @param content      the text to write
 * @return the saved file's name, or null if the user cancelled.
 */
expect fun saveFileDialog(defaultName: String, content: String): String?

/**
 * Get the absolute path to the uploads directory for a given type ("audio" or "animation").
 */
expect fun getUploadsDirectory(type: String): String

/**
 * Open a file dialog to select a media file.
 * @param isAudio if true, filter for audio (.mp3, .wav), else filter for animation (.gif).
 * @return the absolute path of the selected file, or null.
 */
expect fun selectMediaFileDialog(isAudio: Boolean): String?

/**
 * Copy a file to the uploads directory.
 * @param sourcePath the absolute path of the file to copy.
 * @param isAudio if true, save to audio dir, else to animation dir.
 * @return the file name in the uploads directory, or null if failed.
 */
expect fun saveFileToUploads(sourcePath: String, isAudio: Boolean): String?

/**
 * Delete a file from the uploads directory.
 * @param fileName the name of the file to delete.
 * @param isAudio if true, look in audio dir, else animation dir.
 * @return true if deleted.
 */
expect fun deleteUploadFile(fileName: String, isAudio: Boolean): Boolean

/**
 * List all uploaded file names for a given type.
 * @param isAudio if true, list audio files, else animation files.
 * @return list of file names.
 */
expect fun listUploadedFiles(isAudio: Boolean): List<String>

/**
 * Read bytes from a file in the uploads directory.
 */
expect suspend fun readBytesFromUploads(fileName: String, isAudio: Boolean): ByteArray?

/**
 * Save bytes to a file in the uploads directory.
 * @param fileName the target file name.
 * @param bytes the content to save.
 * @param isAudio if true, save to audio dir, else animation dir.
 * @return true if successful, false otherwise.
 */
expect suspend fun saveBytesToUploads(fileName: String, bytes: ByteArray, isAudio: Boolean): Boolean

/**
 * Check if the bundled files have been extracted.
 */
expect fun isBundledFilesExtracted(): Boolean

/**
 * Mark the bundled files as extracted.
 */
expect fun setBundledFilesExtracted()

/**
 * Extract bundled files from Res to the local uploads directory if not already done.
 */
@OptIn(org.jetbrains.compose.resources.ExperimentalResourceApi::class)
suspend fun extractBundledFilesIfNeeded() {
    if (isBundledFilesExtracted()) return

    val audioFiles = listOf("carmen_habanera.mp3", "chill_music.mp3", "honey_jam.mp3", "massobeats_gift.mp3", "mc_sweden.mp3")
    val animationFiles = listOf("Fire_Elmo.gif", "gramophone.gif", "Happy_Winnie_The_Pooh_GIF_by_Leon_Denise.gif", "KETNIPZ.gif")

    // Extract Audio
    for (fileName in audioFiles) {
        try {
            val bytes = muko.shared.generated.resources.Res.readBytes("files/audio/$fileName")
            saveBytesToUploads(fileName, bytes, isAudio = true)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Extract Animation
    for (fileName in animationFiles) {
        try {
            val bytes = muko.shared.generated.resources.Res.readBytes("files/animation/$fileName")
            saveBytesToUploads(fileName, bytes, isAudio = false)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    setBundledFilesExtracted()
}
