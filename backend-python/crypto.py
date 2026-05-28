from cryptography.hazmat.primitives.ciphers.aead import AESGCM
from cryptography.hazmat.primitives.kdf.pbkdf2 import PBKDF2HMAC
from cryptography.hazmat.primitives import hashes
from cryptography.hazmat.backends import default_backend
from .katapayadi import digits_to_sanskrit, sanskrit_to_digits

import os


def derive_key(password: str, salt: bytes) -> bytes:
    kdf = PBKDF2HMAC(
        algorithm=hashes.SHA256(),
        length=32,
        salt=salt,
        iterations=150000,
        backend=default_backend()
    )
    return kdf.derive(password.encode('utf-8'))


def bytes_to_decimal_string(data: bytes) -> str:
    return str(int.from_bytes(data, 'big'))


def decimal_string_to_bytes(decimal_string: str) -> bytes:
    value = int(decimal_string, 10)
    byte_length = (value.bit_length() + 7) // 8
    return value.to_bytes(byte_length, 'big')


def encrypt_text(plaintext: str, password: str) -> dict:
    salt = os.urandom(16)
    iv = os.urandom(12)
    key = derive_key(password, salt)
    aesgcm = AESGCM(key)
    ciphertext = aesgcm.encrypt(iv, plaintext.encode('utf-8'), None)
    bundle = salt + iv + ciphertext
    decimal = bytes_to_decimal_string(bundle)
    phrase = digits_to_sanskrit(decimal)
    digest = hashes.Hash(hashes.SHA256(), backend=default_backend())
    digest.update(bundle)
    hash_hex = digest.finalize().hex()
    return {'phrase': phrase, 'hash': hash_hex}


def decrypt_text(phrase: str, password: str) -> str:
    decimal = sanskrit_to_digits(phrase)
    bundle = decimal_string_to_bytes(decimal)
    salt = bundle[:16]
    iv = bundle[16:28]
    ciphertext = bundle[28:]
    key = derive_key(password, salt)
    aesgcm = AESGCM(key)
    plaintext = aesgcm.decrypt(iv, ciphertext, None)
    return plaintext.decode('utf-8')
