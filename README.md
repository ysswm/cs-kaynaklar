# Türkçe CloudStream Kaynakları

[![CloudStream Derleyici](https://github.com/ysswm/cs-kaynaklar/actions/workflows/Derleyici.yml/badge.svg)](https://github.com/ysswm/cs-kaynaklar/actions/workflows/Derleyici.yml)

**CloudStream** Android uygulaması için güncel ve onarılmış Türkçe eklentiler (**37 aktif derleme**) ile kurtarılmış **Kraptor** arşivindeki benzersiz kaynakları (**36 ek kaynak**) tek çatı altında toplayan **73 kaynaklı** eklenti deposudur.

---

## 📱 Telefona (CloudStream) Kurulum

1. Telefonda **CloudStream** uygulamasını açın *(güncel Beta / Pre-release sürümü önerilir)*.
2. **Ayarlar (Settings)** → **Eklentiler (Extensions)** → **Depo Ekle (Add Repository)** bölümüne girin.
3. **URL** alanına aşağıdaki bağlantıyı yapıştırın:
   ```text
   https://raw.githubusercontent.com/ysswm/cs-kaynaklar/builds/repo.json
   ```
4. **Ekle / İndir** butonuna dokunun ve kullanmak istediğiniz kaynakları yükleyin.

---

## 📦 Öne Çıkan ve Güncellenen Kaynaklar

| Kategori | Kaynaklar |
| :--- | :--- |
| **Asya Dizileri & Dramalar** | `WebdramaTurkey2` *(dtpasn oynatıcı ve detay seçicileri onarıldı)*, `AsyaAnimeleri`, `DiziKorea`, `AsyaWatch`, `AsyaFanatiklerim`, `AsyaMinik` |
| **Yabancı / Yerli Dizi & Film** | `Dizilla` *(arama ucu onarıldı)*, `DiziBox`, `DiziPal` *(güncel domain)*, `DiziPalOriginal`, `HDFilmCehennemi`, `FilmModu`, `FullHDFilmizlesene`, `SezonlukDizi`, `FilmMakinesi`, `JetFilmizle`, `DiziMom`, `Ddizi`, `SetFilmIzle`, `SelcukFlix`, `SinemaCX` |
| **Anime** | `TurkAnime` *(turkanime.to yapısına geçirildi)*, `AnimeciX`, `TRanimaci`, `Animeler`, `OpenAnime`, `Anizium`, `TrAnimeIzle` |
| **Canlı TV, Spor & Belgesel** | `BelgeselX`, `CanliTV`, `RecTV`, `InatBox`, `TLCtr`, `GinikoCanli` |

---

## 🔧 Notlar ve Sorun Giderme

- **BTK / Erişim Engeli:** `DiziBox`, `DiziPal` gibi Türkiye'den erişime engelli siteler için telefonda DNS (örn. NextDNS / AdGuard DNS / 1.1.1.1) veya VPN kullanmanız gerekebilir.
- **Sinewix Durumu:** `Sinewix` arka plan panel API'si sunucu tarafında kapalı (`404`) olduğu için şu an devre dışı (`status = 0`) işaretlidir. Film ve dizi için `HDFilmCehennemi`, `FilmModu`, `FullHDFilmizlesene`, `DiziPalOriginal` ve `Dizilla` kaynaklarını kullanabilirsiniz.
- **Otomatik Derleme:** `main` dalına yapılan her kod güncellemesinde [Derleyici.yml](.github/workflows/Derleyici.yml) iş akışı tüm `.cs3` eklentilerini yeniden derleyip `builds` dalını otomatik günceller.

---

## ⚖️ Yasal Uyarı (DMCA)

Bu depo ve içindeki eklentiler herhangi bir video, ses veya telif hakkıyla korunan medya dosyası **barındırmaz**. Eklentiler yalnızca standart bir web tarayıcısı gibi üçüncü taraf web sitelerindeki herkese açık sayfaları ve oynatıcı bağlantılarını ayrıştırır. Kullanımdan doğan tüm sorumluluk kullanıcıya aittir.
