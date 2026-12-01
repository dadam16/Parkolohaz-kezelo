
package com.example.parkolohaz_kezelo

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import hu.petrik.sqlitecompose.Car
import hu.petrik.sqlitecompose.ParkingDatabaseHelper
import com.example.parkolohaz_kezelo.ui.theme.ParkolohazkezeloTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.max

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ParkolohazkezeloTheme {
                ParkScreen()
            }
        }
    }
}

@Composable
fun ParkScreen() {

    val context = LocalContext.current
    val db = remember {
        ParkingDatabaseHelper(context.applicationContext)
    }

    val prefs = context.getSharedPreferences("parkolo", Context.MODE_PRIVATE)

    var cars by remember {
        mutableStateOf(db.getActiveCars())
    }

    var history by remember {
        mutableStateOf(db.getAllCars())
    }

    var plate by remember {
        mutableStateOf("")
    }

    var oldal by remember {
        mutableIntStateOf(0)
    }

    var oradij by remember {
        mutableIntStateOf(prefs.getInt("oradij", 600))
    }

    var ujOradij by remember {
        mutableStateOf(oradij.toString())
    }

    var hiba by remember {
        mutableStateOf("")
    }

    var torlendoId by remember {
        mutableIntStateOf(-1)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Parkolóház kezelő",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TextButton(onClick = { oldal = 0 }) {
                Text("Parkoló")
            }

            TextButton(onClick = { oldal = 1 }) {
                Text("Előzmények")
            }

            TextButton(onClick = { oldal = 2 }) {
                Text("Beállítások")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (oldal) {


            0 -> {

                OutlinedTextField(
                    value = plate,
                    onValueChange = { plate = it },
                    label = { Text("Rendszám") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {

                        val rendszam = plate.trim().uppercase()

                        if (rendszam.isEmpty()) {
                            hiba = "Add meg a rendszámot!"
                        } else if (db.carIsParked(rendszam)) {
                            hiba = "Ez az autó már a parkolóban van!"
                        } else {

                            db.addPark(
                                rendszam,
                                System.currentTimeMillis()
                            )

                            cars = db.getActiveCars()
                            history = db.getAllCars()

                            plate = ""
                            hiba = ""

                            Toast.makeText(
                                context,
                                "Az autó sikeresen behajtott!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Behajtás")
                }

                if (hiba.isNotEmpty()) {
                    Text(
                        text = hiba,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Parkoló autók száma: ${cars.size}",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(cars) { car ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                Text(
                                    text = "Rendszám: ${car.plate}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Érkezés: ${
                                        SimpleDateFormat(
                                            "HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(car.arrival_time))
                                    }"
                                )

                                Button(
                                    onClick = {

                                        val tavozas = System.currentTimeMillis()

                                        val parkolasiIdo =
                                            tavozas - car.arrival_time

                                        val orak = max(
                                            1L,
                                            ceil(
                                                parkolasiIdo / 3600000.0
                                            ).toLong()
                                        )

                                        val fizetendo = orak * oradij

                                        db.updateCar(
                                            car.id,
                                            tavozas,
                                            fizetendo
                                        )

                                        cars = db.getActiveCars()
                                        history = db.getAllCars()

                                        val intent = Intent(
                                            context,
                                            IntentActivity::class.java
                                        )

                                        intent.putExtra("plate", car.plate)
                                        intent.putExtra("arrival", car.arrival_time)
                                        intent.putExtra("departure", tavozas)
                                        intent.putExtra(
                                            "duration",
                                            parkolasiIdo / 60000
                                        )
                                        intent.putExtra("fee", fizetendo)

                                        context.startActivity(intent)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Távozás")
                                }
                            }
                        }
                    }
                }
            }

            1 -> {

                Text(
                    text = "Korábbi parkolások",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn {
                    items(history) { car ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {

                                Text(
                                    text = "Rendszám: ${car.plate}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Érkezés: ${
                                        SimpleDateFormat(
                                            "yyyy.MM.dd. HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(car.arrival_time))
                                    }"
                                )

                                Text(
                                    text = "Távozás: ${
                                        SimpleDateFormat(
                                            "yyyy.MM.dd. HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(car.departure_time ?: 0L))
                                    }"
                                )

                                Text(
                                    text = "Fizetett összeg: ${car.fee ?: 0} Ft"
                                )

                                TextButton(
                                    onClick = {
                                        torlendoId = car.id
                                    }
                                ) {
                                    Text("Törlés")
                                }
                            }
                        }
                    }
                }
            }


            2 -> {

                Text(
                    text = "Parkolási díj beállítása",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text("Jelenlegi óradíj: $oradij Ft")

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = ujOradij,
                    onValueChange = { ujOradij = it },
                    label = { Text("Új óradíj (Ft)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                Button(
                    onClick = {

                        val ujErtek = ujOradij.toIntOrNull()

                        if (ujErtek == null || ujErtek <= 0) {

                            Toast.makeText(
                                context,
                                "Adj meg egy pozitív egész számot!",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            oradij = ujErtek

                            prefs.edit()
                                .putInt("oradij", ujErtek)
                                .apply()

                            Toast.makeText(
                                context,
                                "Az óradíj sikeresen módosítva!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mentés")
                }
            }
        }
    }


    if (torlendoId != -1) {

        AlertDialog(
            onDismissRequest = {
                torlendoId = -1
            },
            title = {
                Text("Parkolás törlése")
            },
            text = {
                Text("Biztosan törölni szeretnéd ezt a parkolást?")
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        db.deleteCar(torlendoId)

                        history = db.getAllCars()

                        torlendoId = -1
                    }
                ) {
                    Text("Igen")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        torlendoId = -1
                    }
                ) {
                    Text("Mégse")
                }
            }
        )
    }
}
