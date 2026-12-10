package com.example.data

import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

enum class ModPlatformSource(val label: String) {
    ALL("All Sources"),
    MODRINTH("Modrinth"),
    CURSEFORGE("CurseForge"),
    VELOCITY("Velocity Hub")
}

data class PlatformModResult(
    val id: String,
    val platform: ModPlatformSource,
    val name: String,
    val author: String,
    val summary: String,
    val category: String,
    val sourceVersion: String,
    val format: String,
    val loaders: List<String>,
    val downloads: String,
    val iconUrl: String?,
    val projectUrl: String,
    val isLiveApiResult: Boolean
)

data class PlatformSearchResponse(
    val items: List<PlatformModResult>,
    val isLiveModrinth: Boolean,
    val isLiveCurseForge: Boolean,
    val curseForgeKeyMissing: Boolean,
    val statusNote: String
)

class ModPlatformRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun hasCurseForgeKey(): Boolean {
        val key = runCatching { BuildConfig.CURSEFORGE_API_KEY }.getOrDefault("")
        return key.isNotBlank() && !key.startsWith("MY_")
    }

    suspend fun searchMods(
        query: String,
        source: ModPlatformSource,
        categoryFilter: String
    ): PlatformSearchResponse = withContext(Dispatchers.IO) {
        val cleanQuery = query.trim()
        val results = mutableListOf<PlatformModResult>()
        var liveModrinthOk = false
        var liveCurseForgeOk = false
        val cfKeyAvailable = hasCurseForgeKey()
        val notes = mutableListOf<String>()

        if (source == ModPlatformSource.ALL || source == ModPlatformSource.MODRINTH) {
            val modrinthRes = fetchModrinth(cleanQuery, categoryFilter)
            if (modrinthRes.isNotEmpty()) {
                liveModrinthOk = true
                results.addAll(modrinthRes)
            } else {
                results.addAll(curatedModrinthFallback(cleanQuery, categoryFilter))
                notes.add("Modrinth offline fallback")
            }
        }

        if (source == ModPlatformSource.ALL || source == ModPlatformSource.CURSEFORGE) {
            if (cfKeyAvailable) {
                val cfRes = fetchCurseForge(cleanQuery, categoryFilter)
                if (cfRes.isNotEmpty()) {
                    liveCurseForgeOk = true
                    results.addAll(cfRes)
                } else {
                    results.addAll(curatedCurseForgeFallback(cleanQuery, categoryFilter))
                    notes.add("CurseForge fallback")
                }
            } else {
                results.addAll(curatedCurseForgeFallback(cleanQuery, categoryFilter))
                notes.add("CurseForge curated mode (add CURSEFORGE_API_KEY in Secrets for live API)")
            }
        }

        if (source == ModPlatformSource.ALL || source == ModPlatformSource.VELOCITY) {
            val localMapped = VelocityCatalogData.catalogMods.map { item ->
                PlatformModResult(
                    id = item.id,
                    platform = ModPlatformSource.VELOCITY,
                    name = item.name,
                    author = item.author,
                    summary = item.summary,
                    category = item.category,
                    sourceVersion = item.sourceVersion,
                    format = item.format,
                    loaders = listOf(item.format),
                    downloads = item.downloads,
                    iconUrl = null,
                    projectUrl = "https://velocityclient.gg/mods/${item.id}",
                    isLiveApiResult = false
                )
            }.filter { mod ->
                (cleanQuery.isEmpty() || cleanQuery.lowercase() in mod.name.lowercase() || cleanQuery.lowercase() in mod.summary.lowercase()) &&
                    (categoryFilter == "All" || categoryFilter in mod.category)
            }
            results.addAll(localMapped)
        }

        val statusSummary = buildString {
            if (liveModrinthOk) append("Modrinth Live API connected")
            if (liveCurseForgeOk) {
                if (isNotEmpty()) append(" • ")
                append("CurseForge Live API connected")
            }
            if (notes.isNotEmpty()) {
                if (isNotEmpty()) append(" • ")
                append(notes.joinToString(" • "))
            }
            if (isEmpty()) append("Velocity local catalog")
        }

        PlatformSearchResponse(
            items = results,
            isLiveModrinth = liveModrinthOk,
            isLiveCurseForge = liveCurseForgeOk,
            curseForgeKeyMissing = !cfKeyAvailable,
            statusNote = statusSummary
        )
    }

    private fun fetchModrinth(query: String, categoryFilter: String): List<PlatformModResult> = runCatching {
        val q = URLEncoder.encode(query.ifEmpty { "pvp optimization shader" }, "UTF-8")
        val projectTypeFacet = when {
            categoryFilter.contains("Shader", ignoreCase = true) -> "[[\"project_type:shader\"]]"
            categoryFilter.contains("Resource", ignoreCase = true) -> "[[\"project_type:resourcepack\"]]"
            else -> "[[\"project_type:mod\",\"project_type:resourcepack\",\"project_type:shader\"]]"
        }
        val facets = URLEncoder.encode(projectTypeFacet, "UTF-8")
        val url = "https://api.modrinth.com/v2/search?query=$q&facets=$facets&limit=10"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "VelocityClient-Android/1.0")
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string() ?: return emptyList()
            val root = JSONObject(body)
            val hits = root.optJSONArray("hits") ?: return emptyList()
            val list = mutableListOf<PlatformModResult>()
            for (i in 0 until hits.length()) {
                val obj = hits.getJSONObject(i)
                val projectType = obj.optString("project_type", "mod")
                val versionsArr = obj.optJSONArray("versions")
                val latestVer = if (versionsArr != null && versionsArr.length() > 0) {
                    versionsArr.optString(versionsArr.length() - 1, "1.21.4")
                } else "1.21.4"
                val catsArr = obj.optJSONArray("categories")
                val loaders = mutableListOf<String>()
                if (catsArr != null) {
                    for (c in 0 until catsArr.length()) {
                        val cat = catsArr.optString(c)
                        if (cat in listOf("fabric", "forge", "neoforge", "quilt", "iris", "optifine")) {
                            loaders.add(cat.replaceFirstChar { it.uppercase() })
                        }
                    }
                }
                val formatGuess = when (projectType) {
                    "resourcepack", "shader" -> "Java Resource .zip"
                    else -> if ("Forge" in loaders) "Java Forge .jar" else "Java Fabric .jar"
                }
                val catLabel = when (projectType) {
                    "shader" -> "Shader/Render"
                    "resourcepack" -> "Resource Pack"
                    else -> "Java Mod"
                }
                val slug = obj.optString("slug", obj.optString("project_id"))
                list.add(
                    PlatformModResult(
                        id = "mr_${obj.optString("project_id")}",
                        platform = ModPlatformSource.MODRINTH,
                        name = obj.optString("title", "Modrinth Project"),
                        author = obj.optString("author", "Modrinth"),
                        summary = obj.optString("description", ""),
                        category = catLabel,
                        sourceVersion = latestVer,
                        format = formatGuess,
                        loaders = loaders.ifEmpty { listOf("Fabric") },
                        downloads = formatDownloads(obj.optInt("downloads", 0)),
                        iconUrl = obj.optString("icon_url").takeIf { it.isNotBlank() },
                        projectUrl = "https://modrinth.com/$projectType/$slug",
                        isLiveApiResult = true
                    )
                )
            }
            list
        }
    }.getOrDefault(emptyList())

    private fun fetchCurseForge(query: String, categoryFilter: String): List<PlatformModResult> = runCatching {
        val apiKey = BuildConfig.CURSEFORGE_API_KEY
        if (apiKey.isBlank() || apiKey.startsWith("MY_")) return emptyList()
        val q = URLEncoder.encode(query.ifEmpty { "pvp" }, "UTF-8")
        val classId = when {
            categoryFilter.contains("Resource", ignoreCase = true) -> 12
            categoryFilter.contains("Shader", ignoreCase = true) -> 6552
            else -> 6
        }
        val url = "https://api.curseforge.com/v1/mods/search?gameId=432&classId=$classId&searchFilter=$q&pageSize=10&sortField=2&sortOrder=desc"
        val req = Request.Builder()
            .url(url)
            .header("x-api-key", apiKey)
            .header("Accept", "application/json")
            .build()

        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return emptyList()
            val body = resp.body?.string() ?: return emptyList()
            val root = JSONObject(body)
            val data = root.optJSONArray("data") ?: return emptyList()
            val list = mutableListOf<PlatformModResult>()
            for (i in 0 until data.length()) {
                val obj = data.getJSONObject(i)
                val authors = obj.optJSONArray("authors")
                val authorName = if (authors != null && authors.length() > 0) {
                    authors.getJSONObject(0).optString("name", "CurseForge")
                } else "CurseForge"
                val logo = obj.optJSONObject("logo")?.optString("thumbnailUrl")?.takeIf { it.isNotBlank() }
                val links = obj.optJSONObject("links")
                val website = links?.optString("websiteUrl") ?: "https://www.curseforge.com/minecraft"
                val latestFiles = obj.optJSONArray("latestFilesIndexes")
                val gameVer = if (latestFiles != null && latestFiles.length() > 0) {
                    latestFiles.getJSONObject(0).optString("gameVersion", "1.21.1")
                } else "1.21.1"

                list.add(
                    PlatformModResult(
                        id = "cf_${obj.optInt("id")}",
                        platform = ModPlatformSource.CURSEFORGE,
                        name = obj.optString("name", "CurseForge Mod"),
                        author = authorName,
                        summary = obj.optString("summary", ""),
                        category = if (classId == 6552) "Shader/Render" else if (classId == 12) "Resource Pack" else "Java Mod",
                        sourceVersion = gameVer,
                        format = if (classId == 6) "Java Forge .jar" else "Java Resource .zip",
                        loaders = listOf("Forge", "NeoForge"),
                        downloads = formatDownloads(obj.optLong("downloadCount", 0L).toInt()),
                        iconUrl = logo,
                        projectUrl = website,
                        isLiveApiResult = true
                    )
                )
            }
            list
        }
    }.getOrDefault(emptyList())

    private fun curatedModrinthFallback(query: String, categoryFilter: String): List<PlatformModResult> {
        val q = query.lowercase()
        return listOf(
            PlatformModResult(
                id = "mr_sodium",
                platform = ModPlatformSource.MODRINTH,
                name = "Sodium",
                author = "jellysquid3",
                summary = "Modern rendering engine and client-side optimization mod for Minecraft. Convert shader/HUD hooks to Velocity RenderDragon.",
                category = "Java Mod",
                sourceVersion = "1.21.4",
                format = "Java Fabric .jar",
                loaders = listOf("Fabric", "NeoForge"),
                downloads = "42.1M",
                iconUrl = null,
                projectUrl = "https://modrinth.com/mod/sodium",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "mr_iris",
                platform = ModPlatformSource.MODRINTH,
                name = "Iris Shaders",
                author = "coderbot",
                summary = "Modern shaders mod compatible with OptiFine shader packs. Export uniforms directly into Velocity Shader Manager.",
                category = "Shader/Render",
                sourceVersion = "1.21.4",
                format = "Java Fabric .jar",
                loaders = listOf("Fabric", "NeoForge"),
                downloads = "28.6M",
                iconUrl = null,
                projectUrl = "https://modrinth.com/mod/iris",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "mr_simple_voice",
                platform = ModPlatformSource.MODRINTH,
                name = "Simple Voice Chat",
                author = "henkelmax",
                summary = "Proximity voice chat mod for Minecraft servers & SMPs with group channels and push-to-talk.",
                category = "Utility Mod",
                sourceVersion = "1.21.4",
                format = "Java Fabric .jar",
                loaders = listOf("Fabric", "Forge"),
                downloads = "34.9M",
                iconUrl = null,
                projectUrl = "https://modrinth.com/plugin/simple-voice-chat",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "mr_flashback",
                platform = ModPlatformSource.MODRINTH,
                name = "Flashback Replay",
                author = "Moulberry",
                summary = "High-performance replay recording & keyframe camera path mod.",
                category = "Utility Mod",
                sourceVersion = "1.21.1",
                format = "Java Fabric .jar",
                loaders = listOf("Fabric"),
                downloads = "1.8M",
                iconUrl = null,
                projectUrl = "https://modrinth.com/mod/flashback",
                isLiveApiResult = false
            )
        ).filter { item ->
            (q.isEmpty() || q in item.name.lowercase() || q in item.summary.lowercase()) &&
                (categoryFilter == "All" || categoryFilter in item.category)
        }
    }

    private fun curatedCurseForgeFallback(query: String, categoryFilter: String): List<PlatformModResult> {
        val q = query.lowercase()
        return listOf(
            PlatformModResult(
                id = "cf_jei",
                platform = ModPlatformSource.CURSEFORGE,
                name = "Just Enough Items (JEI)",
                author = "mezz",
                summary = "Item & recipe viewer for Forge/NeoForge. Universal Converter maps recipe JSONs to Bedrock Script UI.",
                category = "Java Mod",
                sourceVersion = "1.21.1",
                format = "Java Forge .jar",
                loaders = listOf("Forge", "NeoForge", "Fabric"),
                downloads = "392M",
                iconUrl = null,
                projectUrl = "https://www.curseforge.com/minecraft/mc-mods/jei",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "cf_complementary",
                platform = ModPlatformSource.CURSEFORGE,
                name = "Complementary Reimagined",
                author = "EminGT",
                summary = "High-clarity volumetric shader pack tuned for crisp block outlines and glowing ores.",
                category = "Shader/Render",
                sourceVersion = "1.21.4",
                format = "Java Resource .zip",
                loaders = listOf("Iris", "OptiFine"),
                downloads = "44.2M",
                iconUrl = null,
                projectUrl = "https://www.curseforge.com/minecraft/shaders/complementary-reimagined",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "cf_apple_skin",
                platform = ModPlatformSource.CURSEFORGE,
                name = "AppleSkin PvP HUD",
                author = "squeek502",
                summary = "Displays saturation, exhaustion, and armor/food combat HUD metrics.",
                category = "PvP Client",
                sourceVersion = "1.21.1",
                format = "Java Forge .jar",
                loaders = listOf("Forge", "Fabric"),
                downloads = "145M",
                iconUrl = null,
                projectUrl = "https://www.curseforge.com/minecraft/mc-mods/appleskin",
                isLiveApiResult = false
            ),
            PlatformModResult(
                id = "cf_actions_stuff",
                platform = ModPlatformSource.CURSEFORGE,
                name = "Faithful 32x Bedrock PvP",
                author = "FaithfulTeam",
                summary = "Crisp 32x pixel-faithful textures formatted for Bedrock .mcpack and Java .zip.",
                category = "Resource Pack",
                sourceVersion = "1.21.50",
                format = "Bedrock .mcpack",
                loaders = listOf("Bedrock", "Java"),
                downloads = "19.4M",
                iconUrl = null,
                projectUrl = "https://www.curseforge.com/minecraft-bedrock",
                isLiveApiResult = false
            )
        ).filter { item ->
            (q.isEmpty() || q in item.name.lowercase() || q in item.summary.lowercase()) &&
                (categoryFilter == "All" || categoryFilter in item.category)
        }
    }

    private fun formatDownloads(count: Int): String = when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000f)
        count >= 1_000 -> String.format("%.1fK", count / 1_000f)
        else -> count.toString()
    }
}
