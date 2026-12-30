package dev.fckplay.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Корневой индекс репозитория (f_ckplay.json)
 */
@Serializable
data class RepoIndex(
    val repo: RepoMeta,
    val apps: List<AppEntry>
)

@Serializable
data class RepoMeta(
    val name: String,
    val author: String,
    val github: String,
    val verified: Boolean
)

@Serializable
data class AppEntry(
    val id: String,
    val name: String,
    val version: String,
    val author: String,
    val description: String,
    val platform: String, // android|windows|linux
    val files: List<AppFile>
)

@Serializable
data class AppFile(
    val name: String, // имя файла, например app-1.2.3.apk
    val platform: String,
    val size: Long, // байты
    val sha256: String // hex
)