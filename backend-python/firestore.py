import os
from firebase_admin import credentials, initialize_app
from firebase_admin import firestore

_db = None


def get_firestore():
    global _db
    if _db is not None:
        return _db
    credentials_path = os.environ.get('GOOGLE_APPLICATION_CREDENTIALS')
    if not credentials_path:
        raise RuntimeError('Set GOOGLE_APPLICATION_CREDENTIALS to your Firebase service account JSON path.')
    cred = credentials.Certificate(credentials_path)
    initialize_app(cred)
    _db = firestore.client()
    return _db


def save_message(phrase: str, sender: str, receiver: str, hash_value: str) -> str:
    db = get_firestore()
    doc_ref, _ = db.collection('messages').add({
        'phrase': phrase,
        'sender': sender,
        'receiver': receiver,
        'hash': hash_value,
        'createdAt': firestore.SERVER_TIMESTAMP,
    })
    return doc_ref.id


def list_messages() -> list:
    db = get_firestore()
    docs = db.collection('messages').order_by('createdAt', direction=firestore.Query.DESCENDING).stream()
    return [{**doc.to_dict(), 'id': doc.id} for doc in docs]
