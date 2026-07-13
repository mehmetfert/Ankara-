package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {
    @Query("SELECT * FROM routes ORDER BY guzergahBilgisi ASC")
    fun getAllRoutes(): Flow<List<Route>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoute(route: Route): Long

    @Delete
    suspend fun deleteRoute(route: Route)

    @Query("DELETE FROM routes")
    suspend fun deleteAllRoutes()
}

@Dao
interface OccupationDao {
    @Query("SELECT * FROM occupations ORDER BY meslekAdi ASC")
    fun getAllOccupations(): Flow<List<Occupation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOccupation(occupation: Occupation): Long

    @Delete
    suspend fun deleteOccupation(occupation: Occupation)

    @Query("DELETE FROM occupations")
    suspend fun deleteAllOccupations()
}

@Dao
interface WorkerDao {
    @Query("SELECT * FROM workers ORDER BY adiSoyadi ASC")
    fun getAllWorkers(): Flow<List<Worker>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: Worker): Long

    @Delete
    suspend fun deleteWorker(worker: Worker)

    @Query("DELETE FROM workers")
    suspend fun deleteAllWorkers()
}

@Dao
interface AttendanceDao {
    @Query("SELECT * FROM attendance WHERE tarih = :tarih")
    fun getAttendanceForDate(tarih: String): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance WHERE tarih = :tarih")
    suspend fun getAttendanceForDateSync(tarih: String): List<Attendance>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(attendance: Attendance)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAttendance(attendanceList: List<Attendance>)

    @Query("SELECT * FROM attendance WHERE tarih BETWEEN :startDate AND :endDate")
    fun getAttendanceForDateRange(startDate: String, endDate: String): Flow<List<Attendance>>

    @Query("DELETE FROM attendance")
    suspend fun deleteAllAttendance()
}
