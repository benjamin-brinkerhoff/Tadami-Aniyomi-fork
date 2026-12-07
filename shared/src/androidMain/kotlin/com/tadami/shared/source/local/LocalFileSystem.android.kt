package com.tadami.shared.source.local

import java.io.File

actual class LocalFileSystem {
    actual fun documentsRootPath(): String =
        System.getProperty("java.io.tmpdir").orEmpty().trimEnd('/') + "/tadami_local"

    actual fun ensureDirectory(path: String): Boolean {
        val dir = File(path)
        return dir.exists() || dir.mkdirs()
    }

    actual fun listEntries(directoryPath: String): List<LocalFileEntry> {
        val dir = File(directoryPath)
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        return dir.listFiles()
            ?.map { file ->
                LocalFileEntry(
                    name = file.name,
                    path = file.absolutePath,
                    isDirectory = file.isDirectory,
                    sizeBytes = if (file.isFile) file.length() else 0L,
                )
            }
            ?.sortedBy { it.name.lowercase() }
            .orEmpty()
    }

    actual fun readText(filePath: String): String? {
        val file = File(filePath)
        return if (file.exists() && file.isFile) file.readText() else null
    }

    actual fun writeText(filePath: String, content: String): Boolean {
        return runCatching {
            val file = File(filePath)
            file.parentFile?.mkdirs()
            file.writeText(content)
            true
        }.getOrDefault(false)
    }

    actual fun exists(path: String): Boolean = File(path).exists()
}
