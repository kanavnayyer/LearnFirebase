package com.example.learnfirebase.viewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.learnfirebase.model.Note
import com.example.learnfirebase.repo.NotesRepository
import com.example.learnfirebase.util.AppMessages
import kotlinx.coroutines.launch

class NotesViewModel(
    private val notesRepository: NotesRepository = NotesRepository()
) : ViewModel() {

    private val _statusMessage = MutableLiveData<String>()
    val statusMessage: LiveData<String> get() = _statusMessage

    private val _notes = MutableLiveData<List<Note>>()
    val notes: LiveData<List<Note>> get() = _notes

    fun loadNotes(userId: String) {
        notesRepository.getNotes(userId).observeForever { noteList ->
            _notes.postValue(noteList)
        }
    }

    fun addNote(userId: String, note: Note) {
        try {
            notesRepository.addNote(userId, note)
            _statusMessage.postValue("Note added successfully")
        } catch (e: Exception) {
            _statusMessage.postValue("Failed: ${e.message}")
        }
    }
}
