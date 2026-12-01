
package com.example.parkolohaz_kezelo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.parkolohaz_kezelo.ui.theme.ParkolohazkezeloTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class IntentActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val plate = intent.getStringExtra("plate") ?: ""
        val arrival = intent.getLongExtra("arrival", 0L)
        val departure = intent.getLongExtra("departure", 0L)
        val duration = intent.getLongExtra("duration", 0L)
        val fee = intent.getLongExtra("fee", 0L)

        setContent {

            ParkolohazkezeloTheme {

                BizonylatScreen(
                    plate = plate,
                    arrival = arrival,
                    departure = departure,
                    duration = duration,
                    fee = fee,
                    vissza = {
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
fun BizonylatScreen(
    plate: String,
    arrival: Long,
    departure: Long,
    duration: Long,
    fee: Long,
    vissza: () -> Unit
) {

    fun idoFormazasa(ido: Long): String {
        return SimpleDateFormat(
            "yyyy.MM.dd. HH:mm:ss",
            Locale.getDefault()
        ).format(Date(ido))
    }

    val orak = duration / 60
    val percek = duration % 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "Parkolási bizonylat",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

                Text(
                    text = "Rendszám: $plate",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Érkezés: ${idoFormazasa(arrival)}"
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Távozás: ${idoFormazasa(departure)}"
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Parkolási idő: $orak óra $percek perc"
                )

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "Fizetendő: $fee Ft",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Button(
            onClick = vissza,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Vissza a parkolóhoz")
        }
    }
}