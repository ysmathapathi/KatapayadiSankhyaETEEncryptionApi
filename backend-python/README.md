# Katapayadi Backend (Python)

This backend provides Python utilities for encrypting and decrypting text with AES-256-GCM, mapping ciphertext digits to Katapayadi Sanskrit characters, and storing messages in Firestore.

## Setup

```bash
cd backend-python
python -m venv .venv
source .venv/bin/activate   # Windows: .venv\Scripts\activate
pip install -r requirements.txt
```

## Environment

Set the Firebase credentials path:

```bash
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/serviceAccountKey.json"
```

## Usage

Encrypt and print a phrase:

```bash
python app.py encrypt "Hello world" mypassword
```

Decrypt a phrase:

```bash
python app.py decrypt "<phrase>" mypassword
```

Send a message to Firestore:

```bash
python app.py send "Hello" mypassword alice bob
```

List all messages:

```bash
python app.py list
```
