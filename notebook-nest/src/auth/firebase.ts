import { App, cert, getApps, initializeApp } from 'firebase-admin/app';
import { getAuth } from 'firebase-admin/auth';
import { readFileSync } from 'fs';

/** Initializes Firebase Admin once, using the git-ignored service account file. */
export function getFirebaseApp(): App {
  const existing = getApps()[0];
  if (existing) return existing;
  const path = process.env.FIREBASE_SERVICE_ACCOUNT_PATH ?? './serviceAccountKey.json';
  const serviceAccount = JSON.parse(readFileSync(path, 'utf8'));
  return initializeApp({ credential: cert(serviceAccount) });
}

export const verifyIdToken = (token: string) => getAuth(getFirebaseApp()).verifyIdToken(token);
