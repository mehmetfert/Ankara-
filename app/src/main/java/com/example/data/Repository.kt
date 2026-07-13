package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject

class Repository(private val db: AppDatabase) {
    private val routeDao = db.routeDao()
    private val occupationDao = db.occupationDao()
    private val workerDao = db.workerDao()
    private val attendanceDao = db.attendanceDao()

    val allRoutes: Flow<List<Route>> = routeDao.getAllRoutes()
    val allOccupations: Flow<List<Occupation>> = occupationDao.getAllOccupations()
    val allWorkers: Flow<List<Worker>> = workerDao.getAllWorkers()

    suspend fun insertRoute(route: Route): Long = routeDao.insertRoute(route)
    suspend fun deleteRoute(route: Route) = routeDao.deleteRoute(route)

    suspend fun insertOccupation(occupation: Occupation): Long = occupationDao.insertOccupation(occupation)
    suspend fun deleteOccupation(occupation: Occupation) = occupationDao.deleteOccupation(occupation)

    suspend fun insertWorker(worker: Worker): Long = workerDao.insertWorker(worker)
    suspend fun deleteWorker(worker: Worker) = workerDao.deleteWorker(worker)

    fun getAttendanceForDate(tarih: String): Flow<List<Attendance>> = attendanceDao.getAttendanceForDate(tarih)
    suspend fun getAttendanceForDateSync(tarih: String): List<Attendance> = attendanceDao.getAttendanceForDateSync(tarih)

    suspend fun saveAttendance(attendance: Attendance) = attendanceDao.insertAttendance(attendance)
    suspend fun saveAllAttendance(attendanceList: List<Attendance>) = attendanceDao.insertAllAttendance(attendanceList)

    fun getAttendanceForDateRange(startDate: String, endDate: String): Flow<List<Attendance>> =
        attendanceDao.getAttendanceForDateRange(startDate, endDate)

    suspend fun resetDatabase() {
        db.runInTransaction {
            // Since we don't have cascade delete configured in this simple entity design, we manually clear each
            // table using Room's @Query DAOs or direct SQLite run
        }
        routeDao.deleteAllRoutes()
        occupationDao.deleteAllOccupations()
        workerDao.deleteAllWorkers()
        attendanceDao.deleteAllAttendance()
    }

    // JSON Backup and Restore implementation
    suspend fun exportBackup(): String {
        val root = JSONObject()

        // 1. Routes
        val routesArray = JSONArray()
        allRoutes.first().forEach { r ->
            val obj = JSONObject()
            obj.put("id", r.id)
            obj.put("guzergahBilgisi", r.guzergahBilgisi)
            obj.put("soforAdiSoyadi", r.soforAdiSoyadi)
            obj.put("soforTelefonu", r.soforTelefonu)
            obj.put("aracPlakasi", r.aracPlakasi)
            routesArray.put(obj)
        }
        root.put("routes", routesArray)

        // 2. Occupations
        val occupationsArray = JSONArray()
        allOccupations.first().forEach { o ->
            val obj = JSONObject()
            obj.put("id", o.id)
            obj.put("meslekAdi", o.meslekAdi)
            occupationsArray.put(obj)
        }
        root.put("occupations", occupationsArray)

        // 3. Workers
        val workersArray = JSONArray()
        allWorkers.first().forEach { w ->
            val obj = JSONObject()
            obj.put("id", w.id)
            obj.put("adiSoyadi", w.adiSoyadi)
            obj.put("telefonu", w.telefonu)
            obj.put("guzergahId", w.guzergahId ?: -1)
            obj.put("meslekId", w.meslekId ?: -1)
            workersArray.put(obj)
        }
        root.put("workers", workersArray)

        // 4. Attendance
        val attendanceArray = JSONArray()
        // We can't query all range directly easily without date, but let's query a very broad date range or
        // add a query to get ALL attendance. Oh, since we want complete backup, let's query date range from "1970-01-01" to "2999-12-31"!
        // That is guaranteed to match all records!
        val allAtt = attendanceDao.getAttendanceForDateRange("1970-01-01", "2999-12-31").first()
        allAtt.forEach { a ->
            val obj = JSONObject()
            obj.put("id", a.id)
            obj.put("isciId", a.isciId)
            obj.put("tarih", a.tarih)
            obj.put("geldi", a.geldi)
            obj.put("izinli", a.izinli)
            obj.put("kendisiGitti", a.kendisiGitti)
            obj.put("kendisiGeldi", a.kendisiGeldi)
            obj.put("kendisiGittiGeldi", a.kendisiGittiGeldi)
            attendanceArray.put(obj)
        }
        root.put("attendance", attendanceArray)

        return root.toString(2)
    }

    suspend fun importBackup(jsonString: String): Boolean {
        return try {
            val root = JSONObject(jsonString)

            // Reset first to avoid duplicate primary key crashes
            resetDatabase()

            // 1. Routes
            val routesArray = root.optJSONArray("routes")
            if (routesArray != null) {
                for (i in 0 until routesArray.length()) {
                    val obj = routesArray.getJSONObject(i)
                    val r = Route(
                        id = obj.getInt("id"),
                        guzergahBilgisi = obj.getString("guzergahBilgisi"),
                        soforAdiSoyadi = obj.getString("soforAdiSoyadi"),
                        soforTelefonu = obj.getString("soforTelefonu"),
                        aracPlakasi = obj.getString("aracPlakasi")
                    )
                    routeDao.insertRoute(r)
                }
            }

            // 2. Occupations
            val occupationsArray = root.optJSONArray("occupations")
            if (occupationsArray != null) {
                for (i in 0 until occupationsArray.length()) {
                    val obj = occupationsArray.getJSONObject(i)
                    val o = Occupation(
                        id = obj.getInt("id"),
                        meslekAdi = obj.getString("meslekAdi")
                    )
                    occupationDao.insertOccupation(o)
                }
            }

            // 3. Workers
            val workersArray = root.optJSONArray("workers")
            if (workersArray != null) {
                for (i in 0 until workersArray.length()) {
                    val obj = workersArray.getJSONObject(i)
                    val gId = obj.getInt("guzergahId")
                    val mId = obj.getInt("meslekId")
                    val w = Worker(
                        id = obj.getInt("id"),
                        adiSoyadi = obj.getString("adiSoyadi"),
                        telefonu = obj.getString("telefonu"),
                        guzergahId = if (gId == -1) null else gId,
                        meslekId = if (mId == -1) null else mId
                    )
                    workerDao.insertWorker(w)
                }
            }

            // 4. Attendance
            val attendanceArray = root.optJSONArray("attendance")
            if (attendanceArray != null) {
                val attList = mutableListOf<Attendance>()
                for (i in 0 until attendanceArray.length()) {
                    val obj = attendanceArray.getJSONObject(i)
                    val a = Attendance(
                        id = obj.getInt("id"),
                        isciId = obj.getInt("isciId"),
                        tarih = obj.getString("tarih"),
                        geldi = obj.optBoolean("geldi", false),
                        izinli = obj.optBoolean("izinli", false),
                        kendisiGitti = obj.optBoolean("kendisiGitti", false),
                        kendisiGeldi = obj.optBoolean("kendisiGeldi", false),
                        kendisiGittiGeldi = obj.optBoolean("kendisiGittiGeldi", false)
                    )
                    attList.add(a)
                }
                if (attList.isNotEmpty()) {
                    attendanceDao.insertAllAttendance(attList)
                }
            }

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
