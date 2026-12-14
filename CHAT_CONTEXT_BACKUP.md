# Sohbet / Proje Devam Yedeği

Son güncelleme: 2026-12-14 (Türkiye saati)
Depo: matufekci/recep-ayi-zikirleri
Çalışma dalı: feature/recep-ayi-zikirleri
Kural: main dalına dokunma.

## Kullanıcının devam talimatı
Kullanıcı, proje çalışmalarının sohbet bağlamı değişse veya yeni sohbete geçilse bile son yedekten sürdürülmesini istiyor. Yeni sohbette bu dosya okunarak mevcut durum, kararlar ve sıradaki adımlar geri yüklenmelidir. Kullanıcı gereksiz soru sorulmadan APK çıktısına kadar devam edilmesini istiyor.

## Projenin amacı ve teslim
Recep Ayı Zikirleri Android uygulamasını geliştir, test et, debug APK üret ve indirilebilir çıktıyı kullanıcıya sun. Kullanıcı teknik başlangıç seviyesinde; sonuç odaklı, Türkçe ve adım adım değil doğrudan uygulanmış çıktı bekliyor.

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

## Son bilinen yapılandırma
- Root Gradle: Kotlin KAPT plugin 2.0.21.
- App Gradle: KAPT ve Room 2.7.2 (runtime, ktx, compiler).
- Workflow: .github/workflows/android.yml
- CI görevleri: unit tests, debug APK build, artifact upload.
- Artifact adı: recep-ayi-zikirleri-debug-apk

## Son CI durumu
- Workflow run: 49184380374 (Run #33)
- URL: https://github.com/matufekci/recep-ayi-zikirleri/actions/runs/49184380374
- Commit: 64867212c61eedacc6f14673a72f609179e5e513
- Commit mesajı: build: upgrade Room for Kotlin metadata 2.1 support
- Job ID: 151304470227
- Son kontrol: run in_progress; setup job, checkout, Java, Android SDK, Gradle setup ve SDK paket kurulumu başarılı; Run unit tests aşaması çalışıyordu; Build debug APK ve artifact upload henüz başlamamıştı.
- Job log indirme denemesi 404 BlobNotFound verdi; run/job status API ile tekrar kontrol et.
- Henüz APK üretildiği doğrulanmadı.

## Sıradaki işlemler
1. Run #33 durumunu kontrol et:
   mcp__GitHub__fetch_workflow_run_jobs({repo_full_name:"matufekci/recep-ayi-zikirleri",run_id:49184380374})
2. Gerekirse run durumunu API'den kontrol et:
   https://api.github.com/repos/matufekci/recep-ayi-zikirleri/actions/runs/49184380374
3. Başarısızsa job loglarını al; gerçek hata satırlarına göre düzelt. Dosya güncellemeden önce mcp__GitHub__fetch_file ile güncel içeriği ve SHA'yı al; mcp__GitHub__update_file ile yalnızca feature/recep-ayi-zikirleri dalını güncelle.
4. Başarılıysa mcp__GitHub__fetch_workflow_run_artifacts ile recep-ayi-zikirleri-debug-apk artifact'ını bul.
5. mcp__GitHub__download_workflow_artifact ile ZIP'i indir; dönen file_uri referansını kullan. Gerçek APK dosyası doğrulanmadan başarı iddiasında bulunma.
6. APK teslim edilene kadar işi sürdür; main dalına dokunma.

## Sohbet yedeği çalışma protokolü
Bu dosya mevcut oturumun devam notudur; sohbetin birebir tam dökümü değildir. Yeni oturumda önce bu dosyayı oku ve işleme buradaki son durumdan devam et. Her anlamlı proje ilerlemesinden sonra bu dosyayı güncelle. Bu asistan, gelecekteki mesajları arka planda veya otomatik olarak her seferinde kaydetmeyi garanti edemez; güncelleme yalnızca ilgili araç çağrısı gerçekleştirildiğinde yapılmış olur. Kullanıcı yeni bir sohbete geçerse bu dosyanın okunmasını iste veya erişim varsa kendin oku.
