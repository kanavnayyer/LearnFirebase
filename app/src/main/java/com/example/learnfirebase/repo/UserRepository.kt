package com.example.learnfirebase.repo

import com.example.learnfirebase.model.User
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.DocumentReference

class UserRepository {
    private val firestore = FirebaseFirestore.getInstance().collection("users")

    // Get user document by UID
    fun getUser(uid: String): DocumentReference {
        return firestore.document(uid)
    }

    // Add or update user
    fun addUser(user: User) {
        firestore.document(user.uid).set(user)
    }
}
