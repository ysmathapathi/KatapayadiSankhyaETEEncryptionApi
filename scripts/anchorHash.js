import { ethers } from 'ethers'
import fs from 'fs'
import path from 'path'

const RPC_URL = process.env.RPC_URL
const PRIVATE_KEY = process.env.PRIVATE_KEY
const CONTRACT_ADDRESS = process.env.CONTRACT_ADDRESS

if (!RPC_URL || !PRIVATE_KEY || !CONTRACT_ADDRESS) {
  console.error('Set RPC_URL, PRIVATE_KEY, and CONTRACT_ADDRESS in the environment.')
  process.exit(1)
}

const provider = new ethers.JsonRpcProvider(RPC_URL)
const wallet = new ethers.Wallet(PRIVATE_KEY, provider)
const abi = [
  'function anchor(bytes32 messageHash) external'
]
const contract = new ethers.Contract(CONTRACT_ADDRESS, abi, wallet)

const messageHash = process.argv[2]
if (!messageHash) {
  console.error('Usage: node scripts/anchorHash.js <messageHash>')
  process.exit(1)
}

async function main() {
  const tx = await contract.anchor(messageHash)
  console.log('Anchor transaction hash:', tx.hash)
  await tx.wait()
  console.log('Anchored on chain at block', tx.blockNumber)
}

main().catch((error) => {
  console.error(error)
  process.exit(1)
})
