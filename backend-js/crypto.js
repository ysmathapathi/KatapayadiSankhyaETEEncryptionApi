import crypto from 'crypto'
import { digitsToSanskrit, sanskritToDigits } from './katapayadi.js'

function bytesToDecimalString(bytes) {
  const hex = Buffer.from(bytes).toString('hex')
  return BigInt('0x' + hex).toString(10)
}

function decimalStringToBytes(decimalString) {
  const bigInt = BigInt(decimalString)
  let hex = bigInt.toString(16)
  if (hex.length % 2 === 1) {
    hex = '0' + hex
  }
  return Buffer.from(hex, 'hex')
}

function deriveKey(password, salt) {
  return crypto.pbkdf2Sync(password, salt, 150000, 32, 'sha256')
}

export function encryptText(plaintext, password) {
  const salt = crypto.randomBytes(16)
  const iv = crypto.randomBytes(12)
  const key = deriveKey(password, salt)
  const cipher = crypto.createCipheriv('aes-256-gcm', key, iv)
  const ciphertext = Buffer.concat([cipher.update(plaintext, 'utf8'), cipher.final()])
  const tag = cipher.getAuthTag()
  const bundle = Buffer.concat([salt, iv, ciphertext, tag])
  const decimal = bytesToDecimalString(bundle)
  const phrase = digitsToSanskrit(decimal)
  const hash = crypto.createHash('sha256').update(bundle).digest('hex')
  return { phrase, hash }
}

export function decryptText(phrase, password) {
  const decimal = sanskritToDigits(phrase)
  const bundle = decimalStringToBytes(decimal)
  const salt = bundle.slice(0, 16)
  const iv = bundle.slice(16, 28)
  const ciphertext = bundle.slice(28, bundle.length - 16)
  const tag = bundle.slice(bundle.length - 16)
  const key = deriveKey(password, salt)
  const decipher = crypto.createDecipheriv('aes-256-gcm', key, iv)
  decipher.setAuthTag(tag)
  return decipher.update(ciphertext, null, 'utf8') + decipher.final('utf8')
}
