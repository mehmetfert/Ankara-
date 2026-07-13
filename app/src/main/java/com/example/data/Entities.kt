package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class Route(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val guzergahBilgisi: String,
    val soforAdiSoyadi: String,
    val soforTelefonu: String,
    val aracPlakasi: String
)

@Entity(tableName = "occupations")
data class Occupation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val meslekAdi: String
)

@Entity(tableName = "workers")
data class Worker(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val adiSoyadi: String,
    val telefonu: String,
    val guzergahId: Int? = null,
    val meslekId: Int? = null
)

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val isciId: Int,
    val tarih: String, // format "yyyy-MM-dd"
    val geldi: Boolean = false,
    val izinli: Boolean = false,
    val kendisiGitti: Boolean = false,
    val kendisiGeldi: Boolean = false,
    val kendisiGittiGeldi: Boolean = false
)
