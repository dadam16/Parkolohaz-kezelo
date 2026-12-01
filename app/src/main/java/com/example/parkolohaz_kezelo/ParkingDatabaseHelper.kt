
package hu.petrik.sqlitecompose

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

data class Car(
    val id: Int,
    val plate: String,
    val arrival_time: Long,
    val departure_time: Long?,
    val fee: Long?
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
                    departure_time INTEGER,
                    fee INTEGER
                )
            """.trimIndent()
        )
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {
        db.execSQL("DROP TABLE IF EXISTS parking")
        onCreate(db)
    }


    fun addPark(plate: String, arrival_time: Long) {

        val values = ContentValues().apply {
            put("plate", plate)
            put("arrival_time", arrival_time)
            putNull("departure_time")
            putNull("fee")
        }

        writableDatabase.insert(
            "parking",
            null,
            values
        )
    }


    fun getActiveCars(): List<Car> {

        val cars = mutableListOf<Car>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM parking WHERE departure_time IS NULL ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val car = Car(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    plate = it.getString(it.getColumnIndexOrThrow("plate")),
                    arrival_time = it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                    departure_time = null,
                    fee = null
                )

                cars.add(car)
            }
        }

        return cars
    }


    fun getAllCars(): List<Car> {

        val cars = mutableListOf<Car>()

        val cursor = readableDatabase.rawQuery(
            "SELECT * FROM parking WHERE departure_time IS NOT NULL ORDER BY id DESC",
            null
        )

        cursor.use {
            while (it.moveToNext()) {

                val car = Car(
                    id = it.getInt(it.getColumnIndexOrThrow("id")),
                    plate = it.getString(it.getColumnIndexOrThrow("plate")),
                    arrival_time = it.getLong(it.getColumnIndexOrThrow("arrival_time")),
                    departure_time = it.getLong(it.getColumnIndexOrThrow("departure_time")),
                    fee = it.getLong(it.getColumnIndexOrThrow("fee"))
                )

                cars.add(car)
            }
        }

        return cars
    }


    fun carIsParked(plate: String): Boolean {

        val cursor = readableDatabase.rawQuery(
            "SELECT id FROM parking WHERE plate = ? AND departure_time IS NULL",
            arrayOf(plate)
        )

        val exists = cursor.count > 0
        cursor.close()

        return exists
    }


    fun updateCar(id: Int, departure_time: Long, fee: Long) {

        val values = ContentValues().apply {
            put("departure_time", departure_time)
            put("fee", fee)
        }

        writableDatabase.update(
            "parking",
            values,
            "id = ? AND departure_time IS NULL",
            arrayOf(id.toString())
        )
    }


    fun deleteCar(id: Int) {

        writableDatabase.delete(
            "parking",
            "id = ? AND departure_time IS NOT NULL",
            arrayOf(id.toString())
        )
    }
}
