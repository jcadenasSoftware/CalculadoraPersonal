package com.jaccsoftware.calculadorapersonal

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jaccsoftware.calculadorapersonal.ui.theme.CalculadoraPersonalTheme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Brightness4
import androidx.compose.material.icons.filled.Brightness7

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by rememberSaveable { mutableStateOf(true) }
            CalculadoraPersonalTheme(darkTheme = darkTheme) {
                val viewModel = viewModel<CalculatorViewModel>()
                Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(onClick = { darkTheme = !darkTheme }) {
                            if (darkTheme) {
                                Icon(Icons.Filled.Brightness7, contentDescription = "Modo claro")
                            } else {
                                Icon(Icons.Filled.Brightness4, contentDescription = "Modo oscuro")
                            }
                        }
                    }
                    Calculator(
                        state = viewModel.state.value,
                        onAction = viewModel::onAction,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}