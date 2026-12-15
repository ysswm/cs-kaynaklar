# Türkçe CloudStream Kaynakları (Güncel + Kraptor Arşivi)

Bu depo, CloudStream Android uygulaması için güncellenmiş Türkçe eklentileri (`WebdramaTurkey2`, `Dizilla`, `DiziBox`, `DiziPal`, `DiziPalOriginal`, `TurkAnime` ve diğerleri) ile birlikte eski Kraptor arşivindeki çalışan kaynakları bir araya getirir.

## GitHub'a Yükleme ve Telefonda Kullanma

1. GitHub'da **Public (Herkese Açık)** yeni bir boş depo (repository) oluşturun (ör. `cs-kaynaklar`).
   - *Not: CloudStream uygulaması şifresiz ham link kullandığı için depo **Public** olmalıdır.*
2. Bu klasörün (`c:\Gemini\cs-turkce`) içindeki tüm dosyaları (`.github` klasörü dahil) deponuza yükleyin (`main` veya `master` dalına).
   - Git kuruluysa PowerShell ile `.\github-yukle.ps1 -RepoUrl "https://github.com/KULLANICI_ADINIZ/cs-kaynaklar.git"` komutunu çalıştırabilirsiniz.
   - Ya da **GitHub Desktop** üzerinden klasörü ekleyip **Publish repository** diyebilirsiniz.
3. GitHub deponuzda **Actions** sekmesine girin. **CloudStream Derleyici** iş akışı otomatik çalışacaktır (yaklaşık 2-3 dakika sürer, yeşil tik olunca biter).
   - Eğer ilk seferde başlamazsa Actions sekmesinden **CloudStream Derleyici -> Run workflow** butonuna basın.
4. Telefonda **CloudStream** uygulamasını açın:
   - **Ayarlar (Settings) -> Eklentiler (Extensions) -> Depo Ekle (Add Repository)**
   - **URL** kısmına şunu yapıştırın (kullanıcı adı ve depo adını kendi bilgilerinizle değiştirin):
     ```text
     https://raw.githubusercontent.com/KULLANICI_ADINIZ/REPO_ADINIZ/builds/repo.json
     ```
   - Ekle deyip kaynakları yükleyin!
