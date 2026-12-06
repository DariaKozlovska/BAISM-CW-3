package pl.testowanie.baism_3.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import pl.testowanie.baism_3.MainViewModel
import pl.testowanie.baism_3.ui.components.CharacterCard
import pl.testowanie.baism_3.ui.components.CharacterDetails

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()
    var idText by rememberSaveable { mutableStateOf("1") }

    Scaffold(containerColor = MaterialTheme.colorScheme.background) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Nagłówek
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Rick & Morty",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        "BAISM • podsłuch ruchu API",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Panel sterowania: dwa przyciski wykonujące requesty
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = idText,
                                onValueChange = { idText = it.filter(Char::isDigit).take(4) },
                                label = { Text("ID postaci") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = !state.loading && idText.toIntOrNull() != null,
                                onClick = { idText.toIntOrNull()?.let(viewModel::loadById) },
                                colors = ButtonDefaults.buttonColors()
                            ) { Text("Pobierz") }
                        }

                        OutlinedButton(
                            enabled = !state.loading,
                            onClick = viewModel::loadAll,
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Pobierz listę postaci") }

                        if (state.loading) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }
                        Text(
                            state.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (state.isError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Dane konkretnej postaci
            state.selected?.let { character ->
                item(key = "details") {
                    CharacterDetails(character = character, requestedId = state.requestedId)
                }
            }

            // Lista wszystkich postaci
            if (state.characters.isNotEmpty()) {
                item {
                    Text(
                        "Wszystkie postacie (${state.characters.size})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                items(state.characters, key = { it.id }) { character ->
                    CharacterCard(character)
                }
            }
        }
    }
}
