package com.katapayadi;

import java.util.List;
import com.google.cloud.firestore.QueryDocumentSnapshot;

public class App {
    public static void main(String[] args) {
        if (args.length < 1) {
            printUsage();
            System.exit(1);
        }

        String command = args[0];
        try {
            switch (command) {
                case "encrypt":
                    requireArgs(args, 3);
                    handleEncrypt(args[1], args[2]);
                    break;
                case "decrypt":
                    requireArgs(args, 3);
                    handleDecrypt(args[1], args[2]);
                    break;
                case "send":
                    requireArgs(args, 5);
                    handleSend(args[1], args[2], args[3], args[4]);
                    break;
                case "list":
                    handleList();
                    break;
                default:
                    printUsage();
                    System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void handleEncrypt(String message, String password) throws Exception {
        CryptoService.EncryptionResult result = CryptoService.encryptText(message, password);
        System.out.println("Katapayadi phrase: " + result.phrase);
        System.out.println("SHA-256 hash: " + result.hash);
    }

    private static void handleDecrypt(String phrase, String password) throws Exception {
        String decrypted = CryptoService.decryptText(phrase, password);
        System.out.println("Decrypted text: " + decrypted);
    }

    private static void handleSend(String message, String password, String sender, String receiver) throws Exception {
        CryptoService.EncryptionResult result = CryptoService.encryptText(message, password);
        String id = FirestoreService.saveMessage(result.phrase, sender, receiver, result.hash);
        System.out.println("Saved message id: " + id);
        System.out.println("Katapayadi phrase: " + result.phrase);
        System.out.println("SHA-256 hash: " + result.hash);
    }

    private static void handleList() throws Exception {
        List<QueryDocumentSnapshot> documents = FirestoreService.listMessages();
        for (QueryDocumentSnapshot doc : documents) {
            System.out.println(doc.getId() + ": " + doc.getData());
        }
    }

    private static void requireArgs(String[] args, int minLength) {
        if (args.length < minLength) {
            printUsage();
            System.exit(1);
        }
    }

    private static void printUsage() {
        System.out.println("Usage:");
        System.out.println("  java -jar backend-java.jar encrypt \"message\" password");
        System.out.println("  java -jar backend-java.jar decrypt \"phrase\" password");
        System.out.println("  java -jar backend-java.jar send \"message\" password sender receiver");
        System.out.println("  java -jar backend-java.jar list");
    }
}
