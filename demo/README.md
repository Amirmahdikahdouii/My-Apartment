<div dir="rtl" lang="fa">

# ویدیوی معرفی دستیار ساختمان

برای پیش‌نمایش، در پوشهٔ `demo` با Node.js نسخهٔ ۲۴ یا بالاتر این دستورها را اجرا کنید:

</div>

```sh
npm ci
npm run dev
```

<div dir="rtl" lang="fa">

در Remotion Studio، گزینهٔ `Channel` را برای ویدیوی عمودی با صدا یا `Preview` را برای نسخهٔ افقی بی‌صدا انتخاب کنید. زمان‌بندی صحنه‌ها و متن‌ها در [Composition.tsx](src/Composition.tsx) است. صفحه‌های بازسازی‌شده و داده‌های نمونه را در [Phone.tsx](src/Phone.tsx) و موسیقی و صدای لمس را در [score.mjs](score.mjs) تغییر دهید. پس از تغییر موسیقی، `node score.mjs` را اجرا کنید.

برای به‌روزرسانی [فایل‌های معرفی](../docs/media)، دستورها را به‌ترتیب اجرا کنید:

</div>

```sh
npm run lint
npx remotion render Channel ../docs/media/channel.mp4
npx remotion render Preview ../docs/media/preview.gif --every-nth-frame=3 --scale=0.625
npx remotion still Banner ../docs/media/banner.png
npx remotion still Gallery ../docs/media/gallery.png
```

<div dir="rtl" lang="fa">

## گرفتن تصویر از نسخهٔ اندروید

پس از [ساخت نسخهٔ آزمایشی](../README.md)، در پوشهٔ [Tinydroid](https://github.com/zhinea/tinydroid) دستور `./tinydroid --serve 8288 --adb --no-stats` را اجرا کنید. در یک پایانهٔ دیگر، از ریشهٔ مخزن:

</div>

```sh
adb connect localhost:5555
adb -s localhost:5555 install -r app/build/outputs/apk/debug/app-debug.apk
```

<div dir="rtl" lang="fa">

در [مرورگر](http://localhost:8288) برنامه را باز کنید، داده‌های نمونه را وارد کنید و از هر مرحله تصویر بگیرید. برای جایگزینی بازسازی با تصویر، فایل را در `public` بگذارید و در قاب گوشی با `Img` و `staticFile` نمایش دهید.

</div>
