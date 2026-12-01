
package com.example.parkolohaz_kezelo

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.parkolohaz_kezelo.ui.theme.ParkolohazkezeloTheme
import hu.petrik.sqlitecompose.Car
import hu.petrik.sqlitecompose.ParkingDatabaseHelper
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

    val prefs = remember {
        context.getSharedPreferences("parkolo", android.content.Context.MODE_PRIVATE)
    }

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
        mutableStateOf(0)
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
        mutableStateOf<Int?>(null)
    }


    fun adatokFrissitese() {
        cars = db.getActiveCars()
        history = db.getAllCars()
    }


    fun idoFormazasa(ido: Long): String {
        return SimpleDateFormat(
            "yyyy.MM.dd. HH:mm",
            Locale.getDefault()
        ).format(Date(ido))
    }


    fun autoBehajtasa() {

        val carPlate = plate.trim().uppercase()

        if (carPlate.isBlank()) {
            hiba = "Add meg a rendszámot!"
            return
        }

        if (db.carIsParked(carPlate)) {
            hiba = "Ez az autó már a parkolóban van!"
            return
        }

        db.addPark(
            carPlate,
            System.currentTimeMillis()
        )

        cars = db.getActiveCars()
        history = db.getAllCars()

        plate = ""
        hiba = ""

        Toast.makeText(
            context,
            "Autó sikeresen felvéve!",
            Toast.LENGTH_SHORT
        ).show()
    }


    fun autoTavozasa(car: Car) {

        val tavozas = System.currentTimeMillis()

        val parkolasiIdo = tavozas - car.arrival_time


        val orak = max(
            1L,
            ceil(parkolasiIdo / 3600000.0).toLong()
        )

        val fizetendo = orak * oradij

        db.updateCar(
            car.id,
            tavozas,
            fizetendo
        )

        adatokFrissitese()


        val intent = Intent(
            context,
            IntentActivity::class.java
        )

        intent.putExtra("plate", car.plate)
        intent.putExtra("arrival", car.arrival_time)
        intent.putExtra("departure", tavozas)
        intent.putExtra("duration", parkolasiIdo / 60000)
        intent.putExtra("fee", fizetendo)

        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(16.dp)
    ) {

        Text(
            text = "Parkolóház-kezelő",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(16.dp))


        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            TextButton(
                onClick = {
                    oldal = 0
                    adatokFrissitese()
                }
            ) {
                Text("Parkoló")
            }

            TextButton(
                onClick = {
                    oldal = 1
                    adatokFrissitese()
                }
            ) {
                Text("Előzmények")
            }

            TextButton(
                onClick = {
                    oldal = 2
                }
            ) {
                Text("Beállítások")
            }
        }

        Spacer(Modifier.height(16.dp))

        when (oldal) {


            0 -> {

                Text(
                    text = "Új autó behajtása",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = plate,
                    onValueChange = {
                        plate = it.uppercase()
                        hiba = ""
                    },
                    label = {
                        Text("Rendszám")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(8.dp))

                Button(
                    onClick = {
                        autoBehajtasa()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Behajtás")
                }

                if (hiba.isNotBlank()) {
                    Text(
                        text = hiba,
                        color = Color.Red
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Parkoló autók száma: ${cars.size}",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(12.dp))

                if (cars.isEmpty()) {
                    Text("Jelenleg nincs parkoló autó.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(cars, key = { it.id }) { car ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {

                                Text(
                                    text = car.plate,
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

                                Spacer(Modifier.height(8.dp))

                                Button(
                                    onClick = {
                                        autoTavozasa(car)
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

                Spacer(Modifier.height(12.dp))

                if (history.isEmpty()) {
                    Text("Még nincs korábbi parkolás.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    items(history, key = { it.id }) { car ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {

                                Text(
                                    text = car.plate,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "Érkezés: ${idoFormazasa(car.arrival_time)}"
                                )

                                Text(
                                    text = "Távozás: ${idoFormazasa(car.departure_time!!)}"
                                )

                                Text(
                                    text = "Fizetendő: ${car.fee} Ft"
                                )

                                Spacer(Modifier.height(8.dp))

                                TextButton(
                                    onClick = {
                                        torlendoId = car.id
                                    }
                                ) {
                                    Text(
                                        "Törlés",
                                        color = Color.Red
                                    )
                                }
                            }
                        }
                    }
                }
            }


            2 -> {

                Text(
                    text = "Parkolási beállítások",
                    style = MaterialTheme.typography.titleLarge
                )

                Spacer(Modifier.height(16.dp))

                Text("Jelenlegi óradíj: $oradij Ft")

                Spacer(Modifier.height(12.dp))

                OutlinedTextField(
                    value = ujOradij,
                    onValueChange = {
                        ujOradij = it
                    },
                    label = {
                        Text("Új óradíj (Ft)")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(Modifier.height(12.dp))

                Button(
                    onClick = {

                        val dij = ujOradij.toIntOrNull()

                        if (dij != null && dij > 0) {

                            oradij = dij

                            prefs.edit()
                                .putInt("oradij", dij)
                                .apply()

                            Toast.makeText(
                                context,
                                "Óradíj sikeresen módosítva!",
                                Toast.LENGTH_SHORT
                            ).show()

                        } else {

                            Toast.makeText(
                                context,
                                "Adj meg egy pozitív egész számot!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mentés")
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = "Az új óradíj a következő távozásoknál lesz érvényes."
                )
            }
        }
    }


    torlendoId?.let { deleteId ->

        AlertDialog(
            onDismissRequest = {
                torlendoId = null
            },
            title = {
                Text("Parkolás törlése")
            },
            text = {
                Text("Biztosan törölni szeretnéd ezt a parkolási előzményt?")
            },
            confirmButton = {

                TextButton(
                    onClick = {
                        db.deleteCar(deleteId)
                        adatokFrissitese()
                        torlendoId = null
                    }
                ) {
                    Text(
                        "Törlés",
                        color = Color.Red
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        torlendoId = null
                    }
                ) {
                    Text("Mégse")
                }
            }
        )
    }
}
