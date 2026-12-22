package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.navigation.EmsRootApp
import com.example.ui.viewmodel.EmsMainViewModel
import com.example.ui.viewmodel.EmsModulesViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val mainViewModel: EmsMainViewModel = viewModel(factory = EmsMainViewModel.Factory)
      val modulesViewModel: EmsModulesViewModel = viewModel(factory = EmsModulesViewModel.Factory)
      EmsRootApp(viewModel = mainViewModel, modulesViewModel = modulesViewModel)
    }
  }
}
