<div dir="rtl">

# SitakoCrafts 🇮🇷

> سیستم کرفتینگ سفارشی زمان‌دار با دسته‌بندی منویی و ادیتور دستور ساخت درون‌گیم برای Paper 1.20.1

**نسخه:** `1.0.0` · **پلتفرم:** `Paper 1.20+` · **جاوا:** `17+` · **فایل‌های سورس:** `25 اصلی / 1 تست`

---

## نحوه کارکرد پلاگین

جایگزینی مدرن برای کرفتینگ با منوی دسته‌بندی‌شده (`/crafts`)، پشتیبانی از آیتم‌های کاستوم، صف ساخت زمان‌دار و تحویل آیتم آماده. ادمین‌ها می‌توانند بدون ویرایش دستی فایل‌ها، از طریق `/admincraft` دستور ساخت‌های جدید بسازند و ویرایش کنند.

## ویژگی‌های کلیدی

- منوی کرفتینگ دسته‌بندی‌شده با تایمر ساخت و صف تحویل.
- ابزار ادمین `/admincraft` برای ساخت و ویرایش بصری رسپی‌ها داخل بازی.
- پشتیبانی کامل از متادیتا، آیتم‌های اختصاصی و پرمیشن هر رسپی.

## دستورات (Commands)

| دستور | نحوه استفاده | توضیح |
| :--- | :--- | :--- |
| `/crafts` | `/craft [queue]` | Open the SitakoCrafts custom crafting category menu. |
| `/admincraft` | `/admincraft [reload|help|open]` | Manage SitakoCrafts categories and custom recipes. |

## دسترسی‌ها (Permissions)

| نود دسترسی | پیش‌فرض | توضیح |
| :--- | :---: | :--- |
| `sitakocrafts.use` | `true` | Allows players to open the custom crafting menu and craft items. |
| `sitakocrafts.admin` | `op` | Allows full administration of custom categories and recipes. |

## تنظیمات و پیش‌نیازها

- بخش‌های `config.yml`: `prefix`، `settings`، `messages`

## بیلد و نصب (Build & Install)

</div>

```bash
mvn clean package
```

<div dir="rtl">

1. فایل `.jar` ساخته‌شده را از پوشه `target/` به پوشه `plugins/` سرور خود منتقل کنید.
2. سرور را ری‌استارت کنید تا فایل‌های تنظیمات پیش‌فرض ساخته شوند.

---

ساخته‌شده با ❤️ توسط **saeed1234** 🇮🇷 — توسعه‌دهنده پلاگین‌های اختصاصی ماینکرفت (**TakoMC / Sitako**)

</div>
