
import express from "express";
import helmet from "helmet";
import rateLimit from "express-rate-limit";

const app = express();

app.set("trust proxy", 1);
app.use(helmet());
app.use(express.json({ limit: "16kb" }));

app.use(rateLimit({
  windowMs: 60_000,
  limit: 20,
  standardHeaders: true,
  legacyHeaders: false
}));

app.get("/health", (_req, res) => {
  res.json({ ok: true });
});

app.post("/chat", async (req, res) => {
  try {
    const apiKey = process.env.GEMINI_API_KEY;

    if (!apiKey) {
      console.error("Missing GEMINI_API_KEY");
      return res.status(500).json({
        error: "Gemini API key is missing"
      });
    }

    const message =
      typeof req.body?.message === "string"
        ? req.body.message.trim()
        : "";

    if (!message || message.length > 4000) {
      return res.status(400).json({
        error: "Message is required"
      });
    }

    const model =
      process.env.GEMINI_MODEL || "gemini-3.8-flash";

    const response = await fetch(
      `https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent`,
      {
        method: "POST",
        headers: {
          "Content-Type": "application/json",
          "x-goog-api-key": apiKey
        },
        body: JSON.stringify({
          systemInstruction: {
            parts: [{
              text: "তুমি Arisha AI, একজন বন্ধুসুলভ বাংলা AI সহকারী। ব্যবহারকারীর ভাষায় উত্তর দাও। বাংলা হলে স্বাভাবিক ও পরিষ্কার বাংলায় উত্তর দাও।"
            }]
          },
          contents: [{
            role: "user",
            parts: [{ text: message }]
          }]
        })
      }
    );

    const data = await response.json();

    if (!response.ok) {
      console.error("Gemini API failed:", response.status, data.error?.message);
      return res.status(502).json({
        error: "Gemini service temporarily unavailable"
      });
    }

    const reply =
      data.candidates?.[0]?.content?.parts
        ?.map(part => part.text || "")
        .join("")
        .trim();

    return res.json({
      reply: reply || "দুঃখিত, উত্তর তৈরি করতে পারিনি।"
    });

  } catch (error) {
    console.error("Gemini request failed:", error.message);

    return res.status(502).json({
      error: "AI service temporarily unavailable"
    });
  }
});

const port = Number(process.env.PORT || 3000);

app.listen(port, "0.0.0.0", () => {
  console.log(`Arisha AI backend listening on ${port}`);
});
