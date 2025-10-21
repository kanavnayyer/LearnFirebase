package com.example.learnfirebase.repo

import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import com.example.learnfirebase.model.Note
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.google.firebase.auth.FirebaseAuth

class NotesRepository {
    private val dbRef = FirebaseDatabase.getInstance().getReference("notes")

    fun getNotes(userId: String): LiveData<List<Note>> {
        val liveData = MutableLiveData<List<Note>>()
        dbRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = snapshot.children.mapNotNull { it.getValue(Note::class.java) }
                liveData.postValue(list)
            }

            override fun onCancelled(error: DatabaseError) {
                Log.e("NotesRepo", "Failed to fetch notes", error.toException())
            }
        })
        return liveData
    }

    fun addNote(userId: String, note: Note) {
        val key = dbRef.child(userId).push().key
        key?.let {
            val noteWithId = note.copy(noteId = it)
            dbRef.child(userId).child(it).setValue(noteWithId)
                .addOnSuccessListener { Log.d("NotesRepo", "Note added") }
                .addOnFailureListener { e -> Log.e("NotesRepo", "Failed to add note", e) }
        }
    }
}
