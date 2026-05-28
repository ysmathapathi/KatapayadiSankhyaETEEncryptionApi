import express from 'express'
import cors from 'cors'
import { encryptText, decryptText } from './crypto.js'
import { saveMessage, getMessages } from './firestore.js'

const app = express()
app.use(cors())
app.use(express.json())

app.post('/api/encrypt', (req, res) => {
  const { message, password } = req.body
  if (!message || !password) {
    return res.status(400).json({ error: 'message and password are required' })
  }
  const result = encryptText(message, password)
  return res.json(result)
})

app.post('/api/decrypt', (req, res) => {
  const { phrase, password } = req.body
  if (!phrase || !password) {
    return res.status(400).json({ error: 'phrase and password are required' })
  }
  try {
    const text = decryptText(phrase, password)
    return res.json({ text })
  } catch (error) {
    return res.status(400).json({ error: error.message })
  }
})

app.post('/api/send', async (req, res) => {
  const { message, password, sender, receiver } = req.body
  if (!message || !password || !sender || !receiver) {
    return res.status(400).json({ error: 'message, password, sender, and receiver are required' })
  }
  try {
    const { phrase, hash } = encryptText(message, password)
    const id = await saveMessage(phrase, sender, receiver, hash)
    return res.json({ id, phrase, hash })
  } catch (error) {
    return res.status(500).json({ error: error.message })
  }
})

app.get('/api/messages', async (req, res) => {
  try {
    const { receiver } = req.query
    let messages = await getMessages()
    if (receiver) {
      messages = messages.filter((message) => message.receiver === receiver)
    }
    return res.json(messages)
  } catch (error) {
    return res.status(500).json({ error: error.message })
  }
})

app.use((err, req, res, next) => {
  console.error(err)
  res.status(500).json({ error: 'Internal server error' })
})

const port = process.env.PORT || 4000
app.listen(port, () => {
  console.log(`Katapayadi API server running on http://localhost:${port}`)
})
