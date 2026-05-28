import fs from 'fs'
import { initializeApp, cert } from 'firebase-admin/app'
import { getFirestore } from 'firebase-admin/firestore'

let db

export function initFirestore() {
  if (db) return db
  const credentialsPath = process.env.GOOGLE_APPLICATION_CREDENTIALS
  if (!credentialsPath) {
    throw new Error('Set GOOGLE_APPLICATION_CREDENTIALS to your Firebase service account JSON file path.')
  }
  const serviceAccount = JSON.parse(fs.readFileSync(credentialsPath, 'utf8'))
  initializeApp({
    credential: cert(serviceAccount)
  })
  db = getFirestore()
  return db
}

export async function saveMessage(phrase, sender, receiver, hash) {
  const firestore = initFirestore()
  const messages = firestore.collection('messages')
  const doc = await messages.add({
    phrase,
    sender,
    receiver,
    hash,
    createdAt: new Date()
  })
  return doc.id
}

export async function getMessages() {
  const firestore = initFirestore()
  const snapshot = await firestore.collection('messages').orderBy('createdAt', 'desc').get()
  return snapshot.docs.map((doc) => ({ id: doc.id, ...doc.data() }))
}
