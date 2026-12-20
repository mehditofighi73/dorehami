# پاتوق | Patoogh

**پاتوق** یک مجموعهٔ بازی دورهمی ایرانی برای ۳ تا ۱۲ نفر است که با یک گوشی اجرا می‌شود؛ مناسب شب‌نشینی‌ها، جمع‌های خانوادگی و دوستانه.

> شب‌نشینیِ توی گوشی — شش بازی دورهمی ایرانی به‌همراه فال حافظ.

## قابلیت‌ها

- مجموعه‌ای از بازی‌های گروهی و مهمانی با محتوای فارسی
- فال حافظ
- رابط کاربری بومی با Kotlin و Jetpack Compose
- صدا، بازخورد لمسی و ذخیره‌سازی محلی
- قابلیت تولید محتوای کمکی با Firebase AI Logic (نیازمند پیکربندی Firebase و App Check)

## مشخصات فنی

| مورد | مقدار |
|---|---|
| Application ID | com.aistudio.patoogh.kzxqmp |
| Version | 1.0 (code 1) |
| Minimum Android | API 24 |
| Target Android | API 37 |
| زبان | Kotlin |
| UI | Jetpack Compose |
| Gradle | Wrapper همراه پروژه |

## اجرای محلی

1. پروژه را با Android Studio باز کنید.
2. از نصب JDK 21 و Android SDK 37 اطمینان حاصل کنید.
3. فایل app/google-services.json را از Firebase Console برای همین Android application اضافه کنید. این فایل عمداً در مخزن عمومی نگه‌داری نمی‌شود.
4. برای اجرای تست‌ها و ساخت نسخهٔ debug:

~~~bash
chmod +x gradlew
./gradlew testDebugUnitTest
./gradlew assembleDebug
~~~

برای قابلیت‌های Firebase AI Logic، پروژهٔ Firebase باید فعال باشد و تنظیمات App Check متناسب با برنامه در Firebase Console انجام شده باشد.

## ساخت نسخهٔ Release

نسخهٔ Release باید با کلید امضای ثابت پروژه ساخته شود. فایل keystore و رمزهای آن در مخزن عمومی قرار نمی‌گیرند.

GitHub Actions از این Repository Secrets استفاده می‌کند:

- ANDROID_KEYSTORE_BASE64
- KEYSTORE_PASSWORD
- KEY_PASSWORD
- GOOGLE_SERVICES_JSON_BASE64

پس از تنظیم Secrets، با push کردن یک tag مانند v1.0.0، workflow تست‌ها را اجرا می‌کند، APK امضاشدهٔ release می‌سازد و آن را در GitHub Releases بارگذاری می‌کند. اجرای دستی workflow نیز APK را به‌صورت artifact ارائه می‌کند.

## انتشارها

[مشاهدهٔ GitHub Releases](https://github.com/mehditofighi73/dorehami/releases)

## ساختار پروژه

- app/src/main/java/com/example/ — منطق برنامه، داده‌ها، صفحه‌ها و بازی‌ها
- app/src/main/res/ — منابع، فونت‌ها و آیکن‌ها
- gradle/ — نسخه‌بندی و Gradle Wrapper
- .github/workflows/ — خط لولهٔ ساخت و انتشار

## امنیت و حریم کلید

**هرگز** keystore، فایل .env یا app/google-services.json را commit نکنید. کلید امضای release باید در فضای امن نگه‌داری شود و تمام نسخه‌های آینده با همان کلید امضا شوند.

## مجوز

در حال حاضر فایل LICENSE در مخزن تعریف نشده است؛ انتشار عمومی مخزن به‌تنهایی به معنی اعطای مجوز بازاستفاده از کد نیست.
