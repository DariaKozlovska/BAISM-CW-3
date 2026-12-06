package pl.testowanie.baism_3.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import pl.testowanie.baism_3.data.RmCharacter

/** Karta z danymi jednej postaci (wynik requestu GET /character/{id}). */
@Composable
fun CharacterDetails(
    character: RmCharacter,
    requestedId: Int?,
    modifier: Modifier = Modifier
) {
    val mismatch = requestedId != null && requestedId != character.id

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CharacterImage(url = character.image, size = 160.dp)
            Text(
                character.name,
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            StatusChip(character.status)

            // Pokazuje, o jakie ID prosiła aplikacja i jakie ID wróciło z serwera.
            // Przy podmianie żądania w mitmproxy te wartości się rozjadą.
            Text(
                "Zadane ID: ${requestedId ?: "-"}  →  Zwrócone ID: ${character.id}",
                style = MaterialTheme.typography.labelLarge,
                color = if (mismatch) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.primary
            )
            if (mismatch) {
                Text(
                    "Uwaga: odpowiedź dotyczy innej postaci niż zadana!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

            DetailRow("Gatunek", character.species)
            if (character.type.isNotBlank()) DetailRow("Typ", character.type)
            DetailRow("Płeć", character.gender)
            DetailRow("Pochodzenie", character.origin)
            DetailRow("Lokalizacja", character.location)
            DetailRow("Odcinki", character.episodeCount.toString())
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.End,
            modifier = Modifier.padding(start = 16.dp)
        )
    }
}
