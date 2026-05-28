# Message Flowchart

This flowchart describes the complete end-to-end process of the message, from sender plaintext to receiver decrypted plaintext, including Katapayadi encoding, Firestore storage, and optional blockchain anchoring.

```mermaid
flowchart TB
  subgraph Sender
    A[User types plaintext message]
    B[Derive encryption key from password or key agreement]
    C[Encrypt plaintext with AES-256-GCM]
    D[Bundle IV + ciphertext + auth tag]
    E[Convert bundle bytes to decimal string (0-9 only)]
    F[Map digits to Katapayadi Sanskrit characters]
    G[Optionally compute SHA-256 hash of bundle]
    H[Send Sanskrit phrase + metadata to Firestore]
  end

  subgraph Blockchain
    G --> I[Anchor SHA-256 hash on blockchain]
  end

  subgraph Firestore
    H --> J[Firestore stores message document]
  end

  subgraph Receiver
    K[Receiver retrieves Firestore document]
    L[Extract Sanskrit phrase from document]
    M[Reverse-map Katapayadi to decimal digits]
    N[Convert decimal digits back to byte bundle]
    O[Split bundle into IV, ciphertext, auth tag]
    P[Derive same encryption key from password/key agreement]
    Q[Decrypt ciphertext with AES-256-GCM]
    R[Plaintext restored]
  end

  J --> K
  K --> L
  L --> M
  M --> N
  N --> O
  O --> P
  P --> Q
  Q --> R

  click H href "README.md" "View backend & storage details"
``` 

## Explanation

- **Sender**: The application encrypts the plaintext using AES-256-GCM, then converts the encrypted bytes to a decimal-only string. Each digit is mapped to a Sanskrit consonant from the Katapayadi table.
- **Firestore**: The resulting Sanskrit phrase and optional metadata (hash, sender/receiver, timestamps) are stored in Firestore.
- **Blockchain**: If enabled, an integrity hash of the encrypted bundle is anchored on a blockchain smart contract to protect against tampering.
- **Receiver**: The receiver reverses the Katapayadi mapping back to digits, reconstructs the original encrypted byte bundle, splits it into IV/ciphertext/auth tag, uses the shared key to decrypt, and recovers the original plaintext.

## Notes

- The Katapayadi layer is an obfuscation/encoding step, while AES-256-GCM provides real confidentiality and authentication.
- The flow assumes both sender and receiver share a password or derived key agreement result.
