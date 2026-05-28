# Katapayadi Backend (Java)

This Java backend implements Katapayadi encryption, decryption, and Firestore persistence using Firebase Admin.

## Setup

Install Maven and Java 17 or later.

## Build

```bash
cd backend-java
mvn package
```

## Run

Set the Firebase credentials path:

```bash
export GOOGLE_APPLICATION_CREDENTIALS="/path/to/serviceAccountKey.json"
```

Encrypt a message:

```bash
java -jar target/backend-java-1.0.0-jar-with-dependencies.jar encrypt "Hello" mypassword
```

Decrypt a phrase:

```bash
java -jar target/backend-java-1.0.0-jar-with-dependencies.jar decrypt "<phrase>" mypassword
```

Send a message to Firestore:

```bash
java -jar target/backend-java-1.0.0-jar-with-dependencies.jar send "Hello" mypassword alice bob
```

List all messages:

```bash
java -jar target/backend-java-1.0.0-jar-with-dependencies.jar list
```
