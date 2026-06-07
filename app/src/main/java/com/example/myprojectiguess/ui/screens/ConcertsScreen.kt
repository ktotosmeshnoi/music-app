package com.example.myprojectiguess.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myprojectiguess.models.Concert

@Composable
fun ConcertsScreen(concerts: List<Concert>, onRemindToggle: (Int) -> Unit) {
    var sortBy by remember { mutableStateOf("date") } // "date", "city", "price"
    
    val sortedConcerts = remember(concerts, sortBy) {
        when (sortBy) {
            "city" -> concerts.sortedBy { it.city }
            "price" -> concerts.sortedBy { it.price.filter { c -> c.isDigit() }.toIntOrNull() ?: 0 }
            else -> concerts // Default by order/date as provided
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("🎫 Ближайшие события", style = MaterialTheme.typography.headlineMedium)
            
            var showSortMenu by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { showSortMenu = true }) {
                    Text("📊")
                }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                    DropdownMenuItem(text = { Text("По дате") }, onClick = { sortBy = "date"; showSortMenu = false })
                    DropdownMenuItem(text = { Text("По городу") }, onClick = { sortBy = "city"; showSortMenu = false })
                    DropdownMenuItem(text = { Text("По цене") }, onClick = { sortBy = "price"; showSortMenu = false })
                }
            }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            items(sortedConcerts) { concert ->
                val index = concerts.indexOf(concert)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text(concert.artistName, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                                Text("${concert.city} • ${concert.venue}", style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(concert.date, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Цена от: ${concert.price}", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                            Row {
                                Button(onClick = { /* Купить */ }) { Text("Билеты") }
                                Spacer(Modifier.width(8.dp))
                                OutlinedIconButton(onClick = { onRemindToggle(index) }) {
                                    Text(if (concert.isReminded) "🔔" else "🔕")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
