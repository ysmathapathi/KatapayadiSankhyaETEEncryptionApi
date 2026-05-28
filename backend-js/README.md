# Katapayadi Backend (JavaScript)

This backend contains Node.js code to encrypt a message, encode it as Katapayadi Sanskrit text, save it to Firestore, and decrypt it again.

## Setup

1. Install dependencies:
```bash
cd backend-js
npm install
```

2. Set Firebase Admin credentials:
```bash
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/serviceAccountKey.json"
```

## Usage

Encrypt and print a Katapayadi phrase:
```bash
node app.js encrypt "Hello world" mypassword alice bob
```

Decrypt a Katapayadi phrase:
```bash
node app.js decrypt "<sanskritPhrase>" mypassword
```

Send a message to Firestore:
```bash
node app.js send "Hello" mypassword alice bob
```

List stored messages:
```bash
node app.js list
```
## API server

You can also run this backend as a REST API so your React frontend can call it.

1. Install dependencies:
```bash
cd backend-js
npm install
```

2. Start the API server:
```bash
npm start
```

3. Available endpoints:

- `POST /api/encrypt` — body: `{ message, password }`
- `POST /api/decrypt` — body: `{ phrase, password }`
- `POST /api/send` — body: `{ message, password, sender, receiver }`
- `GET /api/messages?receiver=<receiverId>` — returns stored messages

### React integration example

```js
async function callApi(path, body) {
  const res = await fetch(`http://localhost:4000/api/${path}`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(body),
  })
  return res.json()
}

async function sendMessage(message, password, sender, receiver) {
  return callApi('send', { message, password, sender, receiver })
}

async function decryptMessage(phrase, password) {
  return callApi('decrypt', { phrase, password })
}
```

In React, call these methods from your submit handlers and render the returned JSON.

## Free deployment options

This API can be deployed on free hosting providers using the included `Dockerfile`.

### Render
1. Sign up at https://render.com and create a new Web Service.
2. Connect your GitHub repository.
3. Set the root directory to `backend-js`.
4. Use the `Dockerfile` runtime.
5. Set environment variables:
   - `GOOGLE_APPLICATION_CREDENTIALS` should point to a mounted secret file or use a secret containing the service account JSON.
6. Set the port to `4000` if required.

### Railway
1. Sign up at https://railway.app.
2. Create a new project and select Docker deploy.
3. Link the `backend-js` folder.
4. Add environment variables for Firebase credentials as secrets.
5. Deploy.

### What you need

- Firebase service account JSON file stored securely in the host provider as a secret.
- `GOOGLE_APPLICATION_CREDENTIALS` environment variable set to the path of that JSON file.

### Notes

- I cannot publish the API directly from this workspace because deployment requires external provider access and secrets.
- The provided `Dockerfile` and README instructions let you deploy the backend for free with Render or Railway.
