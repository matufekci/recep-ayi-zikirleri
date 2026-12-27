# Sohbet / Proje Devam Yedeği

Son güncelleme: 2026-12-14
Depo: matufekci/recep-ayi-zikirleri
Çalışma dalı: feature/recep-ayi-zikirleri
Kesin kural: main dalına dokunma.

## Kullanıcının kalıcı talimatı
İlk paylaşılan PROFESYONELANDR.docx dosyasındaki 13 sayfalık şartname ve ilk tasarım görseli geliştirme boyunca ana kabul kriteridir. Her yeni değişiklikten önce şartnameyle karşılaştır. Kullanıcı açıkça istemedikçe tasarım konseptini değiştirme. Kullanıcı arka planda devam edilmesini, gereksiz mesaj gönderilmemesini ve derleme/test turlarının bitirilmemesini istedi. APK yalnızca son değişikliklerin derlemesi başarıyla tamamlanıp artefakt doğrulandığında teslim edilir.

## İlk şartnamenin ana kontrol listesi
- Kotlin, Jetpack Compose + Material 3, MVVM/Clean Architecture, Room, DataStore/Coroutines/StateFlow, offline-first; min API 24.
- İlk açılış/karşılama: logo, açıklama, bildirim izni açıklaması ve talebi, takvim doğrulama bilgisi; izin reddedilse de uygulama çalışır.
- Tasarım referansına sadakat: koyu zümrüt/lacivert, altın işlemeler, krem/bej kartlar, gerçekçi cami/İslami mimari görselleri, hilal/geometrik motifler, büyük dairesel sayaç, koyu yeşil butonlar, premium alt navigasyon, gölge/derinlik.
- Yerel Hicrî takvim; çevrimdışı; ±2 gün düzeltme; Recep başlangıç tarihini elle seçme; 29/30 gün seçimi; otomatiğe dönüş; belirsizliği gösterme.
- Programdaki 30 zikir adı ve sırası değiştirilmeyecek; her biri 1000.
- 29 günlük senaryoda 29. gün YA BEDİ ve YA VARİS iki ayrı sayaç/kayıt; ikisi de bitmeden program bitmez; ardından 2 rekât şükür namazı ve dua ayrı işaretlenir.
- 30 günlük senaryoda 29. gün YA BEDİ, 30. gün YA VARİS; her ikisi tamamlanmadan bitiş ekranı gösterilmez.
- Ana ekran: tarih, gün, zikir, hedef, çekilen sayı, dairesel ilerleme, başla, toplam ilerleme, önceki eksikler, son işlem; dört sekmeli alt navigasyon.
- Sayaç: +1/+10/+100, geri al, sıfırla onayı, titreşim/ses ayarı, tamamla onayı, kalıcı kayıt, hedef 1000'i aşmaz.
- 3 bağımsız bildirim: varsayılan 12:00 / 16:00 / 09:00; ayrı aç/kapat ve değiştirilebilir saatler; reboot/timezone/update sonrası yeniden kurulum.
- Eksik zikirler ayrı tutulur; yeni gün sayacına eklenmez; geçmişten tamamlanabilir.
- Tarihçe: gün, zikir, hedef, sayı, kalan, durum, tamamlanma tarihi; tüm/ay/yıl filtreleri.
- Tamamlanma ekranı; iki görev bağımsız saklanır.
- Ayarlar: bildirimler, Hicrî düzeltme, başlangıç tarihi, ay uzunluğu, sayaç, görünüm, yedekleme.
- Room modelleri/migrasyon; JSON SAF export/import; veri doğrulama; istatistik grafikleri.
- Testler: sayaç işlemleri, 29/30 ay, takvim, bildirimler, reboot/timezone, yedekleme.
- Hiçbir Diyanet/namaz vakti servisi, GPS, konum veya çevrimiçi takvim kullanılmayacak.

## Daha önce tamamlanan altyapı
- Bağımsız günlük / yarım kalan / önceki eksik bildirimleri.
- 29/30 günlük program ve özel 29. gün iki zikir eşlemesi.
- JSON yedekleme/geri yükleme; Room DAO snapshot/transaction.
- Android 13+ bildirim izni.
- Recep dışı bildirimleri engelleme.
- Ay uzunluğu ve bildirim ayarlarının yedeğe alınması.
- Geri yükleme sonrası ayar/ilerleme yenileme ve yedek doğrulama.
- Kotlin KAPT ve Room 2.7.2; Maven Central mirror.
- CI workflow: .github/workflows/android.yml; test, debug APK, artifact upload.
- Branch: feature/recep-ayi-zikirleri. main'e dokunulmayacak.

## Son tasarım/işlev geliştirmeleri
- Commit ebb691656b9bb4a753ffb7070580d095b3b2f2c2: premium zümrüt-altın ana ekran tasarımı; gün seçimi ve progress ring.
- Commit 4ef1a8c1b457dbb5ec3b5a5431fe4c0627159f74: bildirim saatlerini bağımsız tercihlerden okuma ve zamanlama.
- Commit b927be8f99adff84c26b7b2422a0f1bb4293c918: ilk açılış karşılama ve izin açıklaması; bildirim izni karşılama sonrası.
- Commit 279ffd7eed773ad212ff3c4146a7aae16a67912a: tam ekran zikir sayacı; +1/+10/+100; geri al; sıfırlama onayı; tamamla onayı; haptik geribildirim.
- Commit 26a184f8b7198a001b612445c44f8165522043cc: yerel Hicrî tarih ±2 gün düzeltme altyapısı.
- Commit f1e06264effceea6e25c0c0e633ba6ad83de6e98: ayarlarda Hicrî düzeltme ve bildirim saatleri düzenleme.
- Commit 2fdde3491c2c031b3c02e0231b91803ff0a903f2: 29 ve 30 günlük senaryolarda YA BEDİ ve YA VARİS ikisi de tamamlanmadan bitiş yok.
- Commit 76377e727fb906e826308ad2ff67b90a7dcb831a: bitiş ekranını yalnızca iki son zikir tamamlanınca göster.
- Commit 495c8bff9fb8b5955288de0a8744b7178fd62628: 29/30 tamamlanma testleri.
- Commit 3fb16a7d826f2a2e00b4da0a082735426bee5085: Hicrî düzeltme ve bildirim saatleri yedek kapsamına alındı.
- Commit f738167d4a34663792c5e65be42011d8c09d4dba: yedek geri yüklemede Hicrî offset yenilenir.
- Commit 906854b3beed8a5745c318b419560e4143c00248: tarihçe ekranı günlük ilerleme ve istatistik kartlarıyla yeniden tasarlandı.

## Son bilinen derleme
- Önceki başarılı APK: workflow #34, run ID 49184718300.
- Eski APK SHA-256: 49d9f15c49ed1aa77d8d79c849dfc17bcc701bd6d14b47b8619c3aa3720f471f.
- Bu APK yeni tasarım değişikliklerini içermez; kullanıcıya yeni teslim olarak sunulmayacak.
- Yeni tasarım build run #49: 49188080274; commit 906854b3beed8a5745c318b419560e4143c00248; son gözlemde birim testleri sürüyordu. Yeni artifact henüz doğrulanmadı.
- Sonraki işlem: run #49 sonucunu al; hata varsa log incele/düzelt; başarılıysa artefaktı indir ve doğrula. Sonraki commitler için yeni CI run takip et.

## Açık işler — şartnameye göre
1. İlk tasarım görseliyle gerçek ekranların görsel karşılaştırması; cami mimarisi/arka plan görsel varlıkları ve ikon seti hâlâ eksik.
2. Hicrî Recep başlangıç tarihini elle seçme ve bu tarihten gün numarasını gerçek hesaplama; otomatiğe dönüş.
3. Sayaç titreşim/ses ayarlarını kullanıcı tercihiyle aç/kapat; animasyon/tema/yazı boyutu.
4. Tarihçe tüm/ay/yıl filtreleri; geçmiş zikirleri ayrı sayaçtan tamamlama.
5. Bildirimlerde eksik özet ayrıntısı, bildirime basınca ilgili zikir ekranına yönlendirme ve kesin alarm izinleri/uygun fallback kontrolü.
6. Room model kapsamı ve migration denetimi; DataStore kullanımı şartnameyle karşılaştırılmalı.
7. Android ikon/adaptive icon/themed icon, gerçek ekran görselleri, README, test raporu.
8. Şartname kapsamlı test matrisi; gerçek cihaz/emülatör test edilmeden cihaz uyumluluğu iddiası yapılmamalı.

## Sürekli çalışma protokolü
Her anlamlı değişiklikte şartnameyi kontrol et, yalnızca feature/recep-ayi-zikirleri üzerinde çalış, kod değişikliğini küçük commitlere ayır, CI test/build/artifact sonucunu doğrula. APK'yı yalnızca son kaynak commit için başarılı build ve indirilebilir artefakt doğrulamasından sonra teslim et. Yeni sohbette bu dosyayı okuyarak devam et. Bu dosya birebir sohbet dökümü değil, proje handoff notudur; her mesajı arka planda otomatik kaydetme garantisi yoktur.

## 2026-12-14 — Hicrî tarih bir gün geride görünme düzeltmesi
- Kullanıcı, cihazda 5 Recep olmasına rağmen uygulamanın 4 Recep gösterdiğini bildirdi.
- Kök neden adayı: Android ICU IslamicCalendar yerel hesaplaması ile Türkiye'de takip edilen Hicrî takvim arasında bir günlük fark; uygulamada varsayılan düzeltme 0 gündü.
- `MainActivity.kt` içinde ilk kurulum varsayılan Hicrî düzeltme +1 güne alındı. Kullanıcının daha önce `hijri_offset` kaydettiği değer korunuyor. Ana ekrandaki seçili gün başlangıcı da düzeltilmiş tarihten hesaplanıyor.
- Commit: ead054a8134535bc659dca165bd498952fb97b26. CI sonucu henüz doğrulanmadı; cihaz üzerinde 5 Recep kontrolü de gerekli.


## 2026-12-15 — Tasarım referansı, tarihçe filtreleri ve doğrulanmış build
- Kullanıcı yeni 8 ekranlı referans görselini bu projenin güncel görsel kabul kriteri olarak paylaştı. Görselde koyu zümrüt/lacivert, altın işlemeler, krem kartlar, cami mimarisi, büyük dairesel sayaç ve dört sekmeli alt navigasyon bulunuyor.
- Kullanıcı onayıyla Kitaplıkta Recep Ayı Zikirleri projesi dışındaki dosyalar temizlendi; proje için PROFESYONELANDR.docx, recep-ayi-zikirleri-project.zip ve iki görsel dosyası korundu.
- PROFESYONELANDR.docx 13 sayfa olarak yeniden okundu. Tasarım referansına ek olarak 29/30 günlük algoritma, bildirim, eksik zikir, tarihçe, yedekleme ve test gereksinimleri teyit edildi.
- Commit ead054a8134535bc659dca165bd498952fb97b26 için Android CI ilk denemesi cancelled oldu; sonraki run #61 (49256924062) başarılı. Unit test, assembleDebug ve artifact upload adımlarının tamamı success.
- Run #61 artifact: recep-ayi-zikirleri-debug-apk, artifact ID 16736526731, SHA-256 9cdb00f01bd079245bd9a177c3b69b029f0d6903ab79038edcbb8ff755877007. Bu build +1 Hicrî düzeltmesini içeriyor.
- Commit 3306cdaadc7aa5434be3d012f47525110597cfaa: tarihçe ekranına Tüm Geçmiş / Bu Ay / Bu Yıl filtreleri, tamamlanma tarihi gösterimi eklendi; üst çubuk referansa yaklaştırıldı ve Zikre Başla butonu koyu yeşile alındı.
- Bu son commit için CI ve APK henüz doğrulanmadı. Tarihçe filtreleri yalnızca completedAt değeri bulunan kayıtları ay/yıl filtrelerine dahil eder; kısmi ilerleme kaydı olan fakat tamamlanma zamanı bulunmayan kayıtlar Tüm Geçmiş filtresinde görünür.
- Görsel varlık denetimi: Altın Detaylı Zikir Uygulaması İkonu.png, "NEFS ZİKİRLERİ" yazdığı için bu uygulamanın ikonu olarak kullanılmamalı. Altın Hatlı Zümrüt Medalyon ve Cami.png üzerinde belirli bir Esma yazısı bulunduğundan genel ekran görseli olarak dikkatle kullanılmalı; yeni özgün Recep Ayı Zikirleri ikonu ve genel cami görseli hâlâ gerekli.


## 2026-12-15 — Kullanıcının kesin görsel standardı ve ana ekran yeniden tasarımı
- Kullanıcı 8 ekranlı referans görselini yeniden yükledi ve uygulamanın bu görselliğe net biçimde uyarlanmasını istedi. Referans artık tasarım kabul kriteridir: tam ekran gerçekçi cami fotoğrafı, koyu zümrüt üst çubuk, ortalı iki satırlı başlık, altın çizgiler/çerçeveler, krem yüzeyler, koyu yeşil ana eylem, dairesel yeşil ilerleme halkası, dört sekmeli krem alt navigasyon.
- Commit bf5ac64e5952adc854f6685fb5523ad9653e9bc1: MainActivity üst çubuğu iki satırlı ortalı başlık + sol menü + sağ ayarlar olarak güncellendi; alt navigasyon koyu zeminden krem zemine, seçili yeşil vurguyla değiştirildi; ana ekran fotoğraf arka planlı, zümrüt-altın çerçeveli zikir paneli ve yeşil progress ring ile yeniden kuruldu.
- Bu commit için CI tetiklenmesi henüz gözlenmedi. Önceki commit 3306cdaadc7aa5434be3d012f47525110597cfaa için workflow #62 / run 49434879882: birim testleri success, debug APK adımı in_progress (son kontrol); artifact henüz yok.
- Şu anki görselde ana ekran düzeni iyileştirildi ancak tam görsel eşleşme henüz tamamlanmadı. Zikir listesi, tarihçe, ayarlar, karşılama/splash, sayaç ve tamamlanma ekranları ayrı ayrı referansla eşleştirilecek. Mevcut Pexels görseli uzaktan yükleniyor; çevrimdışı ilk açılış için yerel görsel varlığına geçiş gerekli.
- Kullanıcıya son commit için başarılı APK teslimi yapılmadı. CI, artifact ve gerçek cihaz görüntüleri doğrulanmadan tasarımın birebir tamamlandığı söylenmeyecek.


## 2026-12-15 — Referans görsele göre çoklu ekran tasarımı
- Kullanıcının tekrar yüklediği 8 ekranlı görsel, uygulama için kesin görsel kabul standardı olarak onaylandı.
- Commit bf5ac64e5952adc854f6685fb5523ad9653e9bc1: ana ekran fotoğraf zemini, kemerli zümrüt-altın panel, yeşil progress ring ve buton; üst bar iki satırlı ortalı başlık; alt menü krem/yeşil.
- Commit fbc76a4590c8dcab8e66e55ecb63071c67d46936: karşılama ekranı tam ekran fotoğraf kompozisyonuna, tamamlanma ekranı tam ekran başarı kartına çevrildi; zikir başlatma öncesi dua/onay penceresi eklendi.
- Commit 2ce4b691c97a0223f140c3e0d14b48b9e7b3e7c3: zikir listesi numaralı krem satırlara ve tamamlandı/bugün/bekliyor durumlarına dönüştürüldü.
- Commit 0fd533a409c51770682f0bf5883cd83123bce133: ayarlar ekranı krem-altın kartlara, bağımsız bildirim anahtarlarına, saat alanlarına, takvim ve yedekleme bölümlerine ayrıldı.
- Commit 4e55a106330961923b3f19dcde3c457af952b6e4: sayfaya göre üst bar başlığı/geri/paylaş eylemi; zikir listesinde alt navigasyonu gizleme.
- Commit f0e3fd580192d1dddbecf16b0758bfeb57f9da4f: ana zikir panelinde kemerli üst form; tarihçe üstündeki gereksiz büyük banner kaldırıldı.
- Commit 9f4a1864e3d4b5a9366a6a130f47fd498eae34b6: karşılama, sayaç ve tamamlanma örtülerinde alt navigasyon gizlendi; zikir listesinde seçili gün "Bugün" olarak işaretleniyor.
- CI run #71 / 49435590036 (commit f0e3fd5...) testDebugUnitTest aşamasındayken sonraki kod commitleri nedeniyle cancel edildi. Son kaynak commit 9f4a1864... için yeni CI sonucu bekleniyor.
- Uyarı: görsel ekran düzenleri kodlandı ancak gerçek Android cihaz/emülatör ekran görüntüsü alınmadı; birebir görsel kabulü ancak APK üzerinde ekran kontrolüyle yapılabilir. Pexels fotoğrafı halen uzak URL'den yükleniyor ve ilk çevrimdışı açılış için yerel asset dönüşümü açık iş.


## 2026-12-15 — Ana ekran eksik zikir göstergesi
- `HomeScreen` içinde seçili günden önceki program günleri taranarak 1000'e ulaşmamış zikir kayıtları hesaplanır.
- Ana ekrana krem zeminli, altın kenarlıklı “Önceki günlerden eksik zikir” bilgi kartı eklendi.
- Kart, önceki günlerden tamamlanmayı bekleyen zikir kayıtlarının sayısını gösterir; sayaç değerlerini veya geçmiş kayıtları değiştirmez.
- Değişiklik `feature/recep-ayi-zikirleri` dalında `aeeeda811c2cbd3ac7acc7cbf198be132ea4385b` commit'iyle kaydedildi. APK/CI doğrulaması bekleniyor.


## 2026-12-15 — Uygulama başlatıcı simgesi
- Zümrüt yeşili zemin, altın kemer, hilal ve yıldız öğeleriyle yerel Android VectorDrawable başlatıcı simgesi eklendi: `app/src/main/res/drawable/ic_launcher.xml`.
- AndroidManifest.xml içindeki application `android:icon` alanı `@drawable/ic_launcher` olarak ayarlandı.
- Kod değişiklikleri `feature/recep-ayi-zikirleri` dalında kaydedildi; CI ve cihaz görünümü henüz doğrulanmadı.


## 2026-12-15 — Çevrimdışı cami görseli
- Pexels'e bağlı uzak görsel çağrıları kaldırıldı. Karşılama, ana ekran, sayaç ve tamamlanma görselleri yerel `drawable-nodpi/mosque_courtyard.jpg` kaynağından yükleniyor.
- Böylece ilk açılışta fotoğraf indirme veya ağ bağlantısı gerekmiyor; ekranlar aynı görsel diliyle çevrimdışı da görüntüleniyor.
- MainActivity içindeki 5 görsel çağrısı yerel kaynağa geçirildi.


## 2026-12-15 — Liste, tarihçe ve ayarlar ekranları: görsel bütünlük
- Zikir listesi, tarihçe ve ayarlar ekranlarının üst kısmına yerel cami görseliyle kemerli, altın çerçeveli başlık alanları eklendi.
- Ortak MosqueBanner bileşeni kemerli üst hat, zümrüt karartma katmanı, altın bölüm etiketi ve serif başlıkla tek tasarım diline alındı.
- Zikir listesinin altındaki tekrar eden banner kaldırıldı; banner artık ekranın giriş kompozisyonunda kullanılıyor.


## 2026-12-15 — Görsel altyapısının tamamen çevrimdışı hâle getirilmesi
- Beş uzak cami fotoğrafı çağrısı yerel `drawable-nodpi/mosque_courtyard.jpg` kaynağına geçirildi.
- Görsel için kullanılan Coil bağımlılığı ve artık gereksiz olan INTERNET izni kaldırıldı.
- `RecepApplication` ağ üzerinden görsel indiren Coil ImageLoaderFactory yerine standart Application sınıfına dönüştürüldü.
- Kotlin kaynaklarında kalan harici URL bulunmadığı kontrol edildi; zikir programı, takvim, geçmiş, bildirim ve yedekleme yerel çalışıyor.


# ARENA.AI DEVİR KAYDI — 15 ARALIK 2026

Bu bölüm, yukarıdaki eski notlara göre DAHA GÜNCEL ve esas alınması gereken proje durumudur. Çelişki varsa bu devir kaydı esas alınmalıdır.

## 1. GÜNCEL GITHUB DURUMU
- Repo: https://github.com/matufekci/recep-ayi-zikirleri
- Çalışma dalı: `feature/recep-ayi-zikirleri`
- Devir kaydından hemen önce doğrulanan HEAD: `e3f34e38145fc2eae0610197a16be832c056cf1b`
- `main` dalı değiştirilmemelidir. Bütün geliştirme yalnızca feature dalında yapılmalıdır.
- Proje dili: Kotlin; UI: Jetpack Compose + Material 3.
- Paket/applicationId: `com.recepayizikirleri.app`
- minSdk 24, compileSdk 35, targetSdk 35, Java 17, Gradle 8.11.1.
- Son doğrulanan kaynak dosyalar: `MainActivity.kt` (yaklaşık 70 KB, tek büyük Compose dosyası), `Program.kt`, `data/Database.kt`, `data/BackupManager.kt`, `HijriDateProvider.kt`, `notifications/NotificationScheduler.kt`.
- Testler: `ProgramTest.kt`, `ReminderRulesTest.kt`.
- UI kodunun önemli bölümü hâlâ `MainActivity.kt` içindedir. Görsel iyileştirme sırasında işlev mantığı korunmalı; büyük çaplı mimari refaktör yalnızca zorunluysa ve regresyon testleriyle yapılmalıdır.

## 2. EN SON DERLEME / APK DURUMU
- GitHub Actions workflow: `.github/workflows/android.yml`
- Son doğrulanan CI run: #81, run ID `49442271236`
- Run URL: https://github.com/matufekci/recep-ayi-zikirleri/actions/runs/49442271236
- Head SHA: `e3f34e38145fc2eae0610197a16be832c056cf1b`
- Sonuç: `testDebugUnitTest` SUCCESS; `assembleDebug` SUCCESS; artifact upload SUCCESS.
- Artifact adı: `recep-ayi-zikirleri-debug-apk`
- Artifact ID: `16834366753`
- Artifact ZIP yaklaşık 16.98 MB; GitHub artifact digest: `sha256:daa4847d2bc5f868d8c230bcb0fc08818340c63570f01d0179fe51d54e0233f7`
- Bu CI başarısı HEAD `e3f34e3` içindir. Sonraki her kaynak commiti yeni CI ile doğrulanmalıdır. Sadece önceki bir APK'nın başarılı olması yeni kodun da başarılı olduğu anlamına gelmez.
- CI concurrency aynı dalda yeni push olduğunda önceki işi iptal edebilir. Birbiri ardına çok sayıda küçük commit atmak yerine ilgili değişiklikleri birleştirip mantıklı bir commit halinde gönder.

## 3. SON TASARIM ÇALIŞMALARI — GERÇEK DURUM
- Renk paleti: koyu zümrüt / derin yeşil, altın, krem / parşömen.
- Ana ekran: 570dp fotoğraf arka planı; üst bilgi; kemerli zümrüt panel; altın sınır; bugünün zikir adı; 1000 hedefi; dairesel ilerleme göstergesi; yeşil başlat butonu; toplam zikir, tamamlanan gün ve önceki günlerden eksik zikir kartları.
- Karşılama: tam ekran fotoğraf, zümrüt karartma, hilal simgesi, serif başlık ve başla butonu.
- Sayaç: tam ekran koyu yeşil fotoğraf katmanı; büyük dairesel sayaç; +1/+10/+100; geri al/sıfırla; tamamla.
- Tamamlanma: tam ekran başarı tasarımı; iki rekât şükür namazı ve dua işaret kutuları.
- Zikir listesi: 29/30 günlük kartlar, gün durumları; üstte yerel fotoğraflı kemerli banner.
- Tarihçe: genel ilerleme, tamamlanan/eksik sayılar, tüm geçmiş/bu ay/bu yıl filtreleri; günlük kartlar; üstte fotoğraflı kemerli banner.
- Ayarlar: bildirim ayarları ve üç saat alanı, Hicrî gün düzeltmesi, 29/30 gün seçimi, tamamlanma işaretleri, dışa/içe yedekleme; üstte fotoğraflı kemerli banner.
- Ortak `MosqueBanner` kemerli üst hat, altın çerçeve ve zümrüt karartma kullanır.
- Özel launcher vector simgesi: `app/src/main/res/drawable/ic_launcher.xml`; manifest `android:icon="@drawable/ic_launcher"` kullanır.
- Önceki günlerden eksik zikir sayısını gösteren kart ana ekrana eklenmiştir.

## 4. GÖRSEL VARLIKLAR / ÇEVRİMDIŞI DURUM
- Yerel görsel: `app/src/main/res/drawable-nodpi/mosque_courtyard.jpg`.
- Bu tek yatay fotoğraf şu an MainActivity içinde beş Image composable tarafından kullanılmaktadır: sayaç, tamamlanma, ana ekran, karşılama ve ortak banner. Kodda 5 adet `R.drawable.mosque_courtyard` referansı vardır.
- Pexels/harici URL çağrıları kaldırılmıştır. MainActivity'de AsyncImage yoktur; Kotlin kaynaklarında harici görsel URL'si kalmamıştır.
- Coil Compose bağımlılığı kaldırılmıştır.
- AndroidManifest'ten INTERNET izni kaldırılmıştır. Bildirim izinleri ve RECEIVE_BOOT_COMPLETED korunmuştur.
- `RecepApplication.kt` standart Application sınıfıdır; ağdan fotoğraf yükleyen Coil ImageLoaderFactory artık yoktur.
- Böylece fotoğraf kaynağı uygulama paketindedir ve ilk açılışta internet gerekmez.
- ÖNEMLİ AÇIK: Dikey tam ekranlar için ayrı portre görsel henüz repoya eklenmedi. Tek yatay görsel dikey ekranlarda crop edildiği için kompozisyon kaybı olabilir. Portre oranlı ayrı, yüksek kaliteli yerel görsel üretip ekle; referans görseldeki atmosferle uyumlu olsun. Yatay banner için mevcut yatay görseli koru. Varlıkların dosya boyutlarını optimize et.
- Gerçek cihaz/emülatör screenshot seti henüz alınmadı. Görselin birebir eşleştiği iddia edilemez.

## 5. TASARIM ÖNCELİĞİ — KULLANICININ KABUL KRİTERİ
Kullanıcı tasarımı açıkça birinci öncelik olarak belirledi. Önceden paylaşılan 8 ekranlı tasarım görseli yaklaşık değil, mümkün olduğunca sıkı görsel referans/kabul ölçütüdür. Kullanıcı bu referansa yakın bir uygulama istiyor.
Görsel dil:
- Gece mavisi / koyu zümrüt mimari fotoğraf atmosferi.
- Krem / parşömen paneller, ince ve belirgin altın konturlar.
- Kemerli / mihrabî panel geometrisi, kontrollü geometrik motif ve zarif süslemeler.
- Serif başlıklar, düzgün hiyerarşi, net tipografi.
- Büyük ve belirgin dairesel sayaç.
- Koyu yeşil ana eylem butonları, krem alt navigasyon ve seçili yeşil durum.
- Yoğun ama ölçülü görsel ayrıntı; ekranlar arasında tek tip bileşen dili.
- Ekran ölçülerinde taşma yok; 360dp genişlikten büyük ekranlara uyum; dikey kaydırma ve sistem insets doğru çalışmalı.

Sekiz referans ekran ayrı ayrı karşılaştırılmalıdır:
1. Açılış / karşılama.
2. Ana sayfa.
3. Zikir başlatma penceresi.
4. 29/30 günlük zikir listesi.
5. Tarihçe.
6. Ayarlar.
7. Bildirimler (şu an ayarlar içinde bölüm olarak mevcut; referans bağımsız bildirim ekranıysa ayrı ekran/sekme düzeni değerlendirilmeli; mevcut ayarlar işlevi kaybolmamalı).
8. Tamamlanma.

Orijinal 8 ekran görseli Arena oturumuna kullanıcı tarafından tekrar yüklenmelidir; Arena bu sohbetin görselini otomatik olarak göremeyebilir. Referansı görmeden tahminle "birebir yaptım" deme.

## 6. İŞLEVSEL GEREKSİNİMLER — TASARIM DEĞİŞİKLİKLERİNDE KORU
- Zikir sırası ve adları Program.kt içindeki 30 kayıtla aynı kalmalı.
- Her zikir hedefi 1000.
- 29 günlük ayda 29. gün YA BEDİ ve YA VARİS ayrı iki kayıt/iştir; ikisi de tamamlanmadan program bitmemeli.
- 30 günlük ayda YA BEDİ 29. gün; YA VARİS 30. gün; ikisi de tamamlanmadan tamamlanma ekranı açılmamalı.
- +1/+10/+100, geri al, sıfırla onayı, tamamla onayı, titreşim, her sayımda otomatik kayıt; sayaç 1000'i aşmamalı.
- Önceki günlerin eksikleri bugünün sayımından ayrı tutulmalı ve geçmişten tamamlanabilmeli.
- Room verisi, yedek dışa/içe aktarma ve geçmiş kayıtları korunmalı.
- Bildirimler: günlük 12:00, eksik 16:00, önceki gün eksikleri 09:00 varsayılan; her biri ayrı aç/kapat ve saat ayarı. Reboot/time/timezone değişiminde zamanlama yenilenmeli.
- Hicrî tarih yerel Android ICU ile hesaplanır; internet takvimi, GPS veya konum servisi ekleme. Manuel ±2 günlük düzeltme korunmalı.
- Ay uzunluğu 29/30 seçeneği ve ayar kalıcılığı korunmalı.
- Tamamlanma sonrası şükür namazı ve dua işaretleri Room'da saklanmalı.
- Tarihçe tüm geçmiş/bu ay/bu yıl filtreleriyle çalışmalı.
- Uygulama internet olmadan temel işlevlerini çalıştırmalı.

## 7. ARENA.AI İÇİN UYGULAMA TALİMATI
- Önce bu dosyayı ve repodaki gerçek kaynak dosyaları oku; bu notu tek veri kaynağı sanma.
- GitHub bağlantısıyla repo'yu aç; branch `feature/recep-ayi-zikirleri` üzerinden devam et.
- `main` dalına kesinlikle push/merge etme.
- Önce kullanıcıdan alınan 8 ekran görselini incele; görsel kıyasını ekran ekran yap.
- Kullanıcının isteği doğrudan uygulama geliştirmek: yalnızca yapılacaklar listesi/prompt/örnek kod üretip bırakma; repo üzerinde gerçek dosya değişikliklerini uygula.
- Her tasarım değişikliğinde mevcut state, Room, navigation, notifications, backup ve 29/30 günlük mantığa dokunmadan ilerle.
- Her milestone sonrası `CHAT_CONTEXT_BACKUP.md` bu son durumla güncelle.
- Çalışma sonunda Unit test + Debug APK üretimi çalıştır. Başarısızsa hatayı gider; başarılı değilken APK hazır deme.
- Mümkünse Android emulator ile 8 ekranın screenshot'larını çıkar, 360x800 ve 412x915 gibi farklı viewportlarda düzeni incele; screenshotları kullanıcı referansıyla karşılaştır. Emulator erişimi yoksa açıkça belirt.
- Ekran görüntüleriyle doğrulanmadan "tasarım birebir tamamlandı" deme.
- Tasarım önceliğini işlev geliştirmelerinin üstünde tut; yeni işlev yalnızca tasarımın gerektirdiği veya mevcut işlevin düzeltildiği ölçüde yapılmalı.
- İlk iş: mevcut dalı çek, git status ve HEAD'i doğrula, bu yedekle kaynak kodun uyumunu kontrol et. Ardından dikey fotoğraf varlığını ve 8 ekranlı görsel eşleşmesini tamamlamaya başla.


# ARENA.AI — 15 ARALIK 2026 — SEKİZ EKRANLI TASARIM UYGULAMASI

## Bu oturumda ne yapıldı
- Depo `arena/b5fb3fc8-recep-ayi-zikirleri` dalına `origin/feature/recep-ayi-zikirleri` (41a0803) merge edilerek devralındı; bütün değişiklikler bu dalda. `main` dalına dokunulmadı.
- Kullanıcının 8 ekranlı referans görseli (Yeni Metin Belgesi.txt + image-1.png) tasarım kabul kriteri olarak uygulandı.

## Yeni görsel varlıklar (tamamen çevrimdışı)
- `drawable-nodpi/mosque_night_portrait.jpg` (768×1376) — karşılama + sayaç ekranı gece cami.
- `drawable-nodpi/mosque_sunset_portrait.jpg` (768×1376) — tamamlanma ekranı gün batımı.
- `drawable-nodpi/mosque_courtyard_day.jpg` (768×1376) — ana sayfa gündüz avlu.
- `drawable-nodpi/mosque_panorama.jpg` (1584×672) — yatay banner/footer (liste, tarihçe, ana sayfa kartı).
- `drawable/tesbih.png` (RGBA) — yeşil tesbih, PIL ile üretildi; sayaç, halka ve başlatma penceresi.
- `drawable/praying_silhouette.png` (RGBA) — şükür namazı silüeti, PIL ile üretildi.
- `drawable/ic_notification.xml` — bildirim küçük ikonu (hâl + yıldız, alpha maskesi).
- Eski 360×240 `mosque_courtyard.jpg` kaldırıldı (kullanım kalmadı). Harici URL/Coil/INTERNET yok.

## Ekranlar (MainActivity.kt yeniden tasarlandı, işlev mantığı korundu)
1. Karşılama: tam ekran gece fotoğrafı + GoldArchFrame (çift altın bordür, köşe süsleri, mihrab kemeri), altın serif başlık, süsleme çizgisi, izin metni + BAŞLAYALIM.
2. Ana sayfa: gündüz avlu fotoğrafı, tarih satırı, kemerli mihrab "Bugünün Zikri" paneli, Gün X/Y hapı, özel Canvas yeşil ilerleme halkası (krem pist + zümrüt geçiş + tesbih + N/1000), koyu yeşil "Zikre Başla", krem bağlama kartı, toplam/tamamlanan/eksik kartları.
3. Başlatma penceresi: krem kart, tesbih görseli, "Zikri Başlattınız", dua metni, süsleme, Tamam.
4. Zikir listesi: başlık, numaralı krem satırlar, "1000 Defa"/isim, Tamamlandı/Bekliyor/Bugün/Devam ediyor çipleri, bugün vurgusu, altta tam genişlik foto footer, üst bar geri+paylaş.
5. Tarihçe: üst bar geri+başlık+ takvim (Bu Ay) ikonu, hap filtreler, kompakt gün/toplam/eksik şeridi, beyaz gün kartları (✓/numara, zikir, 1000 Defa, çekilen/kalan, tarih), altta altın çerçeveli alıntı foto kartı.
6. Ayarlar: referanstaki gibi Bildirim Ayarları kartı (başlık aç/kapat + 3 yeşil anahtar), Hatırlatma Saatleri kartı, "Uygulama Ayarları" etiketi + açılır satırlar (Takvim, Tamamlanma, Yedekleme), Hakkında ve Uygulamayı Paylaş satırları.
7. Bildirimler: referans ekranı sistem bildirim çekmecesi olduğundan uygulama içi ayrı ekran yerine bildirimlerin kendisi referansa göre yazıldı: "Günün Zikri — Bugün 'X' zikrini çekmeyi unutmayın. 🌿", "Zikir Hatırlatması — Yarım kalan zikiriniz için 'X' zikrini tamamlayın."; yeni hilal küçük ikon + renk. Ayarlar bölümündeki üç bağımsız anahtar ve saatler korundu.
8. Tamamlanma: gün batımı fotoğrafı + GoldArchFrame, taraklı yeşil madalyon ✓, altın başlık, krem şükür kartı (silüet + iki onay + "Ardından dua etmeyi unutmayın..."), TAMAM.

## İşlev koruması ve küçük düzeltmeler
- 30 zikir, 1000 hedef, +1/+10/+100, geri al/sıfırla/tamamla onayları, otomatik kayıt, 29/30 gün (YA BEDİ/YA VARİS) mantığı, eksik zikir ayrımı, filtreler, bildirim kuralları/saatleri, reboot/timezone, Hicrî ±2 gün, yedekleme değişmedi.
- Ana sayfa tek halka + tek başlatma butonu artık tamamlanmamış ilk zikri hedefler (29. gün çift zikirde panel her ikisini de "n / 1000" gösterir).
- Bitiş ekranı hatası giderildi: eski kodda program bitince TAMAM'a basılsa da ekran kapanmıyordu; artık `finish_acked` tercihiyle bir kez gösterilir ve kapanır (yedek geri yüklemede de korunur).
- Üst çubuk `statusBarsPadding` + Scaffold `contentWindowInsets = 0` ile durum çubuğu paylaması tam olarak bir kez uygulanır; styles.xml'e `windowOptOutEdgeToEdgeEnforcement` eklendi (Android 15 edge-to-edge güvenliği).
- Alt gezinme: krem zemin, altın üst çizgi, seçili koyu yeşil (gösterge şeffaf), 4 sekme korundu (Zikir Listesi sekmesi referanstaki "Dua" yerine işlev gereği korundu; liste üst çubuk geri+paylaş ile açılır).

## Test/CI durumu
- Yerel ortamda JDK/Android SDK/emülatör yok (indirme erişimi kısıtlı) — yerel derleme, birim test veya ekran görüntüsü alınamaz; gerçek cihaz/emülatör görüntüsü alınmamıştır.
- `.github/workflows/android.yml` push dallarına `arena/**` eklendi; CI (testDebugUnitTest + assembleDebug + artifact) bu dal için çalıştırılacak ve sonuç bu dosyaya işlenecek.

## CI doğrulaması (15 Aralık 2026)
- `animateFloatAsState` import paketi `androidx.compose.animation.core` olarak düzeltilip yeniden gönderildi.
- Run #49450372188 (commit 8111461): `Run unit tests` SUCCESS, `Build debug APK` SUCCESS, `Run actions/upload-artifact` SUCCESS.
- Artifact: `recep-ayi-zikirleri-debug-apk`, artifact ID `16836219704`, boyut ~17.8 MB, süresi dolmadı.
- Birim testleri (ProgramTest, ReminderRulesTest) yeşil; derleme hatası kalmadı.
- Compile hataları artık workflow ::error annotation'larıyla API'ye düşüyor (log indirme ortamda engelli olduğundan).
- Emülatör/cihaz olmadığından 8 ekranın screenshot'ı hâlâ alınmadı; görsel eşleşme kullanıcı tarafından APK üzerinde kontrol edilmelidir.

## Ultra gerçekçi tasarım turu (15 Aralık 2026, commit c750ff1)
- Fotogerçekçi tesbih fotoğrafı üretildi; beyaz arka planı flood-key ile şeffaflaştırıldı, 640px'e küçültülüp `drawable/tesbih.webp` (62 KB) yapıldı — halka, sayaç ve başlatma penceresinde artık gerçek fotoğraf.
- İşlenmiş altın mihrab çerçevesi üretildi (flood-key + beyaz temizliği), `drawable-nodpi/gold_frame.webp` (326 KB) olarak eklendi; karşılama, splash ve tamamlanma ekranlarında tam ekran FillBounds ile kullanılıyor. Canvas ile çizilen eski GoldArchFrame silindi.
- Yeni açılış yüklemesi: SplashOverlay — gece fotoğrafı + altın çerçeve + metalik altın başlık + "Yükleniyor..." spinner, 1.4 sn sonra fadeOut ile içeriğe geçer (referans ekran 1 ile birebir).
- Metalik altın geçişli (GoldMetal Brush) hero başlıkları: karşılama, splash ve tamamlanma başlıkları artık gradyan altın.
- Fotogerçekçi derinlik: tüm krem kartlara 2–10 dp elevation gölgeleri, mihrab paneline 10 dp gölge, alıntı foto kartına 8 dp gölge; karşılama/splash/sayaç/tamamlanma fotoğraflarına radyal vignette katmanı.
- Dört cami fotoğrafına UnsharpMask keskinleştirme uygulandı; kalite %84'e çıkarıldı.
- Bildirim küçük ikonu, tesbih ve diğer varlıklar çevrimdışı; hâlâ internet izni yok.
- CI run 49455741699 (c750ff1): unit test + assembleDebug + artifact SUCCESS.

## GitHub Pages tasarım önizlemesi (15 Aralık 2026, commit 1226269 + 6e9b0b5)
- Kullanıcı kendi github.io sitesini (matufekci.github.io/tesbihat) bağladı ve uygulamayı çevrimiçi izleyebileceği bir sayfa istedi; ayrıca ekran görüntüsü alabilmem için tarayıcı tabanlı site gerekiyordu.
- `docs/` klasörü: `index.html` (8 telefon maketi: açılış, ana sayfa, başlatma penceresi, 30 günlük liste, tarihçe, ayarlar, bildirim gölgesi, tamamlanma — her biri gerçek uygulama düzeninin HTML yansıması), `style.css`, `app.js` (lightbox), `assets/` = uygulama drawable'larından kopya (4 cami jpg, gold_frame.webp, tesbih.webp, praying_silhouette.png); toplam ~1.3 MB, tümü yerel/çevrimdışı.
- Sayfa dürüstçe "tasarım önizlemesi" olarak etiketlendi; başlıkta CI badge + depo/PR/CI bağlantıları, altta proje durumu bölümü var.
- Yerel görsel doğrulama: `/tmp/shot` puppeteer kurulumu (@sparticuz/chromium; `LD_LIBRARY_PATH=/tmp/al2023/lib` şart; `.mjs` + `await chromium.executablePath()`) ile 8 ekran tek tek screenshot alınıp incelendi ve düzeltildi: tarihçe satırları blok, madalyon ortalanması, tarih gölgesi, splash "Yükleniyor" konumu, sayaç halkası üstten başlangıç (uygulamadaki drawArc(-90f) ile parite), liste alt foto geçişi, tamamlanma başlığı okunabilirliği.
- Uygulama değişikliği (parite): MainActivity bitiş diyaloğuna çerçeve üzeri %45 koyuluk katmanı (`Color(0x73062923)`) — altın başlık altın çerçeve üzerinde okunur kalsın. CI 6e9b0b5: test + assembleDebug + artifact SUCCESS.
- Pages etkinleştirme denemesi: GH_TOKEN ve GITHUB_TOKEN (integration) `POST /repos/.../pages` → 403 "Resource not accessible by integration"; workflow içi `configure-pages enablement: true` de aynı403 ile başarısız oldu → `pages.yml` kaldırıldı. Kullanıcı "Deploy from a branch" seçeneğini onayladı ve ayarı kendi hesabından yaptı.
- **YAYINLANDI ve doğrulandı (15 Aralık 2026):** Settings → Pages → Deploy from a branch → `arena/b5fb3fc8-recep-ayi-zikirleri` + `/docs` (ilk kayıtta klasör `/` kalmıştı, kullanıcı `/docs` olarak düzeltti). `GET /pages` → status `built`; `fetch_page https://matufekci.github.io/recep-ayi-zikirleri/` ile 8 ekran + özellikler + durum bölümü + asset URL'leri canlı olarak doğrulandı. Bu adres kullanıcının takip edeceği kalıcı önizleme URL'idir.
- Bu sırada site Arena canlı önizlemesinde de (statik http.server :8080) yayınlanıyor.

## Ultra gerçekçilik — uygulama denetimi ve son rötuşlar (15 Aralık 2026)
- Kullanıcı "bütün ultra gerçekçi efektleri ve görselleri asıl uygulamaya ekle" dedi; kapsamlı denetim yapıldı: gold_frame ×3 (karşılama/splash/bitiş), tesbih ×3 (halka/sayaç/pencere), GoldMetal başlıklar ×5, SplashOverlay, 4 cami fotoğrafı + silüet, vignette ×4, kart elevasyonları 2–10 dp, mihrab paneli elmas süsü, banner/thumb altın çerçeveleri, liste alt foto, tarihçe alıntı kartı — tümü zaten c750ff1 ile uygulamada (CI yeşil). Eksik yok; önizleme = uygulamanın HTML yansımasıdır.
- Önizlemede yapılp uygulamaya eklenen son okunabilirlik pariteleri: tarih satırı krem renk + SemiBold + gölge, "30 Gün Tamamlandı!" başlığına gölge, splash "Yükleniyor..." alt boşluğu 24→72 dp + gölge (altın çerçeve bandının üstüne binmiyor).

## Birleştirme turu: Tarihçe+Liste, alt navigasyon, geri tuşu, tesbih (15 Aralık 2026)
- Kullanıcı istekleri: (1) Tarihçe ve Zikir Listesi çok benzer → tek listede sentezlensin; (2) ana sayfaltındaki "önceki günlerden eksik zikir" kartı listeye yönlendirsin (sadece görünümdü); (3) alt navigasyon kalksın — sol üst menü→liste, sağ üst dişli→ayarlar yeterli; (4) sistem geri tuşu uygulamadan çıkmasın, ana sayfaya dönsün; (5) zikir ekranındaki tesbihte beyaz patch'ler temizlensin.
- Uygulama: `ZikirListScreen` Tarihçe ile birleştirildi — başlık + özet şerit (GÜN/TOPLAM ZİKİR/EKSİK) +30 satır (yeşil ✓, tamamlanma tarihi, "Çekilen n • Kalan"/"Başlanmadı" satır bilgileri, chip'ler) + alıntı kartı. `HistoryScreen` ve `historyFilter` silindi; dönem filtreleri (Tüm Geçmiş/Bu Ay/Bu Yıl) kaldırıldı (program zaten tek aylık) — kullanıcıya raporlandı.
- Sekmeler yeniden numaralandı: 0=Ana Sayfa, 1=Zikir Listesi, 2=Ayarlar. `NavigationBar` (4 sekme) tamamen kaldırıldı; TopBar: sol menü ikonu→liste, sağ dişli→ayarlar, geri oku→ana sayfa.
- Eksik-zikir kartı: `.clickable { onOpenList() }` + ChevronRight afiş → liste sekmesi.
- `BackHandler(enabled = welcomeDone && tab != 0) { tab = 0 }` — menülerde sistem geri ana sayfaya döner, ana sayfadan çıkış (dialog'lar kendi back'ini yutar, bitiş ekranı kapatılmaz).
- Tesbih beyaz patch temizliği: `/tmp/tesbih_photo_raw.png` (1408×768) → genel nötr-beyaz key (min>214,spread<32) +2 tur komşuluk defringe → kalan saf beyaz:0; krem zeminde0 beyaz piksel; kırpılıp640×323 WEBP q84 (56KB) → `drawable/tesbih.webp` + `docs/assets/tesbih.webp`.
- Önizleme sitesi senkron:7 ekran (Tarihçe figürü silindi, başlıklar Yedi ekran), alt nav HTML/CSS kaldırıldı, liste birleştirilmiş hâl (istatistik+tarihler+Çekilen/Kalan+alıntı), ana sayfaya TOPLAM/TAMAMLANAN istatistikleri + eksik kartı eklendi; eksik kartı/menü/dişli lightbox ile liste/ayarları açar; `.content` kaydırılabilir (scrollbar gizli) — eksik kartı ve alıntı kartı böylece görülebilir.

## Küçük cilalar turu (15 Aralık 2026)
- Tarama sonuçları: bildirimler sağlam (POST_NOTIFICATIONS isteği var, setAndAllowWhileIdle, boot yeniden kurulum), TODO/FIXME yok, sayaçta titreşim zaten vardı (`haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)` +1/+10/+100'de).
- **Yatay mod kilidi**: MainActivity'ye `android:screenOrientation="portrait"` — sayaç ekranı dönünce düzen/ UI durumu korunur.
- **Adaptive ikon**: eski `@drawable/ic_launcher` (108dp mihrab+hilal vektörü) → `@mipmap/ic_launcher`:
  - `mipmap-anydpi-v26/ic_launcher.xml` (adaptive: bg `#073B32` + foreground)
  - `drawable/ic_launcher_foreground.xml` — aynı sanat, group scale0.72 (güvenli daire içi)
  - `mipmap/ic_launcher.xml` — API24-25 için tam vektör fallback
  - `values/colors.xml` → `ic_launcher_background`
- XML doğrulama ✓; derleme kapısı CI.

## Ultra gerçekçi ikon (15 Aralık 2026)
- Aynı tasarım (mihrab + hilal + yıldız + kapı + kaide) photorealistic3D render'a çevrildi (generate_image: altın işlemeli mihrab, dokulu zümrüt zemin, PBR/stüdyo ışık).
- %90 merkez kırpma (altın çerçeve daire maskesinde okunsun) → `drawable-xxxhdpi/ic_launcher_foreground.webp`432×432 q92 (35KB) — adaptive icon foreground.
- API24-25 fallback: `mipmap/ic_launcher.png`192px (vektör xml silindi); `drawable/ic_launcher_foreground.xml` (vektör) tip çakışmaması için silindi.
- Daire maske önizlemesi doğrulandı: `/tmp/shot/icon_circle_preview.png` (+ workspace `icon_preview.png`, commit dışı).

## Üretim-hazırlık turu: dağıtım altyapısı (15 Aralık 2026)
- Kullanıcı: "tam işlevsel + kullanıcıya dağıtılabilir" eksiklikleri gider, testleri kendisi yapacak.
- **Bulunan ve giderilen eksikler:**
  1. Hicrî ±2 değişince bildirimler yeniden kurulmuyordu → `onHijriOffset` içine `scheduleAll` eklendi.
  2. Paylaşım metninde indirme linki yoktu → releases URL eklendi.
  3. Hakkında'daki sürüm hardcoded'dı → `BuildConfig.VERSION_NAME` (`buildFeatures.buildConfig=true`).
  4. Release imzası/derlemesi/dagitimi yoktu → aşağıda.
  5. `.gitignore` yoktu → oluşturuldu (build, *.p12/*.jks, keystore/, icon_preview.png).
- **İmzalama:** Python cryptography ile self-signed PKCS12 üretildi (`keystore/release.p12` — GITIGNORE, commit değil). Gradle: `RELEASE_STORE_FILE/PASSWORD/KEY_ALIAS/KEY_PASSWORD` env varsa release imzalanır, yoksa debug imzasına düşer (build asla kırılmaz). `isMinifyEnabled=false` (R8 riski yok, cihaz testi kullanıcıda).
- **CI (android.yml):** keystore decode (sırra koşullu) + `assembleRelease` + `recep-ayi-zikirleri-release-apk` artifact'ı eklendi.
- **Dağıtım (.github/workflows/release.yml):** `v*` etiket push'u → imzalı release APK → `gh release create` ile GitHub Release + APK ekli.
- **SIRLAR KULLANICI TARAFINDAN GİRİLECEK:** gh token'ı secrets yazmaya yetkili değil (403 integration). `keystore/SIFRELER.txt` içinde hazır kart:4 sırrın adı+değeri (RELEASE_KEYSTORE_B64, RELEASE_STORE_PASSWORD, RELEASE_KEY_PASSWORD, RELEASE_KEY_ALIAS). Sırlar yokken release debug imzasıyla derlenir (uyarı notice ile loglanır).
- README'ye Download/Installation bölümü eklendi.

## Tema sistemi: Zümrüt / Gül / Gül Kurusu (15 Aralık 2026)
- Kullanıcı: birkaç renk teması + tema uyumlu ultra gerçekçi görseller + karşılama ekranında tema seçimi; palet çok açık olmasın, yeşil tasarım gül ve gül kurusu tonlarında olsun.
- **Palet mimarisi:**15+ renk `private val` → `internal var by mutableStateOf` (aynı kullanım noktaları korundu — büyük refactor yok). `applyTheme(id, activity?)`1=Koyu gül/bordo,2=Mat toz pembe, else=Zümrüt; window status/navigation bar Deep'e boyanır (`toArgb`). `themeId` durumu + `theme_id` pref.
- **Yeni renkler:** GoldLight, GoldSoft, CreamBtn, ArcLight/ArcMid/ArcDark eklendi; literal turları: Deep scrim'ler → `Deep.copy(alpha)`,0x2E7D4F→ChipTodayBg/ActionGreen, today satırı→ChipDoneBg, pill→CreamBtn, dateLabel→Cream, divider→Gold.copy(.4), switch'ler ActionGreen/CardCream. Nötrler (siyah gölge, amber eksik, sıcak gri switch) tema dışı bırakıldı.
- **Görseller (12 yeni):** generate_image ile8 arka plan (gül/gk: night, courtyard, panorama, sunset — koyu zeminli, soluk olmayan renk grade) +2 pembe/mürdüm tesbih (beyaz zeminde üretilip nötr-beyaz flood + büyük bileşen pass'ı ile keylendi: kalan açık168/66 örnek); gold_frame×2 PIL HSV hue-shift ile altın→gül altını/toz pembe altın (geometri+alfa korunur, doygunluk0.60/0.58 ile palet uyumu). Boyutlar orijinalle aynı (768×1376,1584×672).
- **themedRes(green,gul,gk)** ile13 painterResource çağrısı tema uyumlu; prying_silhouette ortak (monokrom).
- **WelcomeScreen yeniden yazıldı:** kaydırılabilir — tema seçimi3 kart (swatch+seçili ✓), Ay Uzunluğu30/29, Günlük Hatırlatma Switch, izin notu, BAŞLAYALIM. Parametrelerle state'e bağlı (welcome içinden de tema değişir).
- **Ayarlar:** "Görünüm" bölümü3 çipli (Zümrüt/Gül/Gül Kurusu + renk noktaları) — welcomeDone=true kullanıcılar için değişim yolu.
- **Yedekleme:** export `themeId`, import `theme_id` + onSuccess'te applyTheme.
- **Bildirim rengi:** NotificationScheduler `.setColor(Emerald.toArgb())` (internal palet + import).
- onCreate: setContent ÖNCESİ applyTheme(pref, this) — ilk kare doğru temayla.
- Doğrulama: balance373/373,1593/1593; themedRes13+1; tüm bağlantılar grep OK. CI kapısı = derleme.

## Önizleme sitesi tema uyumu (15 Aralık 2026)
- docs/ üç temaya uyumlu hale getirildi (kullanıcı "uyumlu hale getir" dedi).
- **style.css**:20+ yeni CSS değişkeni (--pill/--today-bg/--ring-arc/--metal/--gold-rgb...); rest dönüşümü:23 altın +13 krem +23 deep rgba → rgba(var(--rgb)); hardcode greens → var. `body.t-gul` / `body.t-gk` sınıfları tüm paleti + gradyanları (page/header/topbar/metal) değiştirir. Tema seçici butonları + karşılama (.s-welcome) stilleri eklendi.
- **index.html**: üst bara3 butonlu tema seçici; yeni **2 · Karşılama / Tema Seçimi** figürü (id=welcome-card, tema kartları tıklanınca site teması değişir — data-theme'ler JS ile senkron);_caption'lar1-8'e yeniden numaralandı, "Yedi"→"Sekiz" (meta/header/h2/hint);11 görsеле data-gul/data-gk öznitelikleri (night, frame×2, courtyard×3, tesbih×3, panorama×2, sunset).
- **app.js**: applySiteTheme(t) — body sınıfı + img src swap (data-orig ile geri dönüş) + [data-theme] active senkronu + localStorage("preview_theme"); tema tıklaması lightbox'ı açmaz (guard); lightbox klonları da swap'e dahil.
- **Doğrulama (puppeteer)**:8 figür/8 caption sıralı; d1 yeşil→d2 t-gul+gül src'ler→d3 welcome kartından t-gk→d4 geri zümrüt; ring conic rgb(224,116,143) gül; layout taşma yok (goBottom619<760);13 öğelik stil matrisi3 temada tam eşleşme;0 JS hatası. Ek dosyalar .qa/ (gitignore).
- Görsel ek boru hattı bu turda yanlış dosya döndürdü (stale) — programatik kanıtla geçildi; kullanıcı canlı siteyi kendi gözünde doğrulayacak.
- Ek düzeltmeler: ayarlara Görünüm çipleri eklendi (.tchip/.theme-chips); büyük dönüşümde :root kapanış `}`'si düşmüştü (CSS nesting sayesinde sessiz çalışıyordu) → onarıldı (275/275); JS `on` sınıfı da senkronlanıyor; yetim `.theme-switch button {` seçicisi onarıldı. Son testler: braces eşit, chip on sync, overflow yok,0 hata.

## Gül teması kaldırıldı + karşılama yeniden tasarlandı (16 Aralık 2026)
- Kullanıcı: karşılama ekranı çok karmaşık → ultra gerçekçi yeniden tasarla (arka plan gerçek görsel şart değil/%100 opaklık şart değil); **Gül teması kaldırılsın, Gül Kurusu kalsın**.
- **Gül kaldırma (uygulama):** applyTheme case1 silindi (eski theme_id=1 → else/zümrüt'e düşer); themedRes3→2 argüman (13 çağrı); tema listeleri2'ye indi (welcome themeOptions + settings chips + swatch when);6 _gul drawable silindi (kodda0 iz).
- **Yeni karşılama (Compose):** gece fotoğrafı **alpha .30** (derinlik için) + Deep gradyan scrim + radial vinyet + **ince altın çerçeve** (tam süslü çerçeve kaldırıldı — karmaşanın kaynağı) + metal başlık + **cam kart** (beyaz %7, gold border, gölge): TEMA radyo satırları (swatch + ✓), AY UZUNLUĞU segment, Günlük Hatırlatma switch; altında not + BAŞLAYALIM. verticalScroll güvenli; alpha import eklendi. Balance371/371.
- **Önizleme senkronu:** üst bar1 buton, welcome2 radyo kartı, settings2 tchip; data-gul×13 silindi; body.t-gul CSS kaldırıldı; app.js clamp `t===1→0` (eski localStorage1 → zümrüt) + data-gk swap;6 _gul asset silindi; yeni .s-welcome CSS (dim .30, w-scrim, w-vignette, w-line, glass, wt-list) — braces280/280.
- **Doğrulama (puppeteer):** legacy1→zümrüt ✓;2 btn/2 wt/2 tchip/0 data-theme=1 ✓; glass/dim.30/line ✓; goBottom653<760 taşma yok ✓; gk seç →3 kontrol senkron + _gk swap ✓; geri dönüş ✓; kırık yerel görsel0; hata yalnızca sandbox badge sertifikası.

## Ultra-profesyonel karşılama + açılış yenilemesi (16 Aralık 2026)
- Kullanıcı ekran görüntüleriyle "profesyonellikten uzak, en baştan tasarla" dedi.
- **Kök nedenler:** (1) `.s-welcome` temel kuralı (background:var(--deep)) önceki yenilemede silinmiş → ekran şeffaf, açık zemin üzerine fotoğraf binmişti; (2) scrim/vinyet kuralları **geçersiz `rgb(var / alfa)` sözdiziminde** → hiç çalışmıyordu (3. fotoğraf soluk). (3) Açılışta tam ekran süslü çerçeve ucuz görünüyordu.
- **Düzeltme (önizleme):** `.s-welcome` base geri;4 scrim `rgba(var, a)`; cam kart %9 + gold %45 kenar +60px gölge; aktif tema satırı altın tonlu (gold.12); başlık drop-shadow; açılıştan **çerçeve kaldırıldı** → ince altın hairline + **çift çizgili mihrab kemeri SVG** (tepe noktası + finial) + altın ince halkalı yükleyici +3px harf aralıklı altın metin.
- **Uygulama:** SplashOverlay yeniden (aynı dil: wash+vignette+hairline+Canvas kemer+gold spinner); karşılama cam/aktif satır rafine. Balance373/373.
- **Doğrulama (puppeteer,2 tema):** welcomeBg koyu (zümrüt6,41,35 / gk37,23,26) ✓ scrim+vinyet geçerli ✓ gold tonlar her iki temada ✓ splash çerçeve0/hairline+kemer içeride ✓ taşma0/kırık görsel0/JS hata0.
- İlk gönderim9724ebd CI'da düştü: yeni Canvas kemer `Path()` kullanıyordu ama `androidx.compose.ui.graphics.Path` importu yoktu → `a91d863` ile import eklendi → CI success (run49682333955). Pages9724ebd ile build oldu (docs değişiklikleri orada).

## Bitiş ekranı yeni dile geçirildi (16 Aralık 2026)
- Kullanıcı seçim: "Bitiş ekranını da yenile".
- **Uygulama:** gold_frame Image + %45 koyulaştırma katmanı kaldırıldı → ince altın hairline (14dp) + Canvas mihrab kemeri (splash ile birebir aynı geometri); wash .45/.65/.92 + vinyet .52'ye ayarlandı (okunurluk dim'siz korundu). Balance375/375.
- **Önizleme:** frame img + frame-dim div kaldırıldı; hair + kemer SVG eklendi; `.hair/.arch` kuralları `.s-finish`'e açıldı; `.frame`/`.frame-dim` CSS kuralları silindi; vinyet güçlendirildi (.22/.68 + .62/.72/.94).
- **Temizlik:** gold_frame.webp + _gk (app+docs =4 dosya) silindi — artık hiçbir yerde referans0 (grep+HTML+JS doğrulandı).
- **Doğrulama (2 tema):** finish frame/dim0 ✓ hair+kemer içeride ✓ veil geçerli ✓ taşma0 ✓ site geneli kırık görsel0/JS hata0 ✓ splash/welcome regresyon yok ✓.

## Açılış: yazı mihraba bağlandı (16 Aralık 2026)
- Kullanıcı: "Rabbinize yaklaşmak için bir adım daha... yazısını mihrap ile bağla ve ortala."
- **Ölçü tabanlı yeniden çizim:** preview ölçüsü (h3 top96/width196, sub bottom265, screen360) → kemer geometrisi içerik konumuna göre sabitlendi.
- **Uygulama Canvas:** apex18dp + tepede finial boncuğu, spring84dp (yayı tamamen başlığın üstünde), taban278dp (yazının altında kapanan çizgi = eşik), archW0.76w, çift kontur (dış2dp/.34 + iç1dp/.22).
- **Önizleme SVG:** viewBox480×500, width76%, top0; splash/finish ayrı kurallara bölündü (finish eski geometrisini korudu).
- **Doğrulama:** spring clearance12 ✓ base gap8 ✓ title clearance16 ✓ sub+arch ortalanmış ✓ finial hairline içinde ✓ finish regresyon/kırık görsel/JS hata0 ✓.

## Açılış: mihrab + yazı ekranın ortasına alındı (16 Aralık 2026)
- Kullanıcı: "kemeri yazıya bağlamışsın, kemer çok yukarıda — ikisini beraber ekranın ortasına koy."
- **Uygulama:** Column(SpaceBetween) → Box yapısı: yükleme `BottomCenter` (bottom112), içerik `Center` + `offset(y=32)`; Canvas geometrisi `cy = h/2`'ye bağlandı: apex cy-130, spring cy-64, base cy+130.
- **Önizleme:** `.inner` justify-content:center + ilk çocuk `translateY(32px)`; `.loading` mutlak `bottom:112`; kemer `top: calc(50% - 146px)`.
- **Doğrulama (2 tema):** birlik merkezi380=ekran merkezi380 ✓ spring clearance10 ✓ yazı alt boşluğu11 ✓ yükleme112 ✓ alt/orta hizalı ✓ finish regresyon/kırık/JS0 ✓.

## 🎯 v1.0.0 — KALICI APK YAYINLANDI (16 Aralık 2026)
- Kullanıcı: "APK olarak kullanmak istiyorum, sonuca ulaşalım" → kuyruk: CI APK → indirme denemesi (Azure blob ağa takıldı, izinli değil) → release.yml zaten hazır olduğu görüldü → **tag v1.0.0 baseline95d1dac** itildi → run49710069773 success → **Release canlı**.
- **Kalıcı link:** https://github.com/matufekci/recep-ayi-zikirleri/releases/download/v1.0.0/RecepAyiZikirleri-v1.0.0.apk (13.4 MB, release varyantı/R8; secret yok → debug imzası, kurulum+güncelleme stabil).
- Release sayfası: https://github.com/matufekci/recep-ayi-zikirleri/releases/tag/v1.0.0
- Gelecek: yeni sürüm = yeni tag (v1.0.1...) → release.yml otomatik yayınlar;4 secret yapıştırılınca sonraki sürümler release imzasıyla çıkar (imza değişirse bir kez kaldır-kur gerekir). App içi paylaş butonu zaten /releases adresine gidiyor ✓.

## Sayaç iyileştirmeleri → v1.0.1 (16 Aralık 2026)
- Kullanıcı: "tesbihin olduğu yuvarlak yere basınca1 artsın; +1→+33, +10→+100, +100→+500."
- **Uygulama:** buton listesi `listOf(33,100,500)` (krem vurgu n==33); **230dp'lik tesbih dairesi `.clickable`** → guard(count<1000) + undo + persist + haptics ile +1; docs'ta sayaç figürü olmadığından önizleme değişmedi. versionCode2 / versionName1.0.1.

## Önizleme sitesi → canlı uygulama (16 Aralık 2026)
- Kullanıcı: "Önizleme sitesini uygulamanın birebir aynısı yap, sunum sitesi gibi yapma."
- **Yeniden yazım:** header/hero/features/status/footer/figcaption/figure/phone-bezel/lightbox/statusbar **tamamen kaldırıldı** (presentationLeft:0). Yerine `#app` kabuğu: `max-width430 /100dvh`, ekranlar `#app>.screen` absolute, tek aktif.
- **8 ekran gerçek akışla:** splash (1.4s) → karşılama (BAŞLAYALIM, welcome_done) → ana sayfa → başlat onayı → **yeni sayma ekranı** (dokunmatik daire+1, +33/+100/+500, geri al/sıfırla/tamamla, conic-ring) →1000'de otomatik bitiş → liste (JS ile30 gerçek program satırı, canlı istatistik) → ayarlar (tema çipleri) → bitiş. localStorage: theme/welcome_done/demo_count.
- **Düzeltme:** `.home-flow` z2+padding-top530 buton tıklamasını yutuyordu → pointer-events none + çocuklara auto.
- **Doğrulama (puppeteer,390×844):** boot→splash→welcome→home→confirm→count→33→dokun34→undo33→500×2→finish otomatik→home "1000/1000"→list30 satır day1 done "1/30"→ayarlar tema→reload welcome atlanır; overflowX0, kırık görsel0, sunum elemanı0, JS hata0.

## Bildirimler aynı saatte geliyordu → v1.0.2 (17 Aralık 2026)
- Kullanıcı: "Günün zikri ve eksik zikirler aynı saatte geliyor" (ekrandaki iki bildirim de15:25).
- **Kök neden:** `setAndAllowWhileIdle` KESİNSİZ değil — doze'da Android inexact alarmları toplu (batch) teslim eder; farklı saatlerdeki (09:00/12:00) iki alarm aynı bakım penceresinde aynı dakikada düşer.
- **Düzeltme:** `setExactAndAllowWhileIdle` (API23+; API31+`canScheduleExactAlarms` kontrolü → yoksa inexact fallback + `SecurityException` try/catch); manifest'e `SCHEDULE_EXACT_ALARM`+`USE_EXACT_ALARM`+`VIBRATE`; API31+ ayarlarda izin verilmemişse **dokunulabilir uyarı satırı** → `Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM` + package URI (ilk deneme `AlarmManager.ACTION_...` → compile hatası, docs'tan doğrulandı).
- **Etiketler:** alanlar bildirim başlıklarıyla birebir (Günün Zikri / Zikir Hatırlatması / Eksik Zikirler) — önceki karışık etiketler yanlış alanı düzenlemeye yol açıyordu; geçersiz saat formatı artık Toast veriyor (sessiz yutma yok). docs preview etiketleri de eşitlendi.
- **Sürüm:** v1.0.2 (versionCode3) → CI success → tag → release run50057285595 success → **RecepAyiZikirleri-v1.0.2.apk (13.4MB)** yayında.

## Özel sürüm (eş için) — flavor yapısı (17 Aralık 2026)
- İstenen: kopya uygulama; girişe özel fotoğraf + "Bu uygulama özel bir kişi için geliştirildi."; yeşil tema tamamen kalksın, yalnız Gül Kurusu, seçim yetkisi olmasın.
- **Yapı:** `flavorDimensions "edition"` → `standard` (isDefault, suffix yok) + `ozel` (applicationIdSuffix ".ozel" → telefonda standartla birlikte kurulur). bool `ozel_edition` (main=false/ozel=true) + app_name (Özel soneki).
- **Kilit:** `RecepApplication.ozelEdition` (onCreate okur) → `applyTheme` içinde `t = ozel ?2 : id` (tüm çağrılar tek noktada korunur); karşılamada fotoğraf+adanmış metin (`R.drawable.ozel_photo`, main'de yer tutucu4.7KB — gerçek foto `src/ozel/res/...` ile bindirilecek), TEMA bölümü ve ayarlardan Görünüm satırı/çipleri `if(!ozel)` ile gizli. v1.0.3/code4.
- **CI:** `gradle test` (flavor görevleri), artifact yolları standard+ozel, release.yml her iki APK'yı da yayınlıyor.
- **Gizlilik notu:** depo herkese açık → gerçek fotoğraf repo'ya girince herkese açık olur (karar kullanıcıda).

## Özel fotoğraf yerleşimi (17 Aralık 2026)
- Kaynak `NUR_7973.JPG` (8192×5464, yüz yok düğün detay kadrajı: lale buketi + yüzükli eller). **Tam sahne** korunarak 1.5 orana kırpıldı → 900×600, sıcaklık+kontrast+%16 vinyet, `src/ozel/res/drawable-nodpi/ozel_photo.jpg` (~50KB, xxhdpi+ için net).
- Karşılama çerçevesi: `fillMaxWidth().height(196.dp)` + radius22 (ince ekranda taşmaz, Crop kenarlardan doldurur).
- Kullanıcı ayrıca: **depoyu gizli yap** (geliştirmeye engelse değil) — fotoğraf repo'ya girmeden önce `gh repo edit --visibility private` ile gizlendi; Pages (ücretsiz plan) etkilenir, release linkleri giriş ister.
- Karar: kullanıcı depoyu GİZLEMEKTEN VAZGEÇTİ (fotoğraf repo'da herkese açık kalıyor — bilerek, onun kararı).

## Ana ekrana özel blok (17 Aralık 2026)
- Kullanıcı isteği: karşılama fotoğrafı + adanmış yazı **"Zikre Başla" butonunun ALTINA** (ana ekran, yalnız ozel).
- Konum: gece hero Box'ından sonra, krem bağlama kartından ÖNCE (LazyColumn krem zeminde) → fotoğraf fillMaxWidth×184dp radius22 altın çerçeve + yazı **Deep** renkte (krem zeminde görünür, Cream olsaydı kaybolurdu). v1.0.5/code6.

## Odak modu (17 Aralık 2026 — v1.0.6)
- İstenen: zikir ekranında tam ekran odak modu; ekranda HER yere dokunma = +1; tek istisna çıkış ✕ (+1 almaz).
- Uygulama: sayaç Dialog'una `⛶ ODAK` butonu (başlık satırı sağı) → `focusMode`. Odakta: `decorFitsSystemWindows=false` (kenardan kenara), üstte ODAK MODU + 46dp ✕ daire (yalnız kapatır), ortada büyük halka+sayı (64sp), altta ipucu; tam ekran `pointerInput+detectTapGestures` katmanı `addOne()` çağırır — ✕ üstteki katmanda olduğu için dokunma ona gider, geri kalan her yer +1. Halka/butonlar `addOne`'a taşındı (tek mantık). Normal mod: `statusBarsPadding+navigationBarsPadding` ile aynı görünüm korundu. Yeni importlar: detectTapGestures, pointerInput.
- v1.0.6/code7. Not: ilk denemede satır kaydırma hatasıyla denge bozuldu (408/406) → `git checkout` ile geri alınıp birebir metin replace ile düzeltildi (409/409).

## Web önizleme: klavye + odak modu (17 Aralık 2026)
- İstenen: PC'den kontrol + **klavye ile yönlendirme**. docs/ sitesine: (1) `focusify()` — data-nav/act/n/theme/toggle, wt-pill/sw, w-go, ct-tap öğeleri tabindex=0+role=button (buildList sonrası + init); (2) global keydown: **Esc** (ask → odak modu → count/list/settings/confirm'den ana sayfa), **sayma ekranı**: Boşluk=+1 (buton odakta olsa bile, preventDefault), 1/2/3=+33/+100/+500, Z=geri al, O=odak modu, Enter=odaklanmış öğe (BUTTON doğal, div manuel); ok tuşları focusList gezinmesi (ask dahil, -1 güvenli); (3) **odak modu**: `body.focus-on` → c-body gizli, `#f-layer` (data-n=1, ✕ data-act=focus-off — delegation'da data-act ÖNCE ele alındı) + fs-num/fs-kalan/fs-ring render'da güncellenir; (4) `show()` ekran geçişinde otomatik odak (count→ct-tap, diğer→ilk öğe) — yoksa Enter çalışmıyordu (test yakaladı); (5) ask odaklanır: Vazgeç (.no), askHide ct-tap'a döner; (6) CSS: :focus-visible altın çerçeve, .c-focus, .c-keys klavye ipucu satırı, .f-layer stilleri.
- Test: /tmp/shot/kb.mjs **27/27 PASS**, JS hata0; apptest.mjs regresyon ✓ (8 ekran, taşma yok).
- Hatalar: delegation'da `if(!el)return` data-n'i erken kesiyordu → if(el) sarmalama; show() odaksız → Enter ölü; tespit: Enter→sayma FAIL.

## GERİ ALMA (17 Aralık 2026) — karışan sohbet
- Kullanıcı: "web önizleme + klavye" mesajını BAŞKA bir sohbetteki (oyun) için göndermiş, karıştı. İstek: uygulamaya zarar veren şeyler geri alınsın.
- **Analiz:** Son commit (8c93dc8) SADECE docs/ + CHAT dosyalarına dokunmuştu; `git diff v1.0.6..HEAD -- app/ .github/` BOŞ → APK/CI hiç etkilenmedi, zarar yok.
- **Geri alınan (yanlış sohbete ait):** docs klavye katmanı — keydown, focusify, show() otomatik odak, ask odakları, c-keys ipucu satırı, :focus-visible/c-keys stilleri (grep0 doğrulandı).
- **Korunan (bu projenin işi):** web'de odak modu (f-layer, ⛶ ODAK, data-act-first delegation, fs-* render) — uygulama v1.0.6'daki GERÇEK özellik, birebir kopya kuralı gereği; tıklama testi9/9 + apptest regresyon yeşil.

## Eksik günleri tek seferde tamamlama (v1.0.7)
- Tasarım onayı: giriş **A** (ana sayfa eksik kartı pill'i) + **onay → tamamla → GERİ AL** akışı; bugün hariç.
- Uygulama: `bulkTasks = (1 until selectedDay).flatMap(tasksForDay).filter(count<1000)` (içerik kapsamı); HomeScreen'e `onBulkComplete` + kart içinde `TÜMÜNÜ TAMAMLA` pill (missedTasks>0; child clickable, kart navigasyonu korunur); diyaloglar pendingRestore'dan önce: onay (snapshot = eski ZikirProgress listesi, yoksa count0 kaydı) → `lifecycleScope` ile dao.put(1000, now) ×N → `bulkDone=N` başarı diyaloğu → GERİ AL eski kayıtları put eder. `dao.observeAll().collect` sayesinde total/completedDays/missed/bedi/varis otomatik güncellenir; bitiş ekranı tetiklenmez (varis=bugün, kapsanmaz). v1.0.7/code8, balance444/444.
- Erişim doğrulaması: repo public ✓, Pages ✓, `arena-ai-coding-agent: all` ✓ (kullanıcı ayarı düzeltti).

## SONRAKİ ZİKİR butonu (v1.0.8)
- İstek: telafide bir zikri bitirince (count>=1000) diğerine geçiş butonu.
- `nextTask`: active kapsamı, `flat = (task.programDay..monthLength).flatMap(tasksForDay)` → current sonrası ilk `count<1000` görev. Buton `count>=1000 && nextTask!=null` iken ZİKİRİ TAMAMLA'nın altında (ActionGreen/Cream, "SONRAKİ ZİKİR →"): `active=nxt; count=o görevin mevcut sayısı; undo=emptyList()`. `confirmComplete/confirmReset` remember(task) ile otomatik sıfırlanır; focusMode da task değişince sıfırlanır. Odak moduna buton CONMADı (orada sadece✕ var — bilinçli). v1.0.8/code9, balance454/454.

## TAMAMLA → sonraki eksik zikir geçişi (v1.0.9)
- Şikâyet: eski zikirde ZİKİRİ TAMAMLA → ana sayfa/güncel gün; istenen: o zikirden SONRAKİ eksik zikrin ekranı.
- Ortak kural `nextAfter(cur)` (içerik kapsamı): `endDay = min(monthLength, realToday)`; flat = cur.programDay..endDay görevleri; cur sonrası ilk `count<1000`. **realToday** = `if (initialHijri.month==7) day.coerceIn(1,monthLength) else1` — zincir bugünü asla aşmaz (bugünün TAMAMLA'sı → active=null + bitiş kontrolü eskisi gibi).
- Kullanım: (a) ZİKİRİ TAMAMLA onayı: isFinished→showFinish; değilse nextAfter → active=nxt, count=nxt'ın kayıtlı sayısı, undo=[]; yoksa active=null. (b) SONRAKİ ZİKİR butonu da artık `nextAfter(task)` (eski: sınırsız next-incomplete → bugünü atlayabiliyordu, aynı hata sınıfı).
- v1.0.9/code10, balance459/459.

## Önizleme sitesine v1.0.7-9 güncellemeleri (18 Aralık 2026)
- İstek: siteye eksik güncellemeler eklensin. Kapsam: TÜMÜNÜ TAMAMLA + SONRAKİ ZİKİR + TAMAMLA zinciri → **30 günlük gerçek gün modeli** gerekti.
- Site modeli: `demo_days` JSON {gün: sayı} (legacy demo_count→days{1:v} göçü), `TODAY=5` ("5 Recep" metniyle tutarlı), `selected` gün (liste satırı `data-day` tıklaması → seç + ana sayfa, onSelect gibi); render: home-name/home-day/home-ring/istatistikler/eksik metni + pill gizleme, ct-day/ct-name/fs-name, ct-next gizleme; bump otomatik bitişi KALDIRDI (uygulamada yok); zincir: finish-ask → isFinished(29&30)→finish, else nextAfter(selected=min(30,TODAY)) → ekranda kal; bulk-ask:1..selected-1 eksikleri1000 + başarı diyaloğunda GERİ AL (ask()’e yes/no label parametresi eklendi).
- **Delege sırası kritik**: `data-theme → data-day → data-act → data-nav → wt-* → toggle → data-n/ct-tap` — pill data-nav'lı kartın içinde olduğundan data-act ÖNCE yoksa kart navigasyonu yutuyordu (test yakaladı).
- `#ask` modalı sc-count'tan **#app-level** taşındı (ana sayfadan bulk-ask açılsın diye), z-index200.
- titleCase Türkçe güvenli (İ→i haritası) — "Ya Rahi̇M" bug'ı düzeldi.
- HTML: home-name/home-day/ct-day/ct-name/fs-name kimlikleri, `#ct-next` butonu, `#bulk-pill`; CSS: .bulk-pill, button[hidden].
- Test: /tmp/shot/apptest.mjs yeniden yazıldı — **EXIT0**, zincir/bulk/undo/finish kalitesi dahil; quality: overflow0, broken0, JS0,8 ekran.

## Güncellenebilir "Son Sürüm" (latest) yayını
- İstek: APK'yı kendisi üstüne yükleyip güncelleyebilsin.
- release.yml: `workflow_dispatch` eklendi; versiyonlu adım `if: startsWith(github.ref,'refs/tags/v')`; yeni "Sync Son Surum" adımı HER koşulda: APK'ları sabit isimle (RecepAyiZikirleri.apk / -ozel.apk) `latest` release'ine `--clobber` yükler, yoksa `--target $GITHUB_SHA` ile oluşturur. Etiket `latest` v* deseni dışında → döngü yok.
- Sabit linkler: releases/download/latest/RecepAyiZikirleri.apk (+ -ozel). Kullanıcı Edit → sürükle-bırak ile değiştirebilir; her v* yayını da otomatik tazeler.

## APK'yı silmeden güncelleme — Issue akışı
- İstek: yeni APK yüklerken eskisini elle silmesin. GitHub arayüzünde in-place replace YOK (araştırma:2026'da hâlâ sil+yükle; API/CLI --clobber var).
- Çözüm `.github/workflows/apk-update.yml`: `issues:opened` → `if: OWNER && body'de user-attachments/assets` → markdown `[ad.apk](user-attachments URL)` eşleşmelerini indir (curl -sL), **PK (zip) magic doğrula**, adında "ozel" varsa `RecepAyiZikirleri-ozel.apk` değilse `RecepAyiZikirleri.apk` olarak ADLANDIR, `gh release upload latest --clobber`, issue'ya ✅ yorum + kapat. Eksik/bozuk dosyada açıklayıcı yorum. permissions contents+issues write; concurrency apk-guncelle.
- Bilgi: issue eki public repo'da auth'suz indirilebilir; başkasının açtığı konu OWNER olmayan association → işlenmez (güvenlik).

## Sabit debug imzası + bildirim günü düzeltmesi
- **Debug imzası:** `app/debug.p12` (PKCS12, alias androiddebugkey, şifre android, SHA1 9D:A1:D8:59:5B:37:CF:63:0F:CC:27:9C:49:9E:87:27:3D:81:85:24) repo'ya commit edildi; build.gradle.kts `signingConfigs.getByName("debug")` bunu kullanıyor → CI+yerel debug her zaman aynı parmak izi; release'siz ortamda release de bu imzayla imzalanır. Release anahtarı hâlâ CI sırrı. Güvenlik: public repoda debug anahtarı bilinçli (standart OSS uygulaması).
- **Bildirim dün hatası:** ZikirReminderReceiver `HijriDateProvider.today()` çağırıyordu (offset'siz) — ana ekran `today(hijriOffset)` kullanıyor. Düzeltme: `prefs.getInt("hijri_offset", 0)` geçiliyor (aynı `recep_settings`). isRajab de offset'li tarihten geliyor artık. MainActivity dokunulmadı (denge1847/1847 korunuyor — (459,459) metrik eski sayım).

## v1.0.10 — bildirim offset düzeltmesi
- Sürüm: versionCode 10→11, versionName 1.0.9→1.0.10 (app/build.gradle.kts).
- İçerik: NotificationScheduler hijri_offset fix + sabit debug imzası (önceki2 commit). Kullanıcı https .apk linki istedi → release çıkarıldı.

## 2026-12-15 — Bildirim günü ve 5 dakikalık saat kontrolleri
- Kullanıcı v1.0.10 sonrası günlük bildirimin hâlâ bir önceki günün zikrini gösterdiğini bildirdi; ayrıca manuel saat girişini koruyup 5'er dakikalık butonlarla ayarlama istedi.
- Kök neden: MainActivity tercih yoksa `hijri_offset=+1` varsayıyordu, NotificationScheduler ise `0` varsayıyordu. Önceki düzeltme offset okumasına rağmen bu varsayılan farkını gidermemişti.
- `HijriDateProvider.DEFAULT_OFFSET_DAYS=1` ortak varsayılan yapıldı; ana ekran, bildirim alıcısı, yedek dışa/içe aktarma ve geri yükleme aynı değeri kullanır. `today()` varsayılanı da ortak değere bağlandı.
- `ReminderTime` Android'den bağımsız saat doğrulama/5 dk ayarlama mantığı eklendi; `ReminderTimeTest` manuel geçerlilik, ±5 dk ve gece yarısı sınırı testlerini içerir.
- Ayarlar ekranındaki üç SS:DD alanı korundu; her alanda −5 dk/+5 dk butonları eklendi. Butonlar ilgili tercihi ve alarmı hemen günceller; manuel giriş için SAATLERİ KAYDET korunur.
- Cihaz testi kullanıcı tarafından yapılacak; CI test/derleme sonucu ayrıca doğrulanacak.
- İlk CI doğrulaması: run 52070957353 — unit tests, debug APK ve release APK success. Manuel kaydetme atomic doğrulamaya çevrildi ve sürüm v1.0.11/code 12 yapıldı; yeni CI ve etiket yayını takip edilecek.
- Son CI: run 52071562541 success (unit tests + debug/release APK). Yayın CI: run 52072053765 success.
- v1.0.11 tag 8e76233; release assets: standart SHA-256 2756bf3c084b65ed51725d52b070d245bd67aa941f0bae83ff79f7631c86404c, ozel SHA-256 6215fe852cf1d28b0dd0caa27abf7f779c250a312d6603c51f100f2ac2cc8184. `latest` assets aynı digest değerleriyle tazelendi.
- Kullanıcıya teslim edilecek linkler: releases/download/v1.0.11/RecepAyiZikirleri-v1.0.11.apk ve RecepAyiZikirleri-ozel-v1.0.11.apk; sabit latest linkleri de aynı dosyaları gösterir.
- Cihaz kontrolü: tercih yoksa ana ekran ve bildirim aynı Hicrî günü kullanmalı; üç saat alanında manuel SS:DD ve −5/+5 dk butonları denenmeli. Gerçek cihaz testi kullanıcıya aittir.

## Bildirim saati seçim arayüzü — manuel giriş kaldırıldı
- Kullanıcı manuel bildirim saati ayarını kaldırmayı, saate dokununca ekranda liste açılmasını ve ±5 yerine ±15 dk butonları istemedi.
- `ReminderTimeField`: OutlinedTextField ve SAATLERİ KAYDET kaldırıldı; saat değeri tıklanabilir düğme oldu. Tıklanınca 15 dakikalık aralıklarla scrollable AlertDialog listesi açılır, seçili saat işaretlenir ve liste seçili konuma kaydırılır.
- `ReminderTime.options`: 96 standart 15 dk seçeneği üretir; eski kaydı 15'e bölünmeyen saat korunup listeye eklenir. `STEP_MINUTES=15`; ±15 butonları ve gece yarısı dönüşü test edildi.
- Liste seçimi ve ±15 butonları ilgili tercihi hemen kaydeder, NotificationScheduler.scheduleAll çağrılır. Manuel SS:DD giriş callback'i ve toplu kaydet akışı kaldırıldı.
- Sürüm v1.0.12/code 13 yapıldı; CI ve cihaz kontrol listesi takip edilecek.
- v1.0.12 CI run 52073740608 success; release run 52074339447 success. Release/latest digestleri: standart 28d163068e5764324be7878eac9a2b85f733f8538e9a330b63d4abc8864c1cab, ozel b69fb5d03d9e729c7ed501ef4c3fc13ace230e992fc82791395baabc97157bea.
- Teslim linkleri: releases/download/v1.0.12/RecepAyiZikirleri-v1.0.12.apk ve RecepAyiZikirleri-ozel-v1.0.12.apk. Cihazda saat düğmesine dokununca listenin açılması, seçim ve ±15 dk kaydı kullanıcı tarafından doğrulanacak.

## Saat göstergesi çevresine artı/eksi + 1 dakikalık hassas seçim
- Kullanıcı ayrı ±15 buton satırını kaldırmayı, artı/eksinin saat göstergesinin soluna/sağına alınmasını ve 5/15 dk dışında dakika dakika hassas ayar istemedi. Tasarım ilk önce anlatıldı; kullanıcı en hassas/kolay çözümü seçti.
- Seçilen sistem: ortadaki saat göstergesine dokununca `AlertDialog` içinde yan yana **Saat (00–23)** ve **Dakika (00–59)** scrollable listeleri; seçilen değer üstte gösterilir, UYGULA ile kaydedilir, VAZGEÇ ile iptal edilir.
- Hızlı ayar için ayrı buton satırı kaldırıldı; `Icons.Filled.Remove` solda, `Icons.Filled.Add` sağda, ortada saat düğmesi. Her iki simge de 15 dk hızlı ayar yapar ve alarmı hemen yeniler.
- `ReminderTime.hourOptions/minuteOptions` eklendi; eski 15 dk seçenek listesi yerine tam dakika listeleri kullanılır. Testler 24 saat/60 dakika kapsamı, format ve 15 dk gece yarısı adımını doğrular.
- Sürüm v1.0.13/code 14 yapıldı; CI ve yayın sonrası APK linkleri verilecek.
- v1.0.13 CI run 52100819462 success; release run 52101424715 success. Release/latest digestleri: standart eedc8db197939582cc7b5fc0acdeeab80d18173efdfb430b8aa373842db99856, ozel a4deb7ea199560aed35d900258547e08d91faf2028848db4be8b9afba54990c5.
- APK linkleri: releases/download/v1.0.13/RecepAyiZikirleri-v1.0.13.apk ve RecepAyiZikirleri-ozel-v1.0.13.apk. Cihazda saat göstergesinin sol/sağ simgeleri ve saat+dakika listeli UYGULA/VAZGEÇ penceresi kullanıcı tarafından kontrol edilecek.
