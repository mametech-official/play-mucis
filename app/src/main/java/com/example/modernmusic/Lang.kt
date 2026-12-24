package com.example.modernmusic

import android.content.Context
import java.util.Locale

/** Dil: "" ise telefonun dili kullanılır. Anahtar olarak Türkçe metin kullanılır. */
object Lang {
    private var chosen = ""

    fun init(context: Context) {
        chosen = context.getSharedPreferences("language", Context.MODE_PRIVATE).getString("code", "").orEmpty()
    }

    fun set(context: Context, code: String) {
        chosen = code
        context.getSharedPreferences("language", Context.MODE_PRIVATE).edit().putString("code", code).apply()
    }

    val code: String
        get() = chosen.ifEmpty {
            when (Locale.getDefault().language) {
                "tr" -> "tr"
                "ar" -> "ar"
                "ku", "kmr" -> "ku"
                else -> "en"
            }
        }
}

private val words = hashMapOf(
    "Samanyolu" to arrayOf("Milky Way", "درب التبانة", "Rêya Kadizan"),
    "Bas patlaması" to arrayOf("Bass burst", "انفجار الباس", "Teqîna basê"),
    "Zaten favorilerde" to arrayOf("Already in favorites", "موجودة في المفضلة", "Jixwe di bijareyan de ye"),
    "Ses eşitleme" to arrayOf("Volume leveling", "موازنة الصوت", "Hevsengkirina deng"),
    "Arkaya üç kez vur, favorile" to arrayOf("Triple tap the back to favorite", "انقر ثلاث مرات خلف الهاتف للإضافة إلى المفضلة", "Sê caran li piştê bixe, bike bijare"),
    "Ters çevir, sustur" to arrayOf("Flip to mute", "اقلب الهاتف للإيقاف", "Berevajî bike, bêdeng bike"),
    "Cepte ekran kilidi" to arrayOf("Pocket screen lock", "قفل الشاشة في الجيب", "Kilîta ekranê di berîkê de"),
    "El salla, geç (telefon masadayken)" to arrayOf("Wave to skip (phone on table)", "لوّح بيدك للتخطي (الهاتف على الطاولة)", "Dest bihejîne, derbas bike (telefon li ser maseyê)"),
    "Boş yere basılı tut, yatır, sar" to arrayOf("Hold empty space and tilt to seek", "اضغط مطولاً على مكان فارغ وأمِل للتقديم", "Cihê vala bigire, xwar bike, pêş û paş ve bibe"),
    "Arkaya iki kez vur, favorile" to arrayOf("Double tap the back to favorite", "انقر مرتين خلف الهاتف للإضافة إلى المفضلة", "Du caran li piştê bixe, bike bijare"),
    "Kulağa götür, gizli dinle" to arrayOf("Raise to ear for private listening", "قرّبه من أذنك للاستماع بخصوصية", "Nêzî guh bike, bi dizî guhdarî bike"),
    "Yürüyünce sesi yükselt" to arrayOf("Raise volume while walking", "ارفع الصوت أثناء المشي", "Dema dimeşî dengê bilind bike"),
    "Sallayarak şarkı geç" to arrayOf("Shake to skip", "هزّ الهاتف لتخطي الأغنية", "Bihejîne, stranê derbas bike"),
    "Tamam" to arrayOf("OK", "حسناً", "Temam"),
    "Hareket kontrolleri" to arrayOf("Motion controls", "التحكم بالحركة", "Kontrolên tevgerê"),
    "Dil" to arrayOf("Language", "اللغة", "Ziman"),
    "Otomatik" to arrayOf("Automatic", "تلقائي", "Otomatîk"),
    "Süresiz %s" to arrayOf("Unlimited %s", "%s غير محدود", "%s bêdawî"),
    "%s: %s gün kaldı" to arrayOf("%s: %s days left", "%s: بقي %s يوم", "%s: %s roj man"),
    "%s gün kaldı" to arrayOf("%s days left", "بقي %s يوم", "%s roj man"),
    "Sınırsız / Ömür Boyu" to arrayOf("Unlimited / Lifetime", "غير محدود / مدى الحياة", "Bêsînor / Heta hetayê"),
    "Ambiyans ekranı" to arrayOf("Ambient screen", "شاشة الأجواء", "Ekrana ambiyansê"),
    "Araba modu" to arrayOf("Car mode", "وضع السيارة", "Moda erebeyê"),
    "Ekolayzır" to arrayOf("Equalizer", "معادل الصوت", "Ekolayzer"),
    "Uyku zamanlayıcısı" to arrayOf("Sleep timer", "مؤقت النوم", "Demjimêra xewê"),
    "Oynatıcı stilleri" to arrayOf("Player styles", "أنماط المشغل", "Şêwazên lêderê"),
    "İstatistikler" to arrayOf("Statistics", "الإحصائيات", "Statîstîk"),
    "İletişim: mametech.arge@gmail.com" to arrayOf("Contact: mametech.arge@gmail.com", "للتواصل: mametech.arge@gmail.com", "Têkilî: mametech.arge@gmail.com"),
    "Bilinmeyen albüm" to arrayOf("Unknown album", "ألبوم غير معروف", "Albûma nenas"),
    "Bilinmeyen sanatçı" to arrayOf("Unknown artist", "فنان غير معروف", "Hunermendê nenas"),
    "Bilinmeyen şarkı" to arrayOf("Unknown title", "أغنية غير معروفة", "Strana nenas"),
    "😴 Uyku Zamanlayıcısı" to arrayOf("😴 Sleep Timer", "😴 مؤقت النوم", "😴 Demjimêra xewê"),
    "Şarkı bitince" to arrayOf("When the song ends", "عند انتهاء الأغنية", "Dema stran biqede"),
    "Özel: %s dakika" to arrayOf("Custom: %s minutes", "مخصص: %s دقيقة", "Taybet: %s deqe"),
    "%s dakika sonra kapat" to arrayOf("Stop after %s minutes", "أوقف بعد %s دقيقة", "Piştî %s deqeyan bigire"),
    "🤖 Akıllı uyku (%s dk hareketsizlikte)" to arrayOf("🤖 Smart sleep (after %s min without motion)", "🤖 نوم ذكي (بعد %s دقيقة دون حركة)", "🤖 Xewa jîr (piştî %s deqe bêtevger)"),
    "Zamanlayıcıyı iptal et" to arrayOf("Cancel timer", "إلغاء المؤقت", "Demjimêrê betal bike"),
    "Işık parçacıkları" to arrayOf("Light particles", "جزيئات الضوء", "Perçeyên ronahiyê"),
    "Kar yağışı" to arrayOf("Snowfall", "تساقط الثلج", "Barîna berfê"),
    "Kuzey ışıkları" to arrayOf("Northern lights", "الشفق القطبي", "Ronahiyên bakur"),
    "Neon dalgalar" to arrayOf("Neon waves", "أمواج نيون", "Pêlên neon"),
    "Yıldızlı gece" to arrayOf("Starry night", "ليلة مرصعة بالنجوم", "Şeva bi stêrk"),
    "Ses halkaları" to arrayOf("Sound rings", "حلقات الصوت", "Xelekên deng"),
    "Kapalı" to arrayOf("Off", "إيقاف", "Girtî"),
    "Ambiyans değiştir" to arrayOf("Change ambience", "تغيير الأجواء", "Ambiyansê biguherîne"),
    "Favorilerden çıkar" to arrayOf("Remove from favorites", "إزالة من المفضلة", "Ji bijareyan derxe"),
    "Favorilere ekle" to arrayOf("Add to favorites", "إضافة إلى المفضلة", "Li bijareyan zêde bike"),
    "Sıradaki olarak çal" to arrayOf("Play next", "تشغيل تالياً", "Paşê lê bide"),
    "Çalma sırasından kaldır" to arrayOf("Remove from queue", "إزالة من قائمة التشغيل", "Ji rêzê derxe"),
    "Paylaş" to arrayOf("Share", "مشاركة", "Parve bike"),
    "Oynatma hızı" to arrayOf("Playback speed", "سرعة التشغيل", "Leza lêdanê"),
    "Ekolayzır için önce bir şarkı başlatın. Bazı cihazlar desteklemeyebilir." to arrayOf("Play a song first to use the equalizer. Some devices may not support it.", "شغّل أغنية أولاً لاستخدام المعادل. قد لا تدعمه بعض الأجهزة.", "Ji bo ekolayzerê pêşî stranekê lê bide. Dibe ku hin amûr piştgirî nekin."),
    "🚗 Araba Modu" to arrayOf("🚗 Car Mode", "🚗 وضع السيارة", "🚗 Moda erebeyê"),
    "Çıkış" to arrayOf("Exit", "خروج", "Derketin"),
    "Çalmıyor" to arrayOf("Not playing", "لا يوجد تشغيل", "Lê nade"),
    "Önceki" to arrayOf("Previous", "السابق", "Berê"),
    "Duraklat" to arrayOf("Pause", "إيقاف مؤقت", "Rawestîne"),
    "Çal" to arrayOf("Play", "تشغيل", "Lê bide"),
    "Karışık açık" to arrayOf("Shuffle on", "الخلط مفعّل", "Tevlihev vekirî"),
    "Karıştır" to arrayOf("Shuffle", "خلط", "Tevlihev bike"),
    "Çift dokun: Oynat/Duraklat  •  Kaydır: Şarkı değiştir" to arrayOf("Double tap: Play/Pause  •  Swipe: Change song", "نقرتان: تشغيل/إيقاف  •  اسحب: تغيير الأغنية", "Du caran bixe: Lêdan/Rawestandin  •  Bikişîne: Stranê biguherîne"),
    "Aylık Lisans" to arrayOf("Monthly License", "ترخيص شهري", "Lîsansa mehane"),
    "Yıllık Lisans" to arrayOf("Yearly License", "ترخيص سنوي", "Lîsansa salane"),
    "Ömür Boyu Lisans" to arrayOf("Lifetime License", "ترخيص مدى الحياة", "Lîsansa heta hetayê"),
    "Geçersiz Lisans Anahtarı. (Sadece bu cihaza özel üretilmiş anahtarlar kabul edilir)" to arrayOf("Invalid license key. (Only keys generated for this device are accepted)", "مفتاح ترخيص غير صالح. (تُقبل فقط المفاتيح المخصصة لهذا الجهاز)", "Mifteya lîsansê nederbasdar e. (Tenê mifteyên ji bo vê amûrê têne qebûlkirin)"),
    "Bu ürün anahtarı daha önce kullanılmış." to arrayOf("This product key has already been used.", "تم استخدام هذا المفتاح من قبل.", "Ev mifte berê hatiye bikaranîn."),
    "Başarıyla Aktive Edildi!" to arrayOf("Activated successfully!", "تم التفعيل بنجاح!", "Bi serkeftî hat çalakkirin!"),
    "Cihaz ID" to arrayOf("Device ID", "معرّف الجهاز", "Nasnameya amûrê"),
    "Cihaz ID kopyalandı" to arrayOf("Device ID copied", "تم نسخ معرّف الجهاز", "Nasnameya amûrê hat kopîkirin"),
    "Cihaz ID gönder" to arrayOf("Send device ID", "إرسال معرّف الجهاز", "Nasnameya amûrê bişîne"),
    "Bu uygulamayı kullanmak için\nbir aktivasyon kodu gereklidir." to arrayOf("An activation code is required\nto use this app.", "يلزم رمز تفعيل\nلاستخدام هذا التطبيق.", "Ji bo bikaranîna vê sepanê\nkodeke çalakkirinê pêwîst e."),
    "📱 Cihaz ID (Lisans Almak İçin)" to arrayOf("📱 Device ID (to get a license)", "📱 معرّف الجهاز (للحصول على ترخيص)", "📱 Nasnameya amûrê (ji bo lîsansê)"),
    "Kopyala" to arrayOf("Copy", "نسخ", "Kopî bike"),
    "Gönder" to arrayOf("Send", "إرسال", "Bişîne"),
    "Yapıştır" to arrayOf("Paste", "لصق", "Pê ve bike"),
    "Aktivasyon Kodunu Girin..." to arrayOf("Enter activation code...", "أدخل رمز التفعيل...", "Koda çalakkirinê binivîse..."),
    "Etkinleştir" to arrayOf("Activate", "تفعيل", "Çalak bike"),
    "Müzik seçilmedi" to arrayOf("No song selected", "لم يتم اختيار أغنية", "Tu stran nehatiye hilbijartin"),
    "Oynat veya duraklat" to arrayOf("Play or pause", "تشغيل أو إيقاف", "Lê bide an rawestîne"),
    "Şarkılar" to arrayOf("Songs", "الأغاني", "Stran"),
    "Sanatçılar" to arrayOf("Artists", "الفنانون", "Hunermend"),
    "Albümler" to arrayOf("Albums", "الألبومات", "Albûm"),
    "En son" to arrayOf("Recent", "الأحدث", "Yên dawî"),
    "Favoriler" to arrayOf("Favorites", "المفضلة", "Bijare"),
    "Müzik ara..." to arrayOf("Search music...", "ابحث عن موسيقى...", "Li muzîkê bigere..."),
    "Kütüphanen" to arrayOf("Your library", "مكتبتك", "Pirtûkxaneya te"),
    "%s Şarkı • %s Favori" to arrayOf("%s Songs • %s Favorites", "%s أغنية • %s مفضلة", "%s Stran • %s Bijare"),
    "%s parça" to arrayOf("%s tracks", "%s مقطع", "%s stran"),
    "Karışık çal" to arrayOf("Shuffle play", "تشغيل عشوائي", "Tevlihev lê bide"),
    "Şarkı bulunamadı" to arrayOf("No songs found", "لم يتم العثور على أغانٍ", "Tu stran nehat dîtin"),
    "Şarkıyı paylaş" to arrayOf("Share song", "مشاركة الأغنية", "Stranê parve bike"),
    "Tema Seçin" to arrayOf("Choose a theme", "اختر السمة", "Temayekê hilbijêre"),
    "Kapat" to arrayOf("Close", "إغلاق", "Bigire"),
    "🌙 Ambiyans Ekranı" to arrayOf("🌙 Ambient Screen", "🌙 شاشة الأجواء", "🌙 Ekrana ambiyansê"),
    "Henüz şarkı dinlenmedi" to arrayOf("No songs played yet", "لم تستمع إلى أي أغنية بعد", "Hê tu stran nehatiye guhdarîkirin"),
    "📊 İstatistikler" to arrayOf("📊 Statistics", "📊 الإحصائيات", "📊 Statîstîk"),
    "🎵 Toplam" to arrayOf("🎵 Total", "🎵 المجموع", "🎵 Tevahî"),
    "%s Dakika" to arrayOf("%s Minutes", "%s دقيقة", "%s Deqe"),
    "müzik dinlediniz" to arrayOf("of music listened", "استمعت إلى الموسيقى", "te muzîk guhdarî kir"),
    "🏆 En Çok Çalınanlar" to arrayOf("🏆 Most Played", "🏆 الأكثر تشغيلاً", "🏆 Yên herî zêde hatine lêdan"),
    "%s dk" to arrayOf("%s min", "%s د", "%s deqe"),
    "Premium Lisans" to arrayOf("Premium License", "ترخيص بريميوم", "Lîsansa Premium"),
    "Cihaz ID: %s" to arrayOf("Device ID: %s", "معرّف الجهاز: %s", "Nasnameya amûrê: %s"),
    "Uygulanan" to arrayOf("Applied", "مطبّق", "Çalak"),
    "Çıkmak için tekrar basın" to arrayOf("Press again to exit", "اضغط مرة أخرى للخروج", "Ji bo derketinê dîsa pê bike"),
    "Müzik İzni Gerekiyor" to arrayOf("Music permission needed", "مطلوب إذن الموسيقى", "Destûra muzîkê pêwîst e"),
    "Telefonunuzdaki şarkıları listelemek için müzik erişim iznine ihtiyacımız var." to arrayOf("We need music access to list the songs on your phone.", "نحتاج إلى إذن الوصول للموسيقى لعرض الأغاني في هاتفك.", "Ji bo rêzkirina stranên li telefona te, destûra gihîştina muzîkê lazim e."),
    "İzin Ver ve Başla" to arrayOf("Allow and start", "السماح والبدء", "Destûr bide û dest pê bike"),
    "Uyku algılandı, müzik duraklatıldı." to arrayOf("Sleep detected, music paused.", "تم رصد النوم، وتم إيقاف الموسيقى.", "Xew hat dîtin, muzîk hat rawestandin."),
    "Tarih" to arrayOf("Date", "التاريخ", "Dîrok"),
    "Süre" to arrayOf("Duration", "المدة", "Dem"),
    "Sanatçı A-Z" to arrayOf("Artist A-Z", "الفنان أ-ي", "Hunermend A-Z"),
    "Albüm" to arrayOf("Album", "الألبوم", "Albûm"),
    "Dinlenme Sayısı" to arrayOf("Play count", "عدد مرات التشغيل", "Hejmara lêdanê"),
    "İsim A-Z" to arrayOf("Name A-Z", "الاسم أ-ي", "Nav A-Z"),
    "Sıradaki olarak eklendi" to arrayOf("Added to play next", "أُضيفت لتُشغّل تالياً", "Wek ya paşîn hat zêdekirin"),
    "Çalma sırasından kaldırıldı" to arrayOf("Removed from queue", "أُزيلت من قائمة التشغيل", "Ji rêzê hat derxistin"),
    "Favorilere eklendi" to arrayOf("Added to favorites", "أُضيفت إلى المفضلة", "Li bijareyan hat zêdekirin"),
    "Favorilerden çıkarıldı" to arrayOf("Removed from favorites", "أُزيلت من المفضلة", "Ji bijareyan hat derxistin"),
    "Müzik çalınmıyor" to arrayOf("No music playing", "لا توجد موسيقى قيد التشغيل", "Muzîk lê nade"),
    "Buzul Beyazı" to arrayOf("Glacier White", "الأبيض الجليدي", "Spîya qeşayê"),
    "Pastel Mor" to arrayOf("Pastel Purple", "بنفسجي هادئ", "Mora vekirî"),
    "Varsayılan" to arrayOf("Default", "افتراضي", "Standard"),
    "Modern vinil" to arrayOf("Modern vinyl", "أسطوانة حديثة", "Plaqa nûjen"),
    "Klasik vinil" to arrayOf("Classic vinyl", "أسطوانة كلاسيكية", "Plaqa klasîk"),
    "Caz" to arrayOf("Jazz", "جاز", "Caz"),
    "Klasik" to arrayOf("Classical", "كلاسيك", "Klasîk"),
    "Dans" to arrayOf("Dance", "رقص", "Dans"),
    "Vokal" to arrayOf("Vocal", "غناء", "Vokal"),
    "Normal" to arrayOf("Normal", "عادي", "Asayî")
)

fun tr(text: String, vararg args: Any?): String {
    val index = when (Lang.code) { "en" -> 0; "ar" -> 1; "ku" -> 2; else -> -1 }
    val result = if (index < 0) text else words[text]?.get(index) ?: text
    return if (args.isEmpty()) result else String.format(result, *args)
}
