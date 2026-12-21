import express from "express";
import helmet from "helmet";
import rateLimit from "express-rate-limit";
import OpenAI from "openai";

const app = express();
app.use(helmet());
app.use(express.json({ limit: "16kb" }));
app.use(rateLimit({ windowMs: 60_000, limit: 20, standardHeaders: true, legacyHeaders: false }));

if (!process.env.OPENAI_API_KEY) {
  console.error("Missing OPENAI_API_KEY environment variable.");
  process.exit(1);
}

const openai = new OpenAI({ apiKey: process.env.OPENAI_API_KEY });

app.get("/health", (_req, res) => res.json({ ok: true }));

app.post("/chat", async (req, res) => {
  try {
    const message = typeof req.body?.message === "string" ? req.body.message.trim() : "";
    if (!message || message.length > 4000) {
      return res.status(400).json({ error: "message is required (max 4000 characters)" });
    }

    const response = await openai.responses.create({
      model: process.env.OPENAI_MODEL || "gpt-6.3-astra",
      instructions: "তুমি Stonic AI, একজন বন্ধুসুলভ বাংলা AI সহকারী। ব্যবহারকারী যে ভাষায় কথা বলে সেই ভাষায় উত্তর দাও; বাংলা হলে স্বাভাবিক, পরিষ্কার বাংলায় উত্তর দাও। সংক্ষিপ্ত ও সহায়ক হও।",
      input: message
    });

    return res.json({ reply: response.output_text || "দুঃখিত, এবার উত্তর তৈরি করতে পারিনি।" });
  } catch (error) {
    console.error("OpenAI request failed:", error?.status || error?.message || "unknown error");
    return res.status(502).json({ error: "AI service temporarily unavailable" });
  }
});

const port = Number(process.env.PORT || 3000);
app.listen(port, "0.0.0.0", () => console.log(`Stonic AI backend listening on ${port}`));
