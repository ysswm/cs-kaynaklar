# Türkçe CloudStream Kaynakları

[![CloudStream Derleyici](https://github.com/ysswm/cs-kaynaklar/actions/workflows/Derleyici.yml/badge.svg)](https://github.com/ysswm/cs-kaynaklar/actions/workflows/Derleyici.yml)

**CloudStream** Android uygulaması için hızlandırılmış ve onarılmış Türkçe eklentiler (**33 aktif yerel derleme**) ile **Kraptor** arşivindeki çalışan benzersiz kaynakları (**30 ek kaynak**) tek çatı altında toplayan **63 aktif kaynaklı** eklenti deposudur. Kapalı/bozuk kaynaklar (`Sinewix`, `TRasyalog`, `HDFilmDelisi`, `InatBox`, `Animely` ve kapanmış Kraptor kaynakları) depodan temizlenmiştir.

---

## 📱 Telefona (CloudStream) Kurulum

1. Telefonda **CloudStream** uygulamasını açın *(güncel Beta / Pre-release sürümü önerilir)*.
2. **Ayarlar (Settings)** → **Eklentiler (Extensions)** → **Depo Ekle (Add Repository)** bölümüne girin.
3. **URL** alanına aşağıdaki bağlantıyı yapıştırın:
   ```text
   https://raw.githubusercontent.com/ysswm/cs-kaynaklar/builds/repo.json
   ```
4. **Ekle / İndir** butonuna dokunun ve istediğiniz kaynakları yükleyin.

---

## 📦 Öne Çıkan ve Onarılan Kaynaklar

| Kategori | Kaynaklar |
| :--- | :--- |
| **Asya Dizileri & Dramalar** | `WebdramaTurkey2` *(dtpasn oynatıcı, bölüm kapakları ve paralel link yükleme)*, `AsyaAnimeleri`, `DiziKorea`, `AsyaWatch`, `AsyaFanatiklerim`, `AsyaMinik` |
| **Yabancı / Yerli Dizi & Film** | `HDFilmCehennemi` *(canlı hdfilmcehennemi2.biz altyapısı)*, `DiziBox` *(hızlandırıldı ve bölüm afişleri düzeltildi)*, `Dizilla` *(GET arama + paralel kaynak yükleme)*, `DiziPal` *(güncel domain)*, `DiziPalOriginal`, `DiziYou` *(diziyou.love)*, `FilmMakinesi` *(Cloudflare desteği)*, `FilmModu`, `FullHDFilmizlesene`, `SezonlukDizi`, `JetFilmizle`, `DiziMom`, `Ddizi`, `SetFilmIzle`, `SelcukFlix`, `SinemaCX` |
| **Anime** | `TurkAnime` *(turkanime.to + paralel oynatıcı yükleme)*, `TRanimaci` *(Cloudflare desteği)*, `AnimeciX`, `Animeler`, `OpenAnime`, `Anizium`, `TrAnimeIzle` |
| **Canlı TV, Spor & Belgesel** | `BelgeselX`, `CanliTV`, `RecTV`, `TLCtr`, `GinikoCanli` |

---

## 🔧 Hız, DNS / BTK Engeli ve Sorun Giderme

- **BTK / Erişim Engelli Siteler (VPN'siz çözüm):** Eklentiler ISS (internet sağlayıcı) seviyesindeki DNS/SNI engellerini tek başına aşamaz; ancak ayrı bir VPN uygulaması açmadan doğrudan CloudStream içinden **Ayarlar → Genel → DNS over HTTPS** seçeneğini **Cloudflare (1.1.1.1)** veya **AdGuard** yapmanız çoğu erişim engelini aşar *(ek olarak mobil operatör engelleri için gerekirse 1.1.1.1 / WARP veya VPN kullanabilirsiniz)*.
- **Otomatik Derleme:** `main` dalına yapılan her kod güncellemesinde [Derleyici.yml](.github/workflows/Derleyici.yml) iş akışı tüm `.cs3` eklentilerini yeniden derleyip `builds` dalını otomatik günceller.

---

## ⚖️ Yasal Uyarı (DMCA)

Bu depo ve içindeki eklentiler herhangi bir video, ses veya telif hakkıyla korunan medya dosyası **barındırmaz**. Eklentiler yalnızca standart bir web tarayıcısı gibi üçüncü taraf web sitelerindeki herkese açık sayfaları ve oynatıcı bağlantılarını ayrıştırır. Kullanımdan doğan tüm sorumluluk kullanıcıya aittir.
