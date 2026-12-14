# Sohbet / Proje Devam Yedeği

Son güncelleme: 2026-12-14 (Türkiye saati)
Depo: matufekci/recep-ayi-zikirleri
Çalışma dalı: feature/recep-ayi-zikirleri
Kural: main dalına dokunma.

## Kullanıcının devam talimatı
Kullanıcı, proje çalışmalarının sohbet bağlamı değişse veya yeni sohbete geçilse bile son yedekten sürdürülmesini istiyor. Yeni sohbette bu dosya okunarak mevcut durum, kararlar ve sıradaki adımlar geri yüklenmelidir. Kullanıcı gereksiz soru sorulmadan APK çıktısına kadar devam edilmesini istiyor.

## Projenin amacı ve teslim
Recep Ayı Zikirleri Android uygulamasını geliştir, test et, debug APK üret ve indirilebilir çıktıyı kullanıcıya sun. Kullanıcı teknik başlangıç seviyesinde; sonuç odaklı, Türkçe ve doğrudan uygulanmış çıktı bekliyor.

## Önceden yapılan geliştirmeler
- Günlük zikir hatırlatması 12:00, tamamlanmayan zikir hatırlatması 16:00, önceki gün eksik zikirler hatırlatması 09:00 için bağımsız bildirim anahtarları.
- 29/30 günlük Recep ayı desteği; 29 gün seçilince 30. gün akışının kurala uygun ele alınması.
- JSON yedekleme/geri yükleme.
- Room DAO snapshot/transaction tanımları düzeltmeleri.
- Android 13+ bildirim izni isteme.
- Recep ayı dışında hatırlatmaları bastırma ve kapalı bildirim kanallarına uyma.
- Yedek içinde ay uzunluğu ve bildirim ayarlarını saklama.
- Geri yükleme sonrası ayarlar ve tamamlanma durumunu yenileme.
- Veritabanı geri yüklemesinden önce yedek ayarlarını doğrulama.
- Ay uzunluğu değişince seçili günü sınırlandırma.
- CI eşzamanlılıkta eski derlemeleri iptal etme.
- KSP yerine Kotlin KAPT kullanımı.
- Room bağımlılıkları Kotlin 2.1 metadata uyumluluğu için 2.7.2'ye yükseltildi.
- Maven Central 429 hatalarını azaltmak için Google-hosted Maven Central mirror eklendi.

## Son yapılandırma
- Root Gradle: Kotlin KAPT plugin 2.0.21.
- App Gradle: KAPT ve Room 2.7.2 (runtime, ktx, compiler).
- Workflow: .github/workflows/android.yml
- CI görevleri: unit tests, debug APK build, artifact upload.
- Artifact adı: recep-ayi-zikirleri-debug-apk

## APK derleme sonucu — BAŞARILI
- Workflow run: 49184718300 (Run #34)
- URL: https://github.com/matufekci/recep-ayi-zikirleri/actions/runs/49184718300
- Kaynak dal: feature/recep-ayi-zikirleri
- Commit: 1d4b64a9ee416107319c398a9c2e30886d3e198c
- Job ID: 151305657845
- Tüm adımlar başarılı: Java, Android SDK, Gradle setup, SDK paket kurulumu, unit tests, Build debug APK ve artifact upload.
- Artifact ID: 16705497081
- Artifact adı: recep-ayi-zikirleri-debug-apk
- Artifact ZIP: recep-ayi-zikirleri-debug-apk.zip
- Artifact boyutu: 16,865,581 byte
- APK ZIP'ten çıkarıldı ve doğrulandı: app-debug.apk
- APK boyutu: 17,403,792 byte
- APK dosya yolu (bu oturumun çalışma alanı): /mnt/data/recep-apk-extract/app-debug.apk
- APK dosya SHA-256: 49d9f15c49ed1aa77d8d79c849dfc17bcc701bd6d14b47b8619c3aa3720f471f
- APK dosyası Android package olarak tanındı; iç ZIP bütünlük testi hatasız tamamlandı.
- Kullanıcıya doğrudan APK dosyası sunulduğunda bu oturumda doğrulanmış dosya yolunu kullan: sandbox:/mnt/data/recep-apk-extract/app-debug.apk
- Önceki Run #33 (49184380374) iptal edildi; #34 başarılı derlemedir.

## Sıradaki işlemler
1. Kullanıcıya doğrulanmış APK dosyasını indirilebilir bağlantıyla teslim et.
2. İstenirse sonraki aşamada fiziksel cihaz kurulumu/işlev testi için yönlendir; ancak APK teslimini geciktirme.
3. Yeni geliştirme yapılırsa yalnızca feature/recep-ayi-zikirleri dalında çalış.
4. Her anlamlı proje ilerlemesinden sonra bu dosyayı güncelle; güncellemeden önce fetch_file ile güncel SHA'yı al.
5. main dalına dokunma.

## Sohbet yedeği çalışma protokolü
Bu dosya mevcut oturumun devam notudur; sohbetin birebir tam dökümü değildir. Yeni oturumda önce bu dosyayı oku ve işleme buradaki son durumdan devam et. Her anlamlı proje ilerlemesinden sonra bu dosyayı güncelle. Gelecekteki mesajları arka planda veya otomatik olarak her seferinde kaydetmek garanti edilemez; güncelleme yalnızca ilgili araç çağrısı gerçekleştirildiğinde yapılmış olur. Kullanıcı yeni sohbete geçerse bu dosyayı okuyarak son durumdan devam et.
