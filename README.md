# دستیار یار (دستیار صوتی آفلاین سالمندان برای اندروید)

این پروژه یک اسکلت آماده برای اندروید (Kotlin + Jetpack Compose) است که به‌عنوان **دستیار پیش‌فرض سیستم (`VoiceInteractionService`)** ثبت می‌شود تا سالمند با نگه داشتن دکمه Home یا Power و گفتن نام برنامه، بدون نیاز به اینترنت آن برنامه را باز کند.

## راه‌اندازی سریع

1. **دانلود مدل صوتی آفلاین فارسی (Vosk):**
   - مدل سبک فارسی (`vosk-model-small-fa-0.42` یا جدیدتر) را از سایت رسمی Vosk دانلود کنید:
     `https://alphacephei.com/vosk/models`
   - فایل فشرده را باز کرده و محتویات داخل پوشه مدل (`am`, `conf`, `graph`, `ivector`, ...) را در مسیر زیر قرار دهید:
     `app/src/main/assets/model-fa/`
   - نکته: پوشه `model-fa` باید مستقیماً شامل پوشه‌های `am` و `conf` باشد، نه یک زیرپوشه اضافه. همچنین در `app/src/main/assets/model-fa/uuid` (در صورت نیاز Vosk) یا ساختار استاندارد مدل Vosk باشد.

2. **باز کردن در Android Studio:**
   - پوشه `YarAssistant` را در Android Studio باز کنید و Sync Gradle را بزنید.
   - روی یک گوشی اندرویدی واقعی نصب و اجرا کنید (تست میکروفون روی گوشی واقعی بسیار دقیق‌تر از شبیه‌ساز است).

3. **تنظیم به‌عنوان دستیار پیش‌فرض (نقطه ورود شماره ۲):**
   - داخل اپ روی دکمه **«تنظیم دستیار پیش‌فرض»** بزنید (یا به `Settings > Apps > Default apps > Digital assistant app` بروید) و **دستیار یار** را انتخاب کنید.
   - از این به بعد با نگه داشتن دکمه هوم یا پاور، دستیار بلافاصله باز شده و گوش می‌دهد.

## ساختار فایل‌های کلیدی

- `app/src/main/java/ir/yar/assistant/assistant/YarVoiceInteractionService.kt` و `YarVoiceInteractionSessionService.kt`: نقطه ورود دستیار پیش‌فرض اندروید.
- `app/src/main/java/ir/yar/assistant/apps/AppRepository.kt`: خواندن اپ‌های نصب‌شده، دیکشنری نام‌های محاوره‌ای و ذخیره نام‌های سفارشی خانواده.
- `app/src/main/java/ir/yar/assistant/matcher/PersianTextNormalizer.kt`: یکسان‌سازی حروف فارسی/عربی و حذف کلمات اضافه («باز کن»، «برو تو»، «برنامه» و...).
- `app/src/main/java/ir/yar/assistant/matcher/FuzzyAppMatcher.kt`: تطبیق هوشمند و فازی بین جمله گفته‌شده و نام اپ‌ها.
- `app/src/main/java/ir/yar/assistant/speech/VoskSpeechEngine.kt`: موتور تشخیص گفتار آفلاین فارسی.
- `app/src/main/java/ir/yar/assistant/ui/AssistantActivity.kt` و `AssistantScreen.kt`: رابط کاربری درشت، پرکنتراست و بخش «نام‌های سفارشی» برای خانواده.
