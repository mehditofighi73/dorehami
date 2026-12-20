# دورهمی | پاتوق

**پاتوق** یک مجموعه بازی دورهمی فارسی برای ۳ تا ۱۲ نفر است که با یک گوشی اجرا می‌شود. رابط کاربری فارسی و راست‌چین است و پروژه با Kotlin، Jetpack Compose و Material 3 توسعه داده شده است.

## امکانات این نسخه

- شش بازی دورهمی ایرانی به‌همراه فال حافظ
- مدیریت بازیکنان و امتیازها
- چرخ جریمه و تعامل‌های گروهی
- تم، صدا و بازخورد لرزشی
- قابلیت‌های هوش مصنوعی مبتنی بر Firebase AI Logic در بازی‌های پشتیبانی‌شده

## دریافت

آرشیو سورس و APK انتشار در صفحهٔ [GitHub Releases](https://github.com/mehditofighi73/dorehami/releases/latest) قرار می‌گیرند.

## ساخت از سورس

پیش‌نیازها: Android Studio، JDK 21 و Android SDK 37.

```bash
./gradlew testDebugUnitTest assembleDebug
```

برای ساخت APK انتشار امضاشده، فایل keystore با alias برابر `upload` و متغیرهای `KEYSTORE_PATH`، `STORE_PASSWORD` و `KEY_PASSWORD` لازم‌اند:

```bash
./gradlew testDebugUnitTest assembleRelease
```

Workflow انتشار در GitHub Actions با استفاده از Secrets امضای APK را انجام می‌دهد. کلید خصوصی و رمز آن نباید در Git یا فایل‌های عمومی قرار گیرند.

## مشخصات برنامه

- نام نمایشی برنامه: پاتوق
- Application ID: `com.aistudio.patoogh.kzxqmp`
- Version name: `1.0`
- Version code: `1`
- پلتفرم: Android
