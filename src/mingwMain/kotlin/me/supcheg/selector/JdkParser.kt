package me.supcheg.selector

import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlinx.io.readString
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNamingStrategy

typealias JdkParser = (path: Path) -> Jdk?

@Serializable private data class Package(val installFolderName: String)

@Serializable
private data class Document(
    val sharedIndexAliases: List<String> = emptyList(),
    val packages: List<Package> = emptyList(),
)

private val intellijJson = Json {
    namingStrategy = JsonNamingStrategy.SnakeCase
    ignoreUnknownKeys = true
    coerceInputValues = true
}

internal fun parseIntellijDocument(text: String, rootDirectory: Path): Jdk? =
    runCatching {
            val document = intellijJson.decodeFromString<Document>(text)
            val key = document.sharedIndexAliases.firstOrNull() ?: return@runCatching null
            val folderName =
                document.packages.firstOrNull()?.installFolderName ?: return@runCatching null
            Jdk(key, Path(rootDirectory, folderName))
        }
        .getOrNull()

fun intellij(rootDirectory: Path): JdkParser = { path ->
    val isIntellijFile =
        path.name.substringAfterLast('.', "") == "intellij" &&
            SystemFileSystem.metadataOrNull(path)?.isDirectory == false
    if (!isIntellijFile) {
        null
    } else {
        runCatching {
                val text = SystemFileSystem.source(path).buffered().use { it.readString() }
                parseIntellijDocument(text, rootDirectory)
            }
            .getOrNull()
    }
}
