package com.example.stitchgrid.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Builds a factory from a plain lambda so view models can take constructor arguments. */
fun <T : ViewModel> simpleFactory(builder: () -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>): VM = builder() as VM
    }
