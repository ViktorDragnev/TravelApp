package com.example.travelassistantapp.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.travelassistantapp.data.database.converter.LocalDateTimeConverter
import com.example.travelassistantapp.data.database.converter.MediaConverter
import com.example.travelassistantapp.data.database.dao.LocationDao
import com.example.travelassistantapp.data.database.dao.MediaDao
import com.example.travelassistantapp.data.database.dao.BookingDao
import com.example.travelassistantapp.data.database.dao.UserDao
import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.data.database.entity.UserEntity

@TypeConverters(
    MediaConverter::class,
    LocalDateTimeConverter::class
)
@Database(
    entities = [
        BookingEntity::class,
        LocationEntity::class,
        MediaEntity::class,
        UserEntity::class
    ],
    version = 7
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun mediaDao(): MediaDao
    abstract fun locationDao(): LocationDao
    abstract fun bookingDao(): BookingDao
    abstract fun userDao(): UserDao

    companion object{

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase{

            return INSTANCE ?: synchronized(this){
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "finance_manager"
            )
                .fallbackToDestructiveMigration(true)
                .build()
        }
    }
}