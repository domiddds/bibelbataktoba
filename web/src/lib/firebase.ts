import { initializeApp, type FirebaseApp } from 'firebase/app';
import { getAuth, GoogleAuthProvider, type Auth } from 'firebase/auth';
import { getFirestore, type Firestore } from 'firebase/firestore';

export const ADMIN_EMAIL = (import.meta.env.VITE_ADMIN_EMAIL || 'd4stkr@gmail.com').toLowerCase();
export const FIRESTORE_DATABASE_ID =
  import.meta.env.VITE_FIREBASE_DATABASE_ID ||
  'ai-studio-android-af62a476-c906-4aba-a875-62307d76a109';

const apiKey = import.meta.env.VITE_FIREBASE_API_KEY || '';
const appId = import.meta.env.VITE_FIREBASE_APP_ID || '';

export const isFirebaseConfigured = Boolean(
  apiKey &&
    appId &&
    !apiKey.startsWith('YOUR_') &&
    !appId.startsWith('YOUR_')
);

let app: FirebaseApp | null = null;
let auth: Auth | null = null;
let db: Firestore | null = null;
let googleProvider: GoogleAuthProvider | null = null;

if (isFirebaseConfigured) {
  app = initializeApp({
    apiKey,
    appId,
    authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || 'gen-lang-client-0038897267.firebaseapp.com',
    projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID || 'gen-lang-client-0038897267',
    storageBucket:
      import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || 'gen-lang-client-0038897267.firebasestorage.app',
    messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '402227354971',
  });
  auth = getAuth(app);
  db = getFirestore(app, FIRESTORE_DATABASE_ID);
  googleProvider = new GoogleAuthProvider();
  googleProvider.setCustomParameters({ prompt: 'select_account' });
}

export { app, auth, db, googleProvider };

export function isVerifiedAdmin(email?: string | null, verified?: boolean): boolean {
  return Boolean(verified && email && email.toLowerCase() === ADMIN_EMAIL);
}
