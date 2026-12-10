# معدل التطبيق · App Modifier

تطبيق أندرويد مستقل ينسخ أي تطبيق مثبَّت على جهازك ويولّد منه نسخة جديدة باسم وحزمة وأيقونة خاصة بك،
مع شاشة بداية، وأكواد تفعيل، وإعلان/تنبيه يظهر في اللحظة التي تحددها.

A standalone Android app that clones any installed APK, renames it, re-signs it and wraps it with a
custom splash screen, activation codes and scheduled announcements.

- **الحزمة / Package:** `com.webtoapp.appmodifier`
- **الإصدار / Version:** 1.6.0 (`versionCode 7`)
- **أندرويد / Android:** 7.0 (API 24) وأحدث — target/compile SDK 36
- **الترخيص / License:** [MIT](LICENSE)

## ماذا يفعل التطبيق

| القسم | الوظيفة |
|---|---|
| اختيار التطبيق | يعرض التطبيقات المثبَّتة القابلة للنسخ (بدون حزم النظام) |
| الهوية | اسم جديد، اسم الحزمة، الإصدار، الأيقونة |
| شاشة البداية | صورة أو فيديو، المدة، الاتجاه، الصوت، تخطٍّ باللمس، إظهار العدّاد |
| التفعيل | أكواد محلية بصلاحية وتاريخ بدء وحد استخدامات، أو تحقّق بعيد موقّع (ECDSA P-256) |
| الإعلان | نافذة قابلة للتخصيص، معاينة حيّة، تكرار العرض وجدولة زمنية |
| التثبيت | تثبيت مباشر، أو إنشاء اختصار على الشاشة الرئيسية |

كل ما تعدّله في المحرّر يُصدَّر إلى ملف إعداد داخل النسخة المولّدة، ويقرأه منطق التشغيل هناك.

## البناء

```bash
export ANDROID_HOME=/path/to/android-sdk
./gradlew :app:testDebugUnitTest      # 124 اختبار وحدة
./gradlew :app:assembleRelease
```

توقيع النسخة (v1 + v2 مطلوبان لمثبِّتات المتاجر القديمة):

```bash
zipalign -f 4 app/build/outputs/apk/release/app-release-unsigned.apk aligned.apk
apksigner sign --ks your.jks --v1-signing-enabled true --v2-signing-enabled true \
  --out app-modifier.apk aligned.apk
```

مفتاح التوقيع غير مضمَّن في المستودع. أنشئ مفتاحك ومرّره عبر `--ks`.

## بنية المشروع

```text
app/            واجهة المحرّر (Compose) + منطق النسخ والتوقيع وإعادة كتابة البيان
clone-host/     الكود الذي يُحقن داخل النسخة المولّدة: النوافذ، الجدولة، التفعيل، السجل
```

## التنزيل

آخر نسخة موقّعة جاهزة للتثبيت من صفحة [الإصدارات](../../releases/latest).

## الترخيص

[MIT](LICENSE) — استخدمه وعدّله وأعد توزيعه مع الإبقاء على نص الترخيص.
