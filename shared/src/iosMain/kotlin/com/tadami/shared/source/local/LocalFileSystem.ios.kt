package com.tadami.shared.source.local

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.ObjCObjectVar
import kotlinx.cinterop.alloc
import kotlinx.cinterop.memScoped
import kotlinx.cinterop.ptr
import kotlinx.cinterop.value
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSFileSize
import platform.Foundation.NSFileType
import platform.Foundation.NSFileTypeDirectory
import platform.Foundation.NSNumber
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
actual class LocalFileSystem {
    private val fileManager: NSFileManager = NSFileManager.defaultManager

    actual fun documentsRootPath(): String {
        val paths = NSSearchPathForDirectoriesInDomains(
            NSDocumentDirectory,
            NSUserDomainMask,
            true,
        )
        val base = (paths.firstOrNull() as? String).orEmpty().trimEnd('/')
        return "$base/Tadami/local"
    }

    actual fun ensureDirectory(path: String): Boolean {
        if (fileManager.fileExistsAtPath(path)) return true
        return fileManager.createDirectoryAtPath(
            path = path,
            withIntermediateDirectories = true,
            attributes = null,
            error = null,
        )
    }

    actual fun listEntries(directoryPath: String): List<LocalFileEntry> {
        val names = fileManager.contentsOfDirectoryAtPath(directoryPath, error = null)
            ?.mapNotNull { it as? String }
            ?: return emptyList()
        return names.map { name ->
            val fullPath = "${directoryPath.trimEnd('/')}/$name"
            val attrs = fileManager.attributesOfItemAtPath(fullPath, error = null)
            val isDir = attrs?.get(NSFileType) == NSFileTypeDirectory
            val size = (attrs?.get(NSFileSize) as? NSNumber)?.longValue ?: 0L
            LocalFileEntry(
                name = name,
                path = fullPath,
                isDirectory = isDir,
                sizeBytes = if (isDir) 0L else size,
            )
        }.sortedBy { it.name.lowercase() }
    }

    actual fun readText(filePath: String): String? {
        if (!fileManager.fileExistsAtPath(filePath)) return null
        return memScoped {
            val err = alloc<ObjCObjectVar<platform.Foundation.NSError?>>()
            NSString.stringWithContentsOfFile(filePath, encoding = NSUTF8StringEncoding, error = err.ptr)
        }
    }

    actual fun writeText(filePath: String, content: String): Boolean {
        val parent = filePath.substringBeforeLast('/', missingDelimiterValue = "")
        if (parent.isNotEmpty()) {
            ensureDirectory(parent)
        }
        val nsString = NSString.create(string = content)
        return nsString.writeToFile(
            path = filePath,
            atomically = true,
            encoding = NSUTF8StringEncoding,
            error = null,
        )
    }

    actual fun exists(path: String): Boolean = fileManager.fileExistsAtPath(path)
}
