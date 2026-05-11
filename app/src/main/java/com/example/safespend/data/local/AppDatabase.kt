package com.example.safespend.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.safespend.data.dao.ExpenseDao
import com.example.safespend.data.dao.SavingsDao
import com.example.safespend.data.dao.SubscriptionDao
import com.example.safespend.data.model.Expense
import com.example.safespend.data.model.SavingsGoal
import com.example.safespend.data.model.Subscription

@Database(
    entities = [
        Expense::class,
        SavingsGoal::class,
        Subscription::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun expenseDao(): ExpenseDao
    abstract fun savingsDao(): SavingsDao
    abstract fun subscriptionDao(): SubscriptionDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val existingInstance = INSTANCE

                if (existingInstance != null) {
                    existingInstance
                } else {
                    val newInstance = Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "safespend_db"
                    )
                        .fallbackToDestructiveMigration()
                        .build()

                    INSTANCE = newInstance
                    newInstance
                }
            }
        }
    }
}