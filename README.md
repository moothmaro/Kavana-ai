# Kavana AI backend (starter)

1. Install Node.js 20+.
2. Run `npm install`.
3. Copy `.env.example` to `.env` and set `GEMINI_API_KEY`.
4. Run with environment variables loaded (for example `node --env-file=.env server.js`).

`POST /chat` expects:
```json
{
  "userId": "a-stable-authenticated-user-id",
  "characterName": "Aiko",
  "characterPersonality": "Warm, playful anime friend",
  "messages": [{"role":"user","text":"Hello!"}]
}
```

This is a development scaffold, not production-ready authentication or billing:
- The quota map is in-memory and resets on server restart; use a database/Redis in production.
- `userId` must come from verified authentication, not be trusted from arbitrary clients.
- Add rate limiting, abuse controls, request validation, HTTPS, privacy policy and content safety.
- The app must call your backend; never put the Gemini key in the Android APK.
- The Android starter UI currently has local demo replies; API wiring and Android app signing/deployment remain to be configured.
- Premium activation shown in the app is explicitly test-only. Implement Google Play Billing and verify purchases on the backend before granting paid access.
