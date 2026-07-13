package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Attendance
import com.example.data.Occupation
import com.example.data.Repository
import com.example.data.Route
import com.example.data.Worker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class WorkerWithDetails(
    val worker: Worker,
    val route: Route?,
    val occupation: Occupation?
)

data class ReportRow(
    val workerName: String,
    val workerPhone: String,
    val routeName: String,
    val occupationName: String,
    val statusText: String
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: Repository

    init {
        val db = AppDatabase.getDatabase(application)
        repository = Repository(db)
    }

    val routes: StateFlow<List<Route>> = repository.allRoutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val occupations: StateFlow<List<Occupation>> = repository.allOccupations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val workers: StateFlow<List<Worker>> = repository.allWorkers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combine workers with route and occupation details reactively
    val workersWithDetails: StateFlow<List<WorkerWithDetails>> = combine(
        repository.allWorkers,
        repository.allRoutes,
        repository.allOccupations
    ) { workersList, routesList, occupationsList ->
        workersList.map { worker ->
            WorkerWithDetails(
                worker = worker,
                route = routesList.find { it.id == worker.guzergahId },
                occupation = occupationsList.find { it.id == worker.meslekId }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Yoklama Al (Attendance) Section ---
    val selectedAttendanceDate = MutableStateFlow(LocalDate.now())
    val attendanceListForSelectedDate = MutableStateFlow<List<Attendance>>(emptyList())
    
    // In-memory edit state for current day attendance: workerId -> Attendance
    val attendanceEditState = mutableStateMapOf<Int, Attendance>()

    init {
        // Automatically load attendance when date or workers list changes
        viewModelScope.launch {
            combine(selectedAttendanceDate, workers) { date, workerList ->
                Pair(date, workerList)
            }.collect { (date, workerList) ->
                loadAttendanceForDate(date, workerList)
            }
        }
    }

    private suspend fun loadAttendanceForDate(date: LocalDate, workerList: List<Worker>) {
        val dateString = date.format(DateTimeFormatter.ISO_LOCAL_DATE)
        val savedAttendance = repository.getAttendanceForDateSync(dateString)
        
        attendanceEditState.clear()
        
        workerList.forEach { worker ->
            val saved = savedAttendance.find { it.isciId == worker.id }
            if (saved != null) {
                attendanceEditState[worker.id] = saved
            } else {
                // Default unsaved empty attendance
                attendanceEditState[worker.id] = Attendance(
                    isciId = worker.id,
                    tarih = dateString,
                    geldi = false,
                    izinli = false,
                    kendisiGitti = false,
                    kendisiGeldi = false,
                    kendisiGittiGeldi = false
                )
            }
        }
    }

    fun updateAttendanceOption(workerId: Int, option: String, checked: Boolean) {
        val current = attendanceEditState[workerId] ?: return
        val updated = when (option) {
            "geldi" -> current.copy(geldi = checked)
            "izinli" -> current.copy(izinli = checked)
            "kendisiGitti" -> current.copy(kendisiGitti = checked)
            "kendisiGeldi" -> current.copy(kendisiGeldi = checked)
            "kendisiGittiGeldi" -> current.copy(kendisiGittiGeldi = checked)
            else -> current
        }
        attendanceEditState[workerId] = updated
    }

    fun setAllWorkersPresent() {
        attendanceEditState.keys.forEach { workerId ->
            val current = attendanceEditState[workerId] ?: return@forEach
            attendanceEditState[workerId] = current.copy(
                geldi = true,
                izinli = false,
                kendisiGitti = false,
                kendisiGeldi = false,
                kendisiGittiGeldi = false
            )
        }
    }

    fun setAllWorkersOnLeave() {
        attendanceEditState.keys.forEach { workerId ->
            val current = attendanceEditState[workerId] ?: return@forEach
            attendanceEditState[workerId] = current.copy(
                geldi = false,
                izinli = true,
                kendisiGitti = false,
                kendisiGeldi = false,
                kendisiGittiGeldi = false
            )
        }
    }

    fun saveCurrentAttendance(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val listToSave = attendanceEditState.values.toList()
            repository.saveAllAttendance(listToSave)
            onSuccess()
        }
    }

    // --- Entity Insertion Operations ---
    fun addWorker(name: String, phone: String, routeId: Int?, occupationId: Int?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.insertWorker(
                Worker(
                    adiSoyadi = name,
                    telefonu = phone,
                    guzergahId = routeId,
                    meslekId = occupationId
                )
            )
            onSuccess()
        }
    }

    fun addRoute(info: String, driverName: String, driverPhone: String, plate: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.insertRoute(
                Route(
                    guzergahBilgisi = info,
                    soforAdiSoyadi = driverName,
                    soforTelefonu = driverPhone,
                    aracPlakasi = plate
                )
            )
            onSuccess()
        }
    }

    fun addOccupation(name: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.insertOccupation(
                Occupation(
                    meslekAdi = name
                )
            )
            onSuccess()
        }
    }

    fun deleteWorker(worker: Worker, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteWorker(worker)
            onSuccess()
        }
    }

    fun deleteRoute(route: Route, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteRoute(route)
            onSuccess()
        }
    }

    fun deleteOccupation(occupation: Occupation, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.deleteOccupation(occupation)
            onSuccess()
        }
    }

    // --- Reset App Operation ---
    fun resetApp(onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.resetDatabase()
            // reload attendance for current date immediately
            loadAttendanceForDate(selectedAttendanceDate.value, emptyList())
            onSuccess()
        }
    }

    // --- Backup & Restore ---
    fun exportData(onResult: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val json = repository.exportBackup()
                onResult(json)
            } catch (e: Exception) {
                onResult(null)
            }
        }
    }

    fun importData(jsonString: String, onResult: (Boolean) -> Unit) {
        viewModelScope.launch {
            val success = repository.importBackup(jsonString)
            if (success) {
                // Refresh attendance state
                val currentWorkers = repository.allWorkers.first()
                loadAttendanceForDate(selectedAttendanceDate.value, currentWorkers)
            }
            onResult(success)
        }
    }

    // --- Raporlama (Reporting) Section ---
    val reportStartDate = MutableStateFlow(LocalDate.now().minusWeeks(1))
    val reportEndDate = MutableStateFlow(LocalDate.now())
    val reportSelectedRouteId = MutableStateFlow<Int?>(null) // null = Tüm Güzergahlar
    
    // Selected options map for the report filter
    val reportSelectedOptions = MutableStateFlow(
        mapOf(
            "Geldi" to true,
            "İzinli" to true,
            "Kendisi Gitti" to true,
            "Kendisi Geldi" to true,
            "Kendisi Gitti Geldi" to true
        )
    )

    fun toggleReportOption(option: String) {
        val current = reportSelectedOptions.value.toMutableMap()
        current[option] = !(current[option] ?: false)
        reportSelectedOptions.value = current
    }

    // Generated report state: Grouped by LocalDate
    private val _generatedReport = MutableStateFlow<Map<LocalDate, List<ReportRow>>>(emptyMap())
    val generatedReport: StateFlow<Map<LocalDate, List<ReportRow>>> = _generatedReport

    fun generateReport() {
        viewModelScope.launch {
            val startStr = reportStartDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            val endStr = reportEndDate.value.format(DateTimeFormatter.ISO_LOCAL_DATE)
            
            val attendanceRecords = repository.getAttendanceForDateRange(startStr, endStr).first()
            val workersList = repository.allWorkers.first()
            val routesList = repository.allRoutes.first()
            val occupationsList = repository.allOccupations.first()

            val routeFilterId = reportSelectedRouteId.value
            val optionsFilter = reportSelectedOptions.value

            val filteredMap = mutableMapOf<LocalDate, MutableList<ReportRow>>()

            attendanceRecords.forEach { record ->
                val worker = workersList.find { it.id == record.isciId } ?: return@forEach
                
                // Filter by Route if specified
                if (routeFilterId != null && worker.guzergahId != routeFilterId) {
                    return@forEach
                }

                // Check which options are recorded in this attendance
                val recordedStatuses = mutableListOf<String>()
                if (record.geldi) recordedStatuses.add("Geldi")
                if (record.izinli) recordedStatuses.add("İzinli")
                if (record.kendisiGitti) recordedStatuses.add("Kendisi Gitti")
                if (record.kendisiGeldi) recordedStatuses.add("Kendisi Geldi")
                if (record.kendisiGittiGeldi) recordedStatuses.add("Kendisi Gitti Geldi")

                // Filter by selected report options
                val matchedStatuses = recordedStatuses.filter { optionsFilter[it] == true }
                if (matchedStatuses.isEmpty() && recordedStatuses.isNotEmpty()) {
                    // None of the recorded statuses are checked in the report filter
                    return@forEach
                }
                
                // If the record has no status recorded but some filters are on, or if we filter out
                val statusText = if (matchedStatuses.isNotEmpty()) {
                    matchedStatuses.joinToString(", ")
                } else {
                    "" // nothing matches or is empty
                }

                if (statusText.isEmpty() && optionsFilter.values.any { it }) {
                    // Filters are selected but this worker has no checked statuses matching the active filters
                    return@forEach
                }

                val routeObj = routesList.find { it.id == worker.guzergahId }
                val routeName = routeObj?.guzergahBilgisi ?: "Güzergah Belirtilmemiş"
                val occObj = occupationsList.find { it.id == worker.meslekId }
                val occName = occObj?.meslekAdi ?: "Meslek Belirtilmemiş"

                val row = ReportRow(
                    workerName = worker.adiSoyadi,
                    workerPhone = worker.telefonu,
                    routeName = routeName,
                    occupationName = occName,
                    statusText = statusText
                )

                val recordDate = LocalDate.parse(record.tarih, DateTimeFormatter.ISO_LOCAL_DATE)
                val rows = filteredMap.getOrPut(recordDate) { mutableListOf() }
                rows.add(row)
            }

            // Sort report rows by worker name, and map keys (dates) will be naturally sorted when we use a sorted map
            val sortedMap = filteredMap.toSortedMap()
            sortedMap.keys.forEach { date ->
                sortedMap[date]?.sortBy { it.workerName }
            }

            _generatedReport.value = sortedMap
        }
    }
}
