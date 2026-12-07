package com.tadami.shared.backup

import kotlinx.serialization.decodeFromByteArray
import kotlinx.serialization.encodeToByteArray
import kotlinx.serialization.protobuf.ProtoBuf

object BackupCodec {
    private val protoBuf = ProtoBuf {
        encodeDefaults = false
    }

    fun encode(backup: TadamiBackup): ByteArray = protoBuf.encodeToByteArray(backup)

    fun decode(bytes: ByteArray): TadamiBackup = protoBuf.decodeFromByteArray(bytes)
}
