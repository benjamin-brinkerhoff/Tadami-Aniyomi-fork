package com.tadami.shared.source.local

enum class LocalMediaKind(val folderName: String, val extensions: Set<String>) {
    NOVEL("novel", setOf("epub", "fb2", "txt", "html", "htm", "md")),
    MANGA("manga", setOf("cbz", "cbr", "zip", "rar", "7z", "pdf")),
    ANIME("anime", setOf("mp4", "mkv", "webm", "mov", "m4v", "m3u8")),
}

data class LocalCatalogItem(
    val kind: LocalMediaKind,
    val title: String,
    val path: String,
    val isDirectory: Boolean,
    val extension: String?,
)

/**
 * KMP local source catalog scanning Documents/Tadami/local/{novel,manga,anime}.
 */
class LocalSourceCatalog(
    private val fileSystem: LocalFileSystem = LocalFileSystem(),
) {
    fun rootFor(kind: LocalMediaKind): String =
        "${fileSystem.documentsRootPath().trimEnd('/')}/${kind.folderName}"

    fun ensureAllDirectories() {
        LocalMediaKind.entries.forEach { kind ->
            fileSystem.ensureDirectory(rootFor(kind))
        }
    }

    fun scan(kind: LocalMediaKind): List<LocalCatalogItem> {
        val root = rootFor(kind)
        if (!fileSystem.exists(root)) return emptyList()
        return fileSystem.listEntries(root).mapNotNull { entry ->
            if (entry.name.startsWith(".")) return@mapNotNull null
            if (entry.isDirectory) {
                LocalCatalogItem(
                    kind = kind,
                    title = entry.name,
                    path = entry.path,
                    isDirectory = true,
                    extension = null,
                )
            } else {
                val ext = entry.name.substringAfterLast('.', missingDelimiterValue = "").lowercase()
                if (ext !in kind.extensions) return@mapNotNull null
                LocalCatalogItem(
                    kind = kind,
                    title = entry.name.substringBeforeLast('.'),
                    path = entry.path,
                    isDirectory = false,
                    extension = ext,
                )
            }
        }
    }

    companion object {
        fun classifyExtension(fileName: String): LocalMediaKind? {
            val ext = fileName.substringAfterLast('.', missingDelimiterValue = "").lowercase()
            return LocalMediaKind.entries.firstOrNull { ext in it.extensions }
        }
    }
}
