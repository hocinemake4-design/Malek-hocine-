package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.CoupleDatabase
import com.example.data.CoupleRepository
import com.example.ui.CoupleViewModel
import com.example.ui.NousDeuxApp
import com.example.ui.theme.NousDeuxTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NousDeuxTheme {
                val coupleViewModel: CoupleViewModel = viewModel(
                    factory = viewModelFactory {
                        initializer {
                            val app = checkNotNull(this[APPLICATION_KEY])
                            val db = CoupleDatabase.getInstance(app)
                            val repo = CoupleRepository(app, db)
                            CoupleViewModel(repo)
                        }
                    }
                )
                NousDeuxApp(viewModel = coupleViewModel)
            }
        }
    }
}
