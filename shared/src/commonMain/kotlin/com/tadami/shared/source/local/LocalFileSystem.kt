package com.tadami.shared.source.local

data class LocalFileEntry(
    val name: String,
    val path: String,
    val isDirectory: Boolean,
    val sizeBytes: Long,
)

expect class LocalFileSystem() {
    fun documentsRootPath(): String
    fun ensureDirectory(path: String): Boolean
    fun listEntries(directoryPath: String): List<LocalFileEntry>
    fun readText(filePath: String): String?
    fun writeText(filePath: String, content: String): Boolean
    fun exists(path: String): Boolean
}
