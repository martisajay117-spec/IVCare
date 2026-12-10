package com.ivcare.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ivcare.app.ui.IVCareViewModel
import com.ivcare.app.ui.navigation.IVCareNavigation
import com.ivcare.app.ui.theme.IVCareTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IVCareTheme {
                val viewModel: IVCareViewModel = viewModel()
                IVCareNavigation(viewModel = viewModel)
            }
        }
    }
}
