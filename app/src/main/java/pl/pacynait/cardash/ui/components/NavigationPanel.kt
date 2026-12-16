package pl.pacynait.cardash.ui.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.ui.theme.*

@Composable
fun NavigationPanel(
    current: String,
    onSelect: (String) -> Unit
) {

    Column(
        Modifier
            .width(115.dp)
            .fillMaxHeight()
            .background(Color(0xFF171C22))
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(15.dp))

        Text(
            "CARDASH",
            color = WHITE,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(35.dp))

        listOf(
            "DASHBOARD",
            "CAN",
            "LED",
            "INFO"
        ).forEach { item ->

            val selected = current == item

            Button(
                onClick = { onSelect(item) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 5.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor =
                        if (selected) ACCENT else CARD
                ),
                shape = RoundedCornerShape(6.dp)
            ) {

                Text(
                    when (item) {
                        "DASHBOARD" -> "HOME"
                        "CAN" -> "CAN"
                        "LED" -> "LED"
                        else -> "INFO"
                    },
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Text(
            "CARDASH",
            color = MUTED,
            fontSize = 9.sp
        )
    }
}
