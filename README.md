# دليل جروبات واتساب — تطبيق أندرويد

تطبيق أندرويد (Java + AndroidX) لدليل جروبات واتساب العامة: أقسام، بحث، صفحة جروب،
إضافة جروب بمراجعة، ورقم هاتف على الحساب.

## البنية

- `app/src/main/assets/catalog.json` — نسخة البداية من الكتالوج (بتتحدث من الشبكة عند التشغيل)
- `app/src/main/java/com/bapps/wagroups/data/` — الكتالوج، التخزين المحلي، عميل التحقق
- `app/src/main/java/com/bapps/wagroups/` — الشاشات
- الكتالوج الحيّ والكراولر: https://github.com/bodaking20/wa-groups-data

## إعدادات مهمة في `app/build.gradle`

| الحقل | معناه |
|---|---|
| `CATALOG_URL` | مكان `catalog.json` اللي التطبيق بيقرأه |
| `OTP_BASE_URL` | خدمة تحقق الرقم. فاضي = رقم من غير كود (الحساب «غير موثّق») |
| `ADMIN_WHATSAPP` | رقم الإدارة اللي بيوصل عليه طلبات إضافة الجروبات والبلاغات |
| `ADMOB_INTERSTITIAL_ID` | فاضي = شاشة إعلان داخلية قبل الدخول للجروب |

## التحقق بالرسائل (OTP)

الشاشة كاملة وجاهزة. اللي ناقص هو مزوّد رسائل. لما يتوفر، الخدمة بسيطة:

```
POST {OTP_BASE_URL}/otp/request   {"phone":"+2010..."}          -> {"ok":true}
POST {OTP_BASE_URL}/otp/verify    {"phone":"+2010...","code":"123456"} -> {"ok":true}
```

بعد ما تحط `OTP_BASE_URL`، التحقق بيتفعّل من غير أي تغيير في الشاشات.
Firebase Phone Auth مش مستخدم لأن المشروع على خطة مجانية وPhone Auth بيحتاج تفعيل فاتورة.

## البناء

```bash
gradle assembleDebug     # APK للتجربة
gradle assembleRelease   # APK موقّع (محتاج keystore.properties)
```
