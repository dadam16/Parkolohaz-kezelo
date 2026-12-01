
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

        val rendszam = intent.getStringExtra("plate") ?: ""
        val erkezes = intent.getLongExtra("arrival", 0L)
        val tavozas = intent.getLongExtra("departure", 0L)
        val parkolasiIdo = intent.getLongExtra("duration", 0L)
        val fizetendo = intent.getLongExtra("fee", 0L)

        setContent {
            ParkolohazkezeloTheme {
                BizonylatScreen(
                    rendszam = rendszam,
                    erkezes = erkezes,
                    tavozas = tavozas,
                    parkolasiIdo = parkolasiIdo,
                    fizetendo = fizetendo,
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
    rendszam: String,
    erkezes: Long,
    tavozas: Long,
    parkolasiIdo: Long,
    fizetendo: Long,
    vissza: () -> Unit
) {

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

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp)
            ) {

                Text(
                    text = "Rendszám: $rendszam",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Érkezés: ${
                        SimpleDateFormat(
                            "yyyy.MM.dd. HH:mm:ss",
                            Locale.getDefault()
                        ).format(Date(erkezes))
                    }"
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Távozás: ${
                        SimpleDateFormat(
                            "yyyy.MM.dd. HH:mm:ss",
                            Locale.getDefault()
                        ).format(Date(tavozas))
                    }"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Parkolási idő: ${parkolasiIdo / 60} óra ${parkolasiIdo % 60} perc"
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Fizetendő: $fizetendo Ft",
                    style = MaterialTheme.typography.titleLarge
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                vissza()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Vissza a parkolóhoz")
        }
    }
}
