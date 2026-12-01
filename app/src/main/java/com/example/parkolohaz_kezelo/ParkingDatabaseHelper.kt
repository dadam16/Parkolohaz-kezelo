package hu.petrik.sqlitecompose

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Car(
    val id: Int,
    val plate: String,
    val arrival_time: Int,
    val departure_time: Int,
    val fee: Int,
)

class ParkingDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "parking.db", null, 1) {


    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
                CREATE TABLE parking (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plate TEXT NOT NULL,
                arrival_time INTEGER NOT NULL,
                departure_time INTEGER NOT NULL,
                fee INTEGER NOT NULL
                )
            """.trimIndent()
        )
    }


    override fun onUpgrade(
        db: SQLiteDatabase, oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }



    fun addPark(plate: String, arrival_time: Int, departure_time: Int, fee: Int) {
        val values = ContentValues().apply {
            put("plate",plate)
            put("arrival_time",arrival_time)
            put("departure_time", departure_time)
            put("fee",fee)
        }
        writableDatabase.insert(
            "parking", null,
            values
        )
    }


    fun getAllCars(): List<Car> {

        val cars = mutableListOf<Car>()
        val cursor = readableDatabase.rawQuery(
            "SELECT id, plate, arrival_time,departure_time,fee FROM parking ORDER by ID DESC", null
        )
        cursor.use {
            while (it.moveToNext()) {
                val car = Car(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    plate = it.getString(it.getColumnIndexOrThrow("plate")),
                    arrival_time = it.getInt(it.getColumnIndexOrThrow("arrival_time")),
                    departure_time = it.getInt(it.getColumnIndexOrThrow("departure_time")),
                    fee = it.getInt(it.getColumnIndexOrThrow("fee"))
                )
                cars.add(car)
            }
        }
        return cars
    }


    fun updateCar(id: Int, plate: String, arrival_time: Int,departure_time: Int,fee: Int){
        val values = ContentValues().apply {
            put("plate",plate)
            put("arrival_time", arrival_time)
            put("departure_time",departure_time)
            put("fee",fee)
        }
        writableDatabase.update(
            "parking",
            values, "id = ?",arrayOf(id.toString())
        )
    }


    fun deleteCar(id: Int){
        writableDatabase.delete(
            "parking", "id = ?",
            arrayOf(id.toString())
        )
    }
}