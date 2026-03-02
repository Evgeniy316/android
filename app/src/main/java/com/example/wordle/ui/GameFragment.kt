package com.example.wordle.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.example.wordle.R
import com.example.wordle.databinding.FragmentGameBinding

class GameFragment : Fragment() {

    private val viewModel: GameViewModel by viewModels()
    private lateinit var adapter: GridAdapter

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val binding = FragmentGameBinding.inflate(inflater, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        binding.viewModel = viewModel

        // Настройка RecyclerView
        adapter = GridAdapter()
        binding.recyclerGrid.adapter = adapter
        binding.recyclerGrid.layoutManager = GridLayoutManager(context, 5)

        // Подписка на Grid
        viewModel.grid.observe(viewLifecycleOwner) { rows ->
            val flatList = rows.flatten() // Превращаем List<List> в один список для адаптера
            adapter.submitList(flatList)
        }

        // Подписка на ошибки
        viewModel.errorMessage.observe(viewLifecycleOwner) { msg ->
            if (msg != null) {
                if (msg == "Too short") Toast.makeText(context, R.string.error_word_short, Toast.LENGTH_SHORT).show()
                viewModel.clearError()
            }
        }

        // Подписка на состояние игры
        viewModel.gameState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is GameState.Won -> {
                    Toast.makeText(context, R.string.game_over_win, Toast.LENGTH_LONG).show()
                    viewModel.startNewGame()
                }
                is GameState.Lost -> {
                    Toast.makeText(context, getString(R.string.game_over_loss, state.word), Toast.LENGTH_LONG).show()
                    viewModel.startNewGame()
                }
                else -> {}
            }
        }

        // История
        binding.btnHistory.setOnClickListener {
            findNavController().navigate(R.id.action_game_to_history)
        }

        // Хак для ввода с клавиатуры телефона
        binding.hiddenInput.requestFocus()
        binding.hiddenInput.addTextChangedListener { text ->
            if (!text.isNullOrEmpty()) {
                val char = text.last().uppercaseChar()
                if (char.isLetter()) {
                    viewModel.appendLetter(char)
                }
                binding.hiddenInput.text.clear()
            }
        }
        // Нужно еще обработать удаление (Backspace), но для примера опустим или добавим кнопку UI

        return binding.root
    }
}