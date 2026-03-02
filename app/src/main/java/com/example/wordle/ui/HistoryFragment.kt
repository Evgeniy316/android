package com.example.wordle.ui

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.wordle.R
import com.example.wordle.data.AppDatabase
import kotlinx.coroutines.launch

class HistoryFragment : Fragment(R.layout.fragment_history) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val textView = view.findViewById<TextView>(R.id.textHistory)

        val dao = AppDatabase.getDatabase(requireContext()).gameDao()
        lifecycleScope.launch {
            dao.getAllHistory().collect { list ->
                val builder = StringBuilder()
                list.forEach {
                    builder.append("Word: ${it.word} - ${if(it.wasWon) "WIN" else "LOSS"}\n")
                }
                textView.text = builder.toString()
            }
        }
    }
}