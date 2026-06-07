package com.example.myprojectiguess.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AddScreen(initialName: String = "", onSave: (String, String) -> Unit, onBack: () -> Unit) {
    var name by remember { mutableStateOf(initialName) }
    var note by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center) {
        Text("Новый артист 🎤", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Имя") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Заметка") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
        Button(onClick = { onSave(name, note) }, modifier = Modifier.fillMaxWidth()) { Text("Сохранить в библиотеку") }
        TextButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Назад к поиску") }
    }
}
