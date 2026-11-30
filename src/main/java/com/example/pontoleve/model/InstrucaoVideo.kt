package com.example.pontoleve.model
import android.net.Uri

data class InstrucaoVideo(
    val id: Long,
    val categoria: String,
    val titulo: String,
    val ingredientes: String,
    val comoFazer: String,
    val descricaoInstrucoes: String = "",
    val uriVideo: Uri? = null
)
