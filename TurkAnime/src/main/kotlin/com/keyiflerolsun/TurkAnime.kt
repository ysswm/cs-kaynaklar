// ! Bu araç @keyiflerolsun tarafından | @KekikAkademi için yazılmıştır.

package com.keyiflerolsun

import android.util.Base64
import android.util.Log
import com.lagradost.cloudstream3.*
import com.lagradost.cloudstream3.extractors.helper.AesHelper
import com.lagradost.cloudstream3.utils.*
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import org.jsoup.nodes.Element
import java.net.URLEncoder
import java.util.concurrent.atomic.AtomicBoolean

class TurkAnime : MainAPI() {
    override var mainUrl              = "https://turkanime.to"
    override var name                 = "TurkAnime"
    override val hasMainPage          = true
    override var lang                 = "tr"
    override val hasQuickSearch       = false
    override val supportedTypes       = setOf(TvType.Anime)

    override val mainPage = mainPageOf(
        "${mainUrl}/anime-turu/1/Aksiyon"                                   to "Aksiyon",
        "${mainUrl}/anime-turu/3/Arabalar"                                  to "Arabalar",
        "${mainUrl}/anime-turu/38/Askeri"                                   to "Askeri",
        "${mainUrl}/anime-turu/5/Avangard"                                  to "Avangard",
        "${mainUrl}/anime-turu/24/Bilim_Kurgu"                              to "Bilim Kurgu",
        "${mainUrl}/anime-turu/16/B%C3%BCy%C3%BC"                           to "Büyü",
        "${mainUrl}/anime-turu/15/%C3%87ocuklar"                            to "Çocuklar",
        "${mainUrl}/anime-turu/37/Do%C4%9Fa%C3%BCst%C3%BC_G%C3%BC%C3%A7ler" to "Doğaüstü Güçler",
        "${mainUrl}/anime-turu/17/D%C3%B6v%C3%BC%C5%9F_Sanatlar%C4%B1"      to "Dövüş Sanatları",
        "${mainUrl}/anime-turu/8/Dram"                                      to "Dram",
        "${mainUrl}/anime-turu/9/Ecchi"                                     to "Ecchi",
        "${mainUrl}/anime-turu/10/Fantastik"                                to "Fantastik",
        "${mainUrl}/anime-turu/41/Gerilim"                                  to "Gerilim",
        "${mainUrl}/anime-turu/7/Gizem"                                     to "Gizem",
        "${mainUrl}/anime-turu/35/Harem"                                    to "Harem",
        "${mainUrl}/anime-turu/43/Josei"                                    to "Josei",
        "${mainUrl}/anime-turu/4/Komedi"                                    to "Komedi",
        "${mainUrl}/anime-turu/14/Korku"                                    to "Korku",
        "${mainUrl}/anime-turu/2/Macera"                                    to "Macera",
        "${mainUrl}/anime-turu/18/Mecha"                                    to "Mecha",
        "${mainUrl}/anime-turu/19/M%C3%BCzik"                               to "Müzik",
        "${mainUrl}/anime-turu/23/Okul"                                     to "Okul",
        "${mainUrl}/anime-turu/11/Oyun"                                     to "Oyun",
        "${mainUrl}/anime-turu/20/Parodi"                                   to "Parodi",
        "${mainUrl}/anime-turu/39/Polisiye"                                 to "Polisiye",
        "${mainUrl}/anime-turu/40/Psikolojik"                               to "Psikolojik",
        "${mainUrl}/anime-turu/22/Romantizm"                                to "Romantizm",
        "${mainUrl}/anime-turu/21/Samuray"                                  to "Samuray",
        "${mainUrl}/anime-turu/42/Seinen"                                   to "Seinen",
        "${mainUrl}/anime-turu/6/%C5%9Eeytanlar"                            to "Şeytanlar",
        "${mainUrl}/anime-turu/25/Shoujo"                                   to "Shoujo",
        "${mainUrl}/anime-turu/26/Shoujo_Ai"                                to "Shoujo Ai",
        "${mainUrl}/anime-turu/27/Shounen"                                  to "Shounen",
        "${mainUrl}/anime-turu/28/Shounen_Ai"                               to "Shounen Ai",
        "${mainUrl}/anime-turu/30/Spor"                                     to "Spor",
        "${mainUrl}/anime-turu/31/S%C3%BCper_G%C3%BC%C3%A7ler"              to "Süper Güçler",
        "${mainUrl}/anime-turu/13/Tarihi"                                   to "Tarihi",
        "${mainUrl}/anime-turu/29/Uzay"                                     to "Uzay",
        "${mainUrl}/anime-turu/32/Vampir"                                   to "Vampir",
        "${mainUrl}/anime-turu/33/Yaoi"                                     to "Yaoi",
        "${mainUrl}/anime-turu/36/Ya%C5%9Famdan_Kesitler"                   to "Yaşamdan Kesitler",
        "${mainUrl}/anime-turu/34/Yuri"                                     to "Yuri",
    )

    override suspend fun getMainPage(page: Int, request: MainPageRequest): HomePageResponse {
        val url      = if (page <= 1) request.data else "${request.data}?sayfa=$page"
        val document = app.get(url).document
        val home     = document.select("article.panel-card.kart, div#orta-icerik div.panel")
            .mapNotNull { it.toMainPageResult() }

        return newHomePageResponse(request.name, home, hasNext = home.isNotEmpty())
    }

    private fun Element.toMainPageResult(): SearchResponse? {
        val linkEl    = this.selectFirst("h2.panel-title a, div.panel-title a") ?: return null
        val title     = linkEl.text().trim().ifEmpty { return null }
        val href      = fixUrlNull(linkEl.attr("href")) ?: return null
        val imgEl     = this.selectFirst("img.kart-afis-gorsel, img")
        val posterUrl = fixUrlNull(imgEl?.attr("src")?.ifEmpty { null } ?: imgEl?.attr("data-src"))
        val score     = this.selectFirst("div.score-badge-sm")?.text()?.trim()

        return newAnimeSearchResponse(title, href, TvType.Anime) {
            this.posterUrl = posterUrl
            this.score     = Score.from10(score)
        }
    }

    override suspend fun search(query: String): List<SearchResponse> {
        val encoded  = URLEncoder.encode(query, "UTF-8")
        val document = app.get("${mainUrl}/ara?q=$encoded").document

        return document.select("article.panel-card.kart, div#orta-icerik div.panel")
            .mapNotNull { it.toMainPageResult() }
    }

    override suspend fun quickSearch(query: String): List<SearchResponse> = search(query)

    override suspend fun load(url: String): LoadResponse? {
        val document = app.get(url).document

        val title = document.selectFirst("h1, div#detayPaylas div.panel-title")
            ?.text()?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        val posterEl = document.selectFirst("img.anime-detay-afis-gorsel, div#detayPaylas div.imaj img")
        val poster   = fixUrlNull(posterEl?.attr("src")?.ifEmpty { null } ?: posterEl?.attr("data-src"))
        val description = document.selectFirst("p.summary, div#detayPaylas p.ozet")?.text()?.trim()
        val year = document.selectFirst("table.anime-bilgi a[href*='/yil/'], div#detayPaylas a[href*='yil/']")
            ?.let { it.text().trim().toIntOrNull() ?: it.attr("href").trimEnd('/').substringAfterLast("/").toIntOrNull() }
        val tags = document.select("a.anime-etiket, div#animedetay a[href*='anime-turu']")
            .map { it.text().trim() }.filter { it.isNotEmpty() }.distinct()
        val score = document.selectFirst("div.anime-detay div.score-badge, div.score-badge")?.text()?.trim()

        val episodes = mutableListOf<Episode>()

        // turkanime.to bölüm listesi doğrudan sayfa içinde yer alır
        document.select("ul.bolum-listesi a.menum-satir[href*='/video/']").forEach { el ->
            val epHref = fixUrlNull(el.attr("href")) ?: return@forEach
            val epName = el.selectFirst("span.menum-ad")?.text()?.trim()
                ?: el.attr("title").trim().ifEmpty { "Bölüm" }
            val epEpisode = Regex("""(\d+)\.\s*Bölüm""").find(epName)?.groupValues?.get(1)?.toIntOrNull()
                ?: Regex("""-(\d+)-bolum""").find(epHref)?.groupValues?.get(1)?.toIntOrNull()
                ?: 1

            episodes.add(
                newEpisode(epHref) {
                    this.name    = epName
                    this.season  = 1
                    this.episode = epEpisode
                }
            )
        }

        // Eski AJAX bölüm listesi fallback
        if (episodes.isEmpty()) {
            val bolumlerUrl = fixUrlNull(document.selectFirst("a[data-url*='ajax/bolumler&animeId=']")?.attr("data-url"))
            val tokenMeta   = document.selectFirst("meta[name='_token']")?.attr("content")
            if (bolumlerUrl != null && !tokenMeta.isNullOrEmpty()) {
                val bolumlerDoc = app.get(
                    bolumlerUrl,
                    headers = mapOf(
                        "X-Requested-With" to "XMLHttpRequest",
                        "token"            to tokenMeta
                    ),
                    cookies = mapOf("yasOnay" to "1")
                ).document

                bolumlerDoc.select("div#bolum-list li").forEach {
                    val epHref    = fixUrlNull(it.selectFirst("a[href*='/video/']")?.attr("href")) ?: return@forEach
                    val epName    = it.selectFirst("span.bolumAdi")?.text()?.trim() ?: return@forEach
                    val epTitle   = it.selectFirst("a[href*='/video/']")?.attr("title")?.trim() ?: epName
                    val epEpisode = Regex("""(\d+)\.\s*Bölüm""").find(epTitle)?.groupValues?.get(1)?.toIntOrNull() ?: 1

                    episodes.add(
                        newEpisode(epHref) {
                            this.name    = epName
                            this.season  = 1
                            this.episode = epEpisode
                        }
                    )
                }
            }
        }

        return newTvSeriesLoadResponse(title, url, TvType.Anime, episodes) {
            this.posterUrl = poster
            this.plot      = description
            this.year      = year
            this.tags      = tags
            this.score     = Score.from10(score)
        }
    }

    private suspend fun iframe2AesLink(iframe: String): String? {
        var aesData = iframe.substringAfter("embed/#/url/").substringBefore("?status")
        aesData     = String(Base64.decode(aesData, Base64.DEFAULT))

        val aesKey  = "710^8A@3@>T2}#zN5xK?kR7KNKb@-A!LzYL5~M1qU0UfdWsZoBm4UUat%}ueUv6E--*hDPPbH7K2bp9^3o41hw,khL:}Kx8080@M"
        val aesLink = AesHelper.cryptoAESHandler(aesData, aesKey.toByteArray(), false)?.replace("\\", "")
            ?: return null

        return fixUrlNull(aesLink.replace("\"", ""))
    }

    private suspend fun iframe2Load(
        document: Document,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ) {
        for (button in document.select("button[onclick*='ajax/videosec']")) {
            val butonLink = fixUrlNull(button.attr("onclick").substringAfter("IndexIcerik('").substringBefore("'")) ?: continue
            val butonName = button.ownText().trim()
            val subDoc    = app.get(butonLink, headers = mapOf("X-Requested-With" to "XMLHttpRequest")).document

            val subFrame  = fixUrlNull(subDoc.selectFirst("iframe")?.attr("src")) ?: continue
            val subLink   = iframe2AesLink(subFrame) ?: continue
            Log.d("TRANM", "$butonName » $subLink")

            loadExtractor(subLink, "${mainUrl}/", subtitleCallback, callback)
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean {
        Log.d("TRANM", "data » $data")
        val document = app.get(data).document
        val found = AtomicBoolean(false)

        // 1. Yeni turkanime.to oynatıcı butonları (data-source="https://turkanime.to/embed/...")
        val embedUrls = document.select("button.izle-kaynak-btn[data-source]")
            .mapNotNull { fixUrlNull(it.attr("data-source")) }
            .distinct()
        val seenSources = embedUrls.toMutableSet()

        coroutineScope {
            embedUrls.map { embedUrl ->
                async {
                    try {
                        val embedDoc = app.get(embedUrl, referer = data).document
                        val innerSrc = fixUrlNull(embedDoc.selectFirst("iframe")?.attr("src"))
                        if (innerSrc != null) {
                            Log.d("TRANM", "embed inner iframe » $innerSrc")
                            if (loadExtractor(innerSrc, embedUrl, subtitleCallback, callback)) {
                                found.set(true)
                            }
                        }
                    } catch (e: Exception) {
                        Log.e("TRANM", "embed hatası [$embedUrl]: ${e.message}")
                    }
                }
            }.awaitAll()
        }

        if (found.get()) return true

        // 2. Sayfadaki ana iframe fallback
        val directIframe = fixUrlNull(document.selectFirst("iframe[src*='/embed/']")?.attr("src"))
        if (directIframe != null && seenSources.add(directIframe)) {
            runCatching {
                val embedDoc = app.get(directIframe, referer = data).document
                val innerSrc = fixUrlNull(embedDoc.selectFirst("iframe")?.attr("src"))
                if (innerSrc != null && loadExtractor(innerSrc, directIframe, subtitleCallback, callback)) {
                    found.set(true)
                }
            }
        }
        if (found.get()) return true

        // 3. Eski turkanime.tv IndexIcerik fallback
        val iframe = fixUrlNull(document.selectFirst("iframe")?.attr("src"))
        if (iframe == null || iframe.contains("a-ads.com")) {
            val buttons = document.select("button[onclick*='IndexIcerik']")
            for (button in buttons) {
                val onclickAttr = button.attr("onclick")
                val subLink = onclickAttr.substringAfter("IndexIcerik('").substringBefore("'")
                    .takeIf { it.isNotBlank() }
                    ?.let { fixUrlNull(it) } ?: continue

                val subResponse = app.get(subLink, headers = mapOf("X-Requested-With" to "XMLHttpRequest"))
                val subHtml = subResponse.body?.string().orEmpty()
                val subDoc = Jsoup.parse(subHtml, subLink)

                val dataUrl = subDoc.selectFirst("div.artplayer-app")?.attr("data-url")
                if (dataUrl != null && dataUrl.endsWith(".m3u8")) {
                    callback(
                        newExtractorLink(
                            name = "TurkAnime",
                            source = "TurkAnime",
                            url = dataUrl,
                            type = ExtractorLinkType.M3U8
                        ) {
                            quality = Qualities.Unknown.value
                            headers = mapOf("Referer" to subLink)
                        }
                    )
                    found.set(true)
                    continue
                }

                iframe2Load(subDoc, subtitleCallback, callback)
                found.set(true)
            }
        } else {
            iframe2Load(document, subtitleCallback, callback)
            found.set(true)
        }

        return found.get()
    }
}
