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
