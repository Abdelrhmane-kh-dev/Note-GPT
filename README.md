# الراوي — مشروع أندرويد (Factory v2.1)

تطبيق قراءة عربي RTL، واجهة كريمي + طيني `#A9502A` + فحمي. كل النصوص عربية، والأرقام لاتينية (0-9).

## إزاي تبني
```
# محتاج JDK 17+ (اتبنى بـ JDK 21) و Android SDK (compileSdk 37، build-tools 36.0.0)
export JAVA_HOME=/path/to/jdk21
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:assembleDebug        # APK للتجربة
./gradlew :app:assembleRelease      # محتاج keystore (شوف تحت)
```
- Gradle: 9.9.4 (wrapper موجود)
- AGP: 9.5.3
- Kotlin JVM target: 17
- minSdk 26 / targetSdk 37 / applicationId `com.rawi.app`

### التوقيع (release)
`app/build.gradle.kts` بيقرا من متغيرات بيئة أو من `keystore.properties` (مش موجود في الـzip):
```
KEYSTORE_PATH=/path/release.p12
KEYSTORE_PASSWORD=...
KEY_PASSWORD=...
```
للتجربة السريعة: `assembleDebug` بيكفي، وبيتثبت جنب أي نسخة تانية لو الـapplicationId مختلف.

### اللقطات (screenshots)
```
./gradlew :core:ui:testDebugUnitTest --tests "*ScreensScreenshotTest*" -Proborazzi.test.record=true
```
بتكتب اللقطات في `core/ui/src/test/snapshots/`. (اللقطات نفسها مش مرفقة في الـzip لتقليل الحجم.)

## اللي خلص
- الترحيب (٣ شرائح، حركة لوب على الصور)، الملف الشخصي، المكتبة (رفوف خشب، ٣ أغلفة في الصف، تاب أقرؤها/مفضلة/خلصتها)، كتب جاهزة، استيراد كتاب من ملف، صفحة الكتاب، اقتباساتي، الإعدادات.
- المشغل الصغير ملزوق فوق شريط التنقل كسطح واحد.
- القارئ على شجرة الزراير: تشغيل/إيقاف من حالة المتحكم، شريط تقدم بيتسحب وينقل الصفحة، شيت السرعة (80/100/125/150/200%)، شيت مؤقت النوم (15/30/45/60/إلغاء)، قائمة الفصول، مستوى الصوت كشريط باين، ضغطة طويلة على أي سطر → «تحديد» فيه ٣ ألوان تظليل (بتتلوّن على الصفحة) + اقتباس + نسخ + مشاركة، شريط لعرض السطر والمسافات، حجم الخط، الشمك، وضع التركيز بقفل صغير، تبديل خط القراءة (أميري / IBM Plex Sans Arabic).
- الأداء: أغلفة الكتب بتتفك على خيط الخلفية بمقاس الكارت وبتتكاش (مش full-res على الـmain thread).

## اللي ناقص من شجرة الزراير
1. **العلامة**: علامة مرجع (تحفظ موضع في الكتاب + قائمة علامات + الرجوع لها). مش متعمولة لسه.
2. **خيارات المزامنة**: تظليل السطر اللي بيتقرأ صوتيًا وهو شغال. مش متعمولة لسه.
3. **±10 ثواني**: متشالة بأمر مان.
4. الفيديوهات/اللقطات النهائية للتسليم.

## هيكل المشروع
```
app/                     تطبيق أندرويد (نقطة الدخول)
core/ui/                 كل الواجهات: screens/, components/, theme/, books/, data/, audio/, icons/
core/ui/src/main/res/    الخطوط (Amiri, IBM Plex Sans Arabic, Cairo, Aref Ruqaa) والصور والأيقونات (Fluent)
core/ui/src/main/assets/ أنيميشن اللوتي
core/ui/src/test/        لقطات Roborazzi + اختبارات التدفق
```
