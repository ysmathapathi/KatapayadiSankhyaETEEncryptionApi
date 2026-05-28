# Katapayadi Backend Repository

This repository now contains backend-only implementations for Katapayadi encryption, decryption, Firestore storage, and optional blockchain anchoring in three languages.

## Available backends

- `backend-js/` — Node.js backend using Firebase Admin
- `backend-python/` — Python backend using Firebase Admin and cryptography
- `backend-java/` — Java backend using Firebase Admin and Maven

## React integration (recommended)

Use the `backend-js` API server from your React frontend by calling its REST endpoints.

Example React helper:

```js
async function apiPost(path, body) {
  const res = await fetch(`http://localhost:4000/api/${path}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
  return res.json()
}

export async function encryptMessage(message, password) {
  return apiPost('encrypt', { message, password })
}

export async function decryptMessage(phrase, password) {
  return apiPost('decrypt', { phrase, password })
}

export async function sendMessage(message, password, sender, receiver) {
  return apiPost('send', { message, password, sender, receiver })
}

export async function getMessages(receiver) {
  const url = receiver ? `http://localhost:4000/api/messages?receiver=${encodeURIComponent(receiver)}` : 'http://localhost:4000/api/messages'
  const res = await fetch(url)
  return res.json()
}
```

In React, call `sendMessage(...)` from a submit handler and `getMessages(...)` to fetch inbox data.

## Notes

- The frontend has been removed.
- Each backend directory includes its own README with setup and usage instructions.
- `contracts/MessageAnchor.sol` remains available for optional blockchain anchoring.

## Running the backends

Choose the language folder you want and follow the instructions in that folder's `README.md`.
