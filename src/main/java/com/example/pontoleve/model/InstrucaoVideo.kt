package com.example.pontoleve.model
import android.net.Uri

data class InstrucaoVideo (
    val id: Long,
    val titulo: String,
    val descricaoInstrucoes: String,
    val uriVideo: Uri?
)
