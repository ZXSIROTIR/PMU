package com.ip312.labs

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.launch
import org.koin.androidx.viewmodel.ext.android.activityViewModel

class Players : Fragment() {

    private val viewModel: MainViewModel by activityViewModel()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.players, container, false)
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val recycler = view.findViewById<RecyclerView>(R.id.recyclerPlayers)
        val textEmpty = view.findViewById<TextView>(R.id.textEmptyPlayers)
        val textCurrent = view.findViewById<TextView>(R.id.textCurrentPlayer)

        val adapter = PlayersAdapter { user ->
            viewModel.selectUser(user)

            Toast.makeText(
                requireContext(),
                "Выбран игрок: ${user.name}",
                Toast.LENGTH_SHORT
            ).show()
        }

        recycler.layoutManager = LinearLayoutManager(requireContext())
        recycler.addItemDecoration(
            DividerItemDecoration(requireContext(), DividerItemDecoration.VERTICAL)
        )
        recycler.adapter = adapter

        viewModel.currentUser.observe(viewLifecycleOwner) { user ->
            adapter.setCurrent(user?.id)

            textCurrent.text =
                if (user != null) "Текущий игрок: ${user.name}"
                else "Игрок не выбран — нажмите на игрока в списке"
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.users.collect { users ->
                    adapter.submitUsers(users)

                    textEmpty.visibility =
                        if (users.isEmpty()) View.VISIBLE else View.GONE
                }
            }
        }
    }
}
