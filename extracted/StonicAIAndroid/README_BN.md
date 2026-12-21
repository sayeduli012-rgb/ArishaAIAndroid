# Stonic AI Android — প্রাথমিক প্রজেক্ট

এটি একটি Android Studio starter project। এতে আছে:
- Jetpack Compose-এ বাংলা চ্যাট UI
- Android Speech Recognizer দিয়ে ভয়েস ইনপুট
- Android Text-to-Speech দিয়ে বাংলা উত্তর পড়ে শোনানো
- নিরাপদ backend-এর সঙ্গে অনলাইন AI সংযোগের জায়গা

## গুরুত্বপূর্ণ সীমাবদ্ধতা
এটি এখনো সম্পূর্ণ APK নয় এবং 3D মডেলটি placeholder। AI backend URL সেট না করা পর্যন্ত আসল AI উত্তর আসবে না। এই পরিবেশে Android SDK/Gradle build tool নেই, তাই এখানে APK compile করা সম্ভব হয়নি।

## Android Studio-তে চালানো
1. ZIP extract করো।
2. Android Studio-তে `StonicAIAndroid` ফোল্ডার Open করো।
3. Gradle sync শেষ হতে দাও।
4. `app/src/main/java/com/example/stonicai/MainActivity.kt`-এ `CHAT_ENDPOINT`-কে তোমার HTTPS backend URL দিয়ে বদলাও।
5. Android ফোন USB debugging দিয়ে যুক্ত করে Run করো।

## Backend API contract
অ্যাপ `POST /chat`-এ JSON পাঠায়:
`{"message":"তোমার প্রশ্ন"}`

সার্ভার JSON ফেরত দেবে:
`{"reply":"AI-এর উত্তর"}`

AI provider-এর secret key শুধু backend-এ রাখবে; APK-তে নয়। Backend-এ authentication, rate limiting এবং user privacy controls যোগ করা উচিত।

## পরবর্তী ধাপ
- নিরাপদ backend ও AI provider যুক্ত করা
- আসল 3D character model (GLB/GLTF) ও animation যুক্ত করা
- mic permission UX, settings, error handling
- signed release APK তৈরি ও পরীক্ষা

## OpenAI backend
`backend/` ফোল্ডারে Node.js + OpenAI Responses API-এর starter server আছে। সেটআপের বিস্তারিত `backend/README_BN.md`-এ। API key শুধু server-এর secret environment variable-এ রাখবে।
