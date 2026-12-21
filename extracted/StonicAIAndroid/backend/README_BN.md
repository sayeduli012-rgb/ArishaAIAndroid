# Stonic AI Backend

## চালানোর নিয়ম
1. Node.js 20+ ইনস্টল করো।
2. এই ফোল্ডারে টার্মিনাল খুলে `npm install` চালাও।
3. `.env.example` কপি করে `.env` বানাও।
4. `.env`-এ `OPENAI_API_KEY` বসাও। API key কখনো Android app, ZIP, GitHub বা কাউকে পাঠাবে না।
5. Environment variable লোড করে `npm start` চালাও (যেমন hosting provider-এর secret settings-এ key যোগ করো)।
6. HTTPS-সহ deploy করো; `/chat` endpoint Android app-এ `CHAT_ENDPOINT` হিসেবে বসাও।

## API
POST `/chat`
Body: `{"message":"হ্যালো"}`
Response: `{"reply":"হ্যালো! কীভাবে সাহায্য করতে পারি?"}`

এই starter-এ IP rate limit আছে, কিন্তু production-এর আগে user authentication, abuse monitoring, usage limits, privacy policy, logging hygiene এবং spending limits যোগ করো। API usage ChatGPT subscription থেকে আলাদা বিল হতে পারে।
