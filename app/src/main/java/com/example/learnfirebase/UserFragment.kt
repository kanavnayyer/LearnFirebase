package com.example.learnfirebase




import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.learnfirebase.databinding.FragmentUserBinding

import com.example.learnfirebase.model.User
import com.example.learnfirebase.viewModel.UserViewModel
import androidx.fragment.app.viewModels

class UserFragment : Fragment() {

    private var _binding: FragmentUserBinding? = null
    private val binding get() = _binding!!

    private val viewModel: UserViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Add user
        binding.btnAddUser.setOnClickListener {
            val uid = binding.etUid.text.toString()
            val name = binding.etName.text.toString()
            val email = binding.etEmail.text.toString()
            if (uid.isNotEmpty() && name.isNotEmpty()) {
                val newUser = User(uid, name, email)
                viewModel.addUser(newUser)
            }
        }

        // Fetch user
        binding.btnFetchUser.setOnClickListener {
            val uid = binding.etUid.text.toString()
            if (uid.isNotEmpty()) {
                viewModel.fetchUser(uid)
            }
        }

        // Observe data
        viewModel.user.observe(viewLifecycleOwner) { user ->
            // Show user data
            binding.tvUserData.text = "Name: ${user.name}\nEmail: ${user.email}"

            // Navigate to NotesFragment for this user
            val fragment = NotesFragment.newInstance(user.uid)
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment) // your container id
                .addToBackStack(null)
                .commit()
        }

        viewModel.statusMessage.observe(viewLifecycleOwner) { msg ->
            if (msg.isNotEmpty()) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
        }

        viewModel.isLoading.observe(viewLifecycleOwner) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
