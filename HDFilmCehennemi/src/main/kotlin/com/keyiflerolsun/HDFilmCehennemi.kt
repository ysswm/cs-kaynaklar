package com.keyiflerolsun

import android.util.Base64
import android.util.Log
import com.fasterxml.jackson.databind.ObjectMapper
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.LoadResponse.Companion.addActors
import com.lagradost.cloudstream3.utils.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import org.jsoup.nodes.Element
import java.net.URLEncoder

class HDFilmCehennemi : MainAPI() {
    override var mainUrl              = "https://www.hdfilmcehennemi2.biz"
    override var name                 = "HDFilmCehennemi"
    override val hasMainPage          = true
    override var lang                 = "tr"
    override val hasQuickSearch       = true
    override val hasChromecastSupport = true
    override val hasDownloadSupport   = true
    override val supportedTypes       = setOf(TvType.Movie, TvType.TvSeries)

    override var sequentialMainPage            = false
    override var sequentialMainPageDelay       = 0L
    override var sequentialMainPageScrollDelay = 0L

    private val mapper = ObjectMapper()

    override val mainPage = mainPageOf(
        "${mainUrl}/filmler/"                         to "Filmler",
        "${mainUrl}/dizi-izle/"                       to "Diziler",
        "${mainUrl}/tur/aksiyon-filmleri-izle/"       to "Aksiyon",
        "${mainUrl}/tur/dram-filmleri/"               to "Dram",
        "${mainUrl}/tur/komedi-filmleri/"             to "Komedi",
        "${mainUrl}/tur/gerilim-filmleri/"            to "Gerilim",
        "${mainUrl}/tur/korku-filmleri/"              to "Korku",
        "${mainUrl}/tur/bilim-kurgu-filmleri-izle/"   to "Bilim Kurgu",
        "${mainUrl}/tur/fantastik-filmleri/"          to "Fantastik",
        "${mainUrl}/tur/macera-filmleri/"             to "Macera",
        "${mainUrl}/tur/romantik-filmler/"            to "Romantik",
        "${mainUrl}/tur/animasyon-film-izle/"         to "Animasyon",
        "${mainUrl}/tur/suc-filmleri/"                to "Suç",
        "${mainUrl}/tur/gizem-filmleri/"              to "Gizem",
        "${mainUrl}/tur/aile-filmleri/"               to "Aile",
        "${mainUrl}/tur/biyografi-filmleri/"          to "Biyografi",
        "${mainUrl}/tur/tarih-filmleri/"              to "Tarih",
        "${mainUrl}/tur/spor-filmleri/"               to "Spor",
        "${mainUrl}/tur/western-filmleri/"            to "Western",
        "${mainUrl}/tur/muzik-filmleri/"              to "Müzik",
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val url      = if (page <= 1) request.data else "${request.data}?page=$page"
        val document = app.get(url).document
        val items    = document.select("a[class*=group/poster]").mapNotNull { it.toMainPageResult() }
        return newHomePageResponse(request.name, items, hasNext = items.isNotEmpty())
    }

    private fun Element.toMainPageResult(): SearchResponse? {
        val href      = fixUrlNull(this.attr("href")) ?: return null
        val title     = this.selectFirst("h3")?.text()?.trim()?.ifEmpty { null } ?: return null
        val imgEl     = this.selectFirst("img")
        val posterUrl = fixUrlNull(imgEl?.attr("data-src")?.ifEmpty { null } ?: imgEl?.attr("src"))
        val isSeries  = href.contains("/dizi/")

        return if (isSeries) {
            newTvSeriesSearchResponse(title, href, TvType.TvSeries) {
                this.posterUrl = posterUrl
            }
        } else {
            newMovieSearchResponse(title, href, TvType.Movie) {
                this.posterUrl = posterUrl
            }
        }
    }

    @Suppress("UNCHECKED_CAST")
    override suspend fun search(query: String): List<SearchResponse> {
        val encoded  = URLEncoder.encode(query, "UTF-8")
        val response = app.get(
            "${mainUrl}/api/search?q=$encoded",
            headers = mapOf(
                "X-Requested-With" to "XMLHttpRequest",
                "Accept"           to "application/json"
            )
        )
        val body = response.text
        if (body.isBlank()) return emptyList()

        return runCatching {
            val root = mapper.readValue(body, Map::class.java) as Map<String, Any>
            val data = root["data"] as? List<*> ?: return@runCatching emptyList()
            data.mapNotNull { item ->
                val map       = item as? Map<*, *> ?: return@mapNotNull null
                val title     = map["title"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val slug      = map["slug"]?.toString()?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val href      = fixUrlNull("${mainUrl}/${slug.trimStart('/')}") ?: return@mapNotNull null
                val posterUrl = fixUrlNull(map["posterUrl"]?.toString())
                val type      = map["contentableType"]?.toString() ?: ""
                val isSeries  = type.contains("Series", ignoreCase = true) || href.contains("/dizi/")
                val year      = map["releaseYear"]?.toString()?.toIntOrNull()
                val rating    = map["imdbRating"]?.toString()

                if (isSeries) {
                    newTvSeriesSearchResponse(title, href, TvType.TvSeries) {
                        this.posterUrl = posterUrl
                        this.year      = year
                        this.score     = Score.from10(rating ?: "")
                    }
                } else {
                    newMovieSearchResponse(title, href, TvType.Movie) {
                        this.posterUrl = posterUrl
                        this.year      = year
                        this.score     = Score.from10(rating ?: "")
                    }
                }
            }
        }.getOrElse {
            Log.e("HDCH", "Arama parse hatası: ${it.message}")
            emptyList()
        }
    }

    override suspend fun quickSearch(query: String): List<SearchResponse> = search(query)

    @Suppress("UNCHECKED_CAST")
    override suspend fun load(url: String): LoadResponse? {
        val document = app.get(url).document

        val ldJson = document.selectFirst("script[type=\"application/ld+json\"]")?.data().orEmpty()
        val ld = runCatching {
            if (ldJson.isNotBlank()) mapper.readValue(ldJson, Map::class.java) as Map<String, Any> else emptyMap()
        }.getOrDefault(emptyMap())

        val title = ld["name"]?.toString()?.takeIf { it.isNotBlank() }
            ?: document.selectFirst("h1")?.text()?.trim()?.takeIf { it.isNotBlank() }
            ?: return null
        val description = ld["description"]?.toString()?.takeIf { it.isNotBlank() }
            ?: document.selectFirst("meta[name=description]")?.attr("content")
        val posterUrl = fixUrlNull(
            ld["image"]?.toString()?.takeIf { it.isNotBlank() }
                ?: document.selectFirst("meta[property=og:image]")?.attr("content")
        )
        val year      = ld["dateCreated"]?.toString()?.substringBefore("-")?.toIntOrNull()
        val ratingObj = ld["aggregateRating"] as? Map<*, *>
        val rating    = ratingObj?.get("ratingValue")?.toString() ?: ""
        val actors    = mutableListOf<Actor>()
        (ld["actor"] as? List<*> ?: emptyList<Any>()).forEach { a ->
            val am = a as? Map<*, *> ?: return@forEach
            val aName = am["name"]?.toString()?.takeIf { it.isNotBlank() } ?: return@forEach
            actors.add(Actor(name = aName))
        }
        val tags = (ld["genre"] as? List<*> ?: emptyList<Any>()).mapNotNull { it?.toString() }

        val isSeries = url.contains("/dizi/")
        if (!isSeries) {
            return newMovieLoadResponse(title, url, TvType.Movie, url) {
                this.posterUrl           = posterUrl
                this.backgroundPosterUrl = posterUrl
                this.plot                = description
                this.year                = year
                this.tags                = tags
                this.score               = Score.from10(rating)
                addActors(actors)
            }
        }

        val episodes = mutableListOf<Episode>()
        val seenEps  = mutableSetOf<String>()
        document.select("a[href]").forEach { el ->
            val epHref = fixUrlNull(el.attr("href")) ?: return@forEach
            if (!epHref.contains("/sezon-") || !epHref.contains("/bolum-")) return@forEach
            if (!seenEps.add(epHref)) return@forEach

            val epName  = el.text().trim()
            val m       = Regex("""sezon-(\d+)/bolum-(\d+)""").find(epHref)
            val season  = m?.groupValues?.get(1)?.toIntOrNull() ?: 1
            val episode = m?.groupValues?.get(2)?.toIntOrNull() ?: 1

            episodes.add(newEpisode(epHref) {
                this.name      = epName.ifEmpty { "$season. Sezon $episode. Bölüm" }
                this.season    = season
                this.episode   = episode
                this.posterUrl = posterUrl
            })
        }

        return newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes) {
            this.posterUrl           = posterUrl
            this.backgroundPosterUrl = posterUrl
            this.plot                = description
            this.year                = year
            this.tags                = tags
            this.score               = Score.from10(rating)
            addActors(actors)
        }
    }

    private data class PlayerEntry(
        val url: String,
        val serviceName: String,
        val quality: String
    )

    @Suppress("UNCHECKED_CAST")
    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        val document = app.get(data).document
        val entries  = mutableListOf<PlayerEntry>()

        val element = document.selectFirst("[data-video-player]")
        val xData   = element?.attr("x-data")
        if (!xData.isNullOrBlank()) {
            val jsonArg = Regex("""JSON\.parse\('(.*?)'\)""", RegexOption.DOT_MATCHES_ALL)
                .find(xData)?.groupValues?.get(1)
            if (!jsonArg.isNullOrBlank()) {
                runCatching {
                    val unescaped = unescapeUnicode(jsonArg)
                    val videos    = mapper.readValue(unescaped, Map::class.java) as Map<String, Any>
                    videos.forEach { (_, items) ->
                        (items as? List<*> ?: emptyList<Any>()).forEach { item ->
                            val itemMap     = item as? Map<*, *> ?: return@forEach
                            val link        = itemMap["link"]?.toString() ?: return@forEach
                            val slug        = itemMap["slug"]?.toString() ?: ""
                            val serviceName = itemMap["service_name"]?.toString() ?: "Player"
                            val quality     = itemMap["quality"]?.toString() ?: "HD"
                            val template    = itemMap["template"]?.toString() ?: ""
                            val decoded     = String(Base64.decode(template, Base64.DEFAULT), Charsets.UTF_8)
                            val iframeHtml  = decoded
                                .replace("{url}", link)
                                .replace("{slug}", slug)
                            val iframeSrc   = Regex("""(?:data-src|src)=["']([^"']+)["']""")
                                .find(iframeHtml)?.groupValues?.get(1) ?: return@forEach
                            val playerUrl   = if (iframeSrc.startsWith("//")) "https:$iframeSrc" else iframeSrc
                            entries.add(PlayerEntry(playerUrl, serviceName, quality))
                        }
                    }
                }.onFailure {
                    Log.e("HDCH", "x-data parse hatası: ${it.message}")
                }
            }
        }

        if (entries.isEmpty()) {
            document.select("iframe[src], iframe[data-src]").forEach { ifr ->
                val src = ifr.attr("data-src").ifBlank { ifr.attr("src") }
                if (src.isNotBlank()) {
                    val playerUrl = if (src.startsWith("//")) "https:$src" else src
                    entries.add(PlayerEntry(playerUrl, "Player", "HD"))
                }
            }
        }

        val uniqueEntries = entries.distinctBy { it.url }
        coroutineScope {
            uniqueEntries.forEach { entry ->
                launch {
                    try {
                        when {
                            entry.url.contains("vidload.top") -> {
                                vidloadExtract(entry.url, entry.serviceName, entry.quality, callback)
                            }
                            entry.url.contains("vidmoly") -> {
                                vidmolyExtract(entry.url, entry.serviceName, entry.quality, callback)
                                loadExtractor(entry.url, data, subtitleCallback, callback)
                            }
                            else -> {
                                loadExtractor(entry.url, data, subtitleCallback, callback)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("HDCH", "Player hatası [${entry.url}]: ${e.message}")
                    }
                }
            }
        }

        return uniqueEntries.isNotEmpty()
    }

    @Suppress("UNCHECKED_CAST")
    private suspend fun vidloadExtract(
        playerUrl: String,
        serviceName: String,
        quality: String,
        callback: (ExtractorLink) -> Unit
    ) {
        val document = app.get(playerUrl, headers = mapOf("Referer" to mainUrl)).document
        val script   = document.select("script").joinToString("\n") { it.data() }
        val m        = Regex("""jwplayer\('[^']+'\)\.setup\(JSON\.parse\('(.*?)'\)\)""", RegexOption.DOT_MATCHES_ALL)
            .find(script) ?: return
        val unescaped = unescapeJsString(m.groupValues[1])
        try {
            val setup = mapper.readValue(unescaped, Map::class.java) as Map<String, Any>
            val file  = setup["file"]?.toString()?.takeIf { it.isNotBlank() } ?: return
            callback(
                newExtractorLink(
                    source = "Vidload",
                    name   = "$serviceName $quality",
                    url    = file,
                    type   = ExtractorLinkType.M3U8
                ) {
                    this.referer = playerUrl
                    this.quality = Qualities.Unknown.value
                }
            )
        } catch (_: Exception) {
        }
    }

    private fun unescapeJsString(s: String): String {
        val sb = StringBuilder(s.length)
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (c != '\\' || i + 1 >= s.length) {
                sb.append(c)
                i++
                continue
            }
            val n = s[i + 1]
            when (n) {
                'u' -> {
                    if (i + 5 < s.length) {
                        val code = s.substring(i + 2, i + 6).toIntOrNull(16)
                        if (code != null) {
                            sb.append(code.toChar())
                            i += 6
                            continue
                        }
                    }
                    sb.append(n)
                    i += 2
                }
                'x' -> {
                    if (i + 3 < s.length) {
                        val code = s.substring(i + 2, i + 4).toIntOrNull(16)
                        if (code != null) {
                            sb.append(code.toChar())
                            i += 4
                            continue
                        }
                    }
                    sb.append(n)
                    i += 2
                }
                'n' -> { sb.append('\n'); i += 2 }
                'r' -> { sb.append('\r'); i += 2 }
                't' -> { sb.append('\t'); i += 2 }
                'b' -> { sb.append('\b'); i += 2 }
                'f' -> { sb.append('\u000C'); i += 2 }
                else -> { sb.append(n); i += 2 }
            }
        }
        return sb.toString()
    }

    private suspend fun vidmolyExtract(
        playerUrl: String,
        serviceName: String,
        quality: String,
        callback: (ExtractorLink) -> Unit
    ) {
        val document = app.get(playerUrl, headers = mapOf("Referer" to mainUrl)).document
        val script   = document.select("script").joinToString("\n") { it.data() }
        val m        = Regex("""sources:\s*\[\s*\{\s*file:\s*["']([^"']+)["']""").find(script) ?: return
        val file     = m.groupValues[1]
        callback(
            newExtractorLink(
                source = "VidMoly",
                name   = "$serviceName $quality",
                url    = file,
                type   = ExtractorLinkType.M3U8
            ) {
                this.referer = playerUrl
                this.quality = Qualities.Unknown.value
            }
        )
    }

    private fun unescapeUnicode(s: String): String {
        return Regex("""\\u([0-9a-fA-F]{4})""").replace(s) { match ->
            val code = Integer.parseInt(match.groupValues[1], 16)
            String(Character.toChars(code))
        }
    }
}
