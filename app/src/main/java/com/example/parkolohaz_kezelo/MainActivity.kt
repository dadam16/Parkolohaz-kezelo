package com.example.parkolohaz_kezelo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.parkolohaz_kezelo.ui.theme.ParkolohazkezeloTheme
import hu.petrik.sqlitecompose.ParkingDatabaseHelper
import java.time.LocalDateTime

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ParkScreen()



        }
    }
}

@Composable
fun ParkScreen(){

    val context = LocalContext.current

    val db = remember {
        ParkingDatabaseHelper(context.applicationContext)
    }

    var cars by remember {
        mutableStateOf(db.getAllCars())
    }

    var plate by remember {
        mutableStateOf("")
    }

    var arrival_time by remember {
        mutableStateOf("")
    }

    var departure_time by remember {
        mutableStateOf("")
    }

    var fee by remember {
        mutableStateOf("")
    }

    var editingId by remember {
        mutableStateOf<Int?>(null)
    }



    val displayedCars = cars

    Column(
        modifier = Modifier.fillMaxWidth().safeDrawingPadding().padding(16.dp)
    ) {
        Text(
            text = "Parkólóház-kezelő",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(20.dp))

        OutlinedTextField(
            value = plate,
            onValueChange = {plate = it},
            label = {Text("Rendszám: ")},
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        Spacer(Modifier.height(12.dp))

        Row() {
            Button(

                onClick ={
                    val carPlate = plate.toString()


                    if(carPlate.isNotBlank()){



                    }

                    cars = db.getAllCars()
                    plate = ""
                }

            ) {
                Text("Behajtás")
            }

        }

        
    }
}

