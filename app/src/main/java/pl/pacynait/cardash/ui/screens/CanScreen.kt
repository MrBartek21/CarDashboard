package pl.pacynait.cardash.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import pl.pacynait.cardash.CanFrame
import pl.pacynait.cardash.ui.theme.*

@Composable
fun CanScreen(frames: List<CanFrame>) {

    Column(Modifier.fillMaxSize()) {

        Row(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                "CAN LIVE MONITOR",
                color = WHITE,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )

            Text(
                "${frames.size} FRAMES",
                color = GREEN
            )
        }

        Row(
            Modifier
                .fillMaxWidth()
                .background(ACCENT)
                .padding(10.dp)
        ) {

            Text("CAN ID", Modifier.weight(0.8f), color = WHITE)
            Text("DLC", Modifier.weight(0.4f), color = WHITE)
            Text("DATA", Modifier.weight(2f), color = WHITE)
            Text("TIME", Modifier.weight(0.7f), color = WHITE)
        }

        LazyColumn {

            items(frames) { frame ->

                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(CARD)
                        .padding(10.dp)
                ) {

                    Text(
                        frame.id,
                        Modifier.weight(0.8f),
                        color = Color(0xFF70C5FF),
                        fontSize = 12.sp
                    )

                    Text(
                        frame.dlc.toString(),
                        Modifier.weight(0.4f),
                        color = WHITE,
                        fontSize = 12.sp
                    )

                    Text(
                        frame.data,
                        Modifier.weight(2f),
                        color = WHITE,
                        fontSize = 11.sp
                    )

                    Text(
                        frame.timestamp.toString(),
                        Modifier.weight(0.7f),
                        color = MUTED,
                        fontSize = 10.sp
                    )
                }

                Spacer(Modifier.height(2.dp))
            }
        }
    }
}
