import { encryptText, decryptText } from './crypto.js'
import { saveMessage, getMessages } from './firestore.js'

const [action, ...params] = process.argv.slice(2)

async function main() {
  if (!action) {
    printUsage()
    process.exit(1)
  }

  switch (action) {
    case 'encrypt': {
      const [plaintext, password] = params
      if (!plaintext || !password) {
        console.error('Usage: node app.js encrypt "message" password')
        process.exit(1)
      }
      const result = encryptText(plaintext, password)
      console.log('Katapayadi phrase:', result.phrase)
      console.log('SHA-256 hash:', result.hash)
      break
    }
    case 'decrypt': {
      const [phrase, password] = params
      if (!phrase || !password) {
        console.error('Usage: node app.js decrypt "phrase" password')
        process.exit(1)
      }
      const text = decryptText(phrase, password)
      console.log('Decrypted text:', text)
      break
    }
    case 'send': {
      const [message, password, sender, receiver] = params
      if (!message || !password || !sender || !receiver) {
        console.error('Usage: node app.js send "message" password sender receiver')
        process.exit(1)
      }
      const { phrase, hash } = encryptText(message, password)
      const id = await saveMessage(phrase, sender, receiver, hash)
      console.log('Saved message:', id)
      console.log('Katapayadi phrase:', phrase)
      console.log('Hash:', hash)
      break
    }
    case 'list': {
      const messages = await getMessages()
      console.log(JSON.stringify(messages, null, 2))
      break
    }
    default:
      printUsage()
      process.exit(1)
  }
}

function printUsage() {
  console.log('Usage:')
  console.log('  node app.js encrypt "message" password')
  console.log('  node app.js decrypt "phrase" password')
  console.log('  node app.js send "message" password sender receiver')
  console.log('  node app.js list')
}

main().catch((error) => {
  console.error('Error:', error.message)
  process.exit(1)
})
