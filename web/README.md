# Bibel Katolik Hata Batak Toba — Web Companion (Vercel Ready)

This website shares the **exact same Firebase project (`gen-lang-client-0038897267`)** and **named Firestore database (`ai-studio-android-af62a476-c906-4aba-a875-62307d76a109`)** as the Android app. Anything you publish in the web **Admin Studio** is automatically synced to the Android app whenever it opens online.

## Deploy to Vercel (3 Steps)

1. **Register a Web App in Firebase Console**
   - Open Firebase Console → project `gen-lang-client-0038897267` → **Project Settings** → **Your apps** → click **Web (`</>`)**.
   - Copy the `apiKey` and `appId`.
   - Under **Authentication → Settings → Authorized domains**, add your Vercel domain (e.g. `your-app.vercel.app`).

2. **Import to Vercel**
   - Push this repository to GitHub (or deploy just the `web` folder).
   - In Vercel, create a new project and set **Root Directory** to `web`.
   - Framework preset is automatically detected as **Vite** (`npm run build` → `dist`).

3. **Add Environment Variables in Vercel**
   Copy the keys from `web/.env.example`:
   - `VITE_FIREBASE_API_KEY` (from step 1)
   - `VITE_FIREBASE_APP_ID` (from step 1)
   - `VITE_FIREBASE_AUTH_DOMAIN` = `gen-lang-client-0038897267.firebaseapp.com`
   - `VITE_FIREBASE_PROJECT_ID` = `gen-lang-client-0038897267`
   - `VITE_FIREBASE_STORAGE_BUCKET` = `gen-lang-client-0038897267.firebasestorage.app`
   - `VITE_FIREBASE_MESSAGING_SENDER_ID` = `402227354971`
   - `VITE_FIREBASE_DATABASE_ID` = `ai-studio-android-af62a476-c906-4aba-a875-62307d76a109`
   - `VITE_ADMIN_EMAIL` = `d4stkr@gmail.com`

After deploying, sign in with **d4stkr@gmail.com** to open **Admin Studio · CSV** from the sidebar or **Pengaturan**.
