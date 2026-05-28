package com.katapayadi;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;
import com.google.cloud.firestore.Firestore;
import com.google.cloud.firestore.Query.Direction;
import com.google.cloud.firestore.QueryDocumentSnapshot;
import com.google.cloud.firestore.QuerySnapshot;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirestoreService {
    private static Firestore db;

    public static Firestore getFirestore() throws IOException {
        if (db != null) {
            return db;
        }
        String credentialsPath = System.getenv("GOOGLE_APPLICATION_CREDENTIALS");
        if (credentialsPath == null || credentialsPath.isEmpty()) {
            throw new IllegalStateException("Set GOOGLE_APPLICATION_CREDENTIALS to the service account JSON file path.");
        }
        FileInputStream serviceAccount = new FileInputStream(credentialsPath);
        FirebaseOptions options = FirebaseOptions.builder()
            .setCredentials(GoogleCredentials.fromStream(serviceAccount))
            .build();
        if (FirebaseApp.getApps().isEmpty()) {
            FirebaseApp.initializeApp(options);
        }
        db = FirestoreClient.getFirestore();
        return db;
    }

    public static String saveMessage(String phrase, String sender, String receiver, String hash) throws Exception {
        Firestore firestore = getFirestore();
        Map<String, Object> data = new HashMap<>();
        data.put("phrase", phrase);
        data.put("sender", sender);
        data.put("receiver", receiver);
        data.put("hash", hash);
        data.put("createdAt", System.currentTimeMillis());
        return firestore.collection("messages").add(data).get().getId();
    }

    public static List<QueryDocumentSnapshot> listMessages() throws Exception {
        Firestore firestore = getFirestore();
        QuerySnapshot snapshot = firestore.collection("messages")
            .orderBy("createdAt", Direction.DESCENDING)
            .get().get();
        return snapshot.getDocuments();
    }
}
