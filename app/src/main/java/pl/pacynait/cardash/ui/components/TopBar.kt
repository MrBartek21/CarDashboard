package pl.pacynait.cardash.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.ui.theme.*

@Composable
fun TopBar(status: String) {

    Row(
        Modifier
            .fillMaxWidth()
            .height(42.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            "CARDASH MONITOR",
            color = WHITE,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.weight(1f))

        Text(
            "USB: $status",
            color = if (status.startsWith("CONNECTED"))
                GREEN else ACCENT,
            fontSize = 11.sp
        )
    }
}
