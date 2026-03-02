package com.example.wordle.ui

import android.view.View
import androidx.databinding.BindingAdapter
import androidx.core.content.ContextCompat
import com.example.wordle.R

@BindingAdapter("cellState")
fun setCellBackground(view: View, state: LetterState) {
    val colorRes = when (state) {
        LetterState.CORRECT -> R.color.green_correct
        LetterState.PRESENT -> R.color.yellow_present
        LetterState.ABSENT -> R.color.gray_absent
        LetterState.DEFAULT -> R.color.gray_default
    }
    view.setBackgroundColor(ContextCompat.getColor(view.context, colorRes))
}