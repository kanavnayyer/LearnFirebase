package com.example.learnfirebase



import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.learnfirebase.adapters.NotesAdapter
import com.example.learnfirebase.databinding.FragmentNotesBinding
import com.example.learnfirebase.repo.NotesRepository

class NotesFragment : Fragment() {

    private var _binding: FragmentNotesBinding? = null
    private val binding get() = _binding!!

    private val notesMap = mutableMapOf<String, MutableList<String>>() // store notes per user
    private lateinit var adapter: NotesAdapter
    private var notesList = mutableListOf<String>()
    private var userId: String? = null
    private val repository = NotesRepository()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNotesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        userId = arguments?.getString(ARG_UID)

        userId?.let { uid ->
            repository.getNotes(uid).observe(viewLifecycleOwner) { notes ->
                notesList.clear()
                notesList.addAll(notes.map { it.text })
                adapter.notifyDataSetChanged()
                updateEmptyState()
            }
        }


        adapter = NotesAdapter(notesList)
        binding.recyclerNotes.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerNotes.adapter = adapter

        binding.btnAddNote.setOnClickListener {
            val noteText = binding.etNote.text.toString().trim()
            if (noteText.isNotEmpty() && userId != null) {
                val note = com.example.learnfirebase.model.Note(noteId = "", text = noteText)

                // Add to Firebase
                repository.addNote(userId!!, note)


                // Update local list for UI
                notesList.add(0, noteText)
                adapter.notifyItemInserted(0)
                binding.etNote.text.clear()
                binding.tvEmpty.visibility = View.GONE
            } else {
                Toast.makeText(requireContext(), "Please write something", Toast.LENGTH_SHORT).show()
            }
        }


        updateEmptyState()
    }

    private fun updateEmptyState() {
        binding.tvEmpty.visibility = if (notesList.isEmpty()) View.VISIBLE else View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_UID = "uid"

        fun newInstance(uid: String) = NotesFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_UID, uid)
            }
        }
    }
}
