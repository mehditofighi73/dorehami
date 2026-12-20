# دورهمی | پاتوق

**پاتوق** یک مجموعه بازی دورهمی فارسی برای ۳ تا ۱۲ نفر است که با یک گوشی اجرا می‌شود. رابط کاربری فارسی و راست‌چین است و پروژه با Kotlin، Jetpack Compose و Material 3 توسعه داده شده است.

## امکانات

- شش بازی دورهمی ایرانی به‌همراه فال حافظ
- مدیریت بازیکنان و امتیازها
- چرخ جریمه و تعامل‌های گروهی
- تم، صدا و بازخورد لرزشی
- قابلیت‌های هوش مصنوعی مبتنی بر Firebase AI Logic در بازی‌های پشتیبانی‌شده

## دریافت

- [صفحهٔ انتشار نسخه‌ها و فایل‌ها](https://github.com/mehditofighi73/dorehami/releases)
- [آرشیو سورس نسخهٔ 1.0.0](https://github.com/mehditofighi73/dorehami/releases/download/v1.0.0/patoogh-source.zip)

فایل‌های پروژه در ریشهٔ همین مخزن قرار دارند.

## ساخت از سورس

پیش‌نیازها: Android Studio، JDK 21 و Android SDK 37 (Android 17 Preview).

```bash
./gradlew testDebugUnitTest assembleDebug
```

برای ساخت APK انتشار با امضای اختصاصی، باید یک keystore پایدار با alias برابر `upload` و متغیرهای `KEYSTORE_PATH`، `STORE_PASSWORD` و `KEY_PASSWORD` فراهم شود و فایل keystore به‌صورت خصوصی نگهداری شود.

Workflow موجود در GitHub Actions یک APK قابل نصب از نوع **Debug** می‌سازد و آن را به Release نسخهٔ `v1.0.0` اضافه می‌کند. این APK با کلید Debug موقت CI امضا می‌شود و برای تست است؛ امضای انتشار پایدار و مناسب به‌روزرسانی‌های آینده هنوز پیکربندی نشده است.

## مشخصات برنامه

- نام نمایشی برنامه: پاتوق
- Application ID: `com.aistudio.patoogh.kzxqmp`
- Version name: `1.0`
- Version code: `1`
- پلتفرم: Android
