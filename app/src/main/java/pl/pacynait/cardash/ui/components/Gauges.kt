package pl.pacynait.cardash.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.ui.theme.*

@Composable
fun MainGauge(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CARD),
        shape = RoundedCornerShape(10.dp)
    ) {

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(title, color = MUTED, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(1.dp))

            Text(
                value,
                color = WHITE,
                fontSize = 38.sp,
                fontWeight = FontWeight.Light
            )

            Text(unit, color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DataCard(
    title: String,
    value: String,
    unit: String,
    modifier: Modifier = Modifier
) {

    Card(
        modifier = modifier.fillMaxHeight(),
        colors = CardDefaults.cardColors(containerColor = CARD),
        shape = RoundedCornerShape(8.dp)
    ) {

        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(title, color = MUTED, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)

            Spacer(Modifier.height(1.dp))

            Text(
                value,
                color = WHITE,
                fontSize = 30.sp,
                fontWeight = FontWeight.SemiBold
            )

            Text(unit, color = ACCENT, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MUTED, fontSize = 13.sp)
        Text(value, color = WHITE, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
