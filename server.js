import express from "express";
import { GoogleGenAI } from "@google/genai";

const app = express();
app.use(express.json({ limit: "32kb" }));
const ai = new GoogleGenAI({ apiKey: process.env.GEMINI_API_KEY });

// Demo in-memory quota store. Replace with a persistent database and authenticated user IDs.
const usage = new Map();
const FREE_DAILY_LIMIT = 20;
const MODEL = process.env.GEMINI_MODEL || "gemini-2.0-flash";

app.get("/health", (_req, res) => res.json({ ok: true }));

app.post("/chat", async (req, res) => {
  try {
    const { userId, characterName, characterPersonality, messages } = req.body ?? {};
    if (!userId || !characterName || !Array.isArray(messages) || messages.length === 0) {
      return res.status(400).json({ error: "userId, characterName and messages are required" });
    }
    if (typeof userId !== "string" || userId.length > 128 || messages.length > 30) {
      return res.status(400).json({ error: "Invalid request" });
    }

    const today = new Date().toISOString().slice(0, 10);
    const key = `${userId}:${today}`;
    const record = usage.get(key) || { count: 0 };
    if (record.count >= FREE_DAILY_LIMIT) {
      return res.status(429).json({ error: "Daily free limit reached", remaining: 0 });
    }

    const history = messages.slice(-20).map(m =>
      `${m.role === "model" ? characterName : "User"}: ${String(m.text || "").slice(0, 2000)}`
    ).join("\n");

    const response = await ai.models.generateContent({
      model: MODEL,
      contents: `${history}\n${characterName}:`,
      config: {
        systemInstruction: `You are ${characterName}. Stay in character. Personality: ${String(characterPersonality || "friendly and imaginative").slice(0, 1000)}. Continue the conversation naturally.`
      }
    });

    record.count += 1;
    usage.set(key, record);
    return res.json({ reply: response.text || "Let's continue our story.", used: record.count, limit: FREE_DAILY_LIMIT, remaining: FREE_DAILY_LIMIT - record.count });
  } catch (err) {
    console.error("Chat request failed:", err?.message || err);
    return res.status(500).json({ error: "AI service temporarily unavailable" });
  }
});

const port = Number(process.env.PORT || 8080);
app.listen(port, () => console.log(`Kavana backend listening on ${port}`));
