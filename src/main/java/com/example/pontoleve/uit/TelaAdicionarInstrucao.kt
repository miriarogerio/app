package com.example.pontoleve.uit

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.test.espresso.base.Default
import com.example.pontoleve.model.InstrucaoVideo
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.VideoLibrary



@Composable
fun TelaAdicionarInstrucao(
    modifier: Modifier = Modifier
) {
    var titulo by remember { mutableStateOf("") }
    var descricaoInstrucoes by remember { mutableStateOf("") }
    var uriVideoSelecionado by remember { mutableStateOf<Uri?>(null) }
    var mensagemErro by remember { mutableStateOf<String?>(null) }

    val listaInstrucoes = remember { mutableStateListOf<InstrucaoVideo>() }

    // Abre o seletor de arquivos para escolher um vídeo
    val seletorDeVideo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            uriVideoSelecionado = uri
            mensagemErro = null
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Nova Instrução com Vídeo",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = {
                            titulo = it
                            mensagemErro = null
                        },
                        label = { Text("Título da instrução") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = descricaoInstrucoes,
                        onValueChange = {
                            descricaoInstrucoes = it
                            mensagemErro = null
                        },
                        label = { Text("Passo a passo / Instruções") },
                        minLines = 4,
                        maxLines = 8,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = { seletorDeVideo.launch("video/*") },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Default.VideoLibrary,
                            contentDescription = "Selecionar vídeo"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (uriVideoSelecionado != null) {
                                "Trocar vídeo selecionado"
                            } else {
                                "Adicionar vídeo"
                            }
                        )
                    }

                    uriVideoSelecionado?.let { uri ->
                        Text(
                            text = "Vídeo pronto para envio:",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        ReprodutorVideo(uriVideo = uri)
                    }

                    mensagemErro?.let { erro ->
                        Text(
                            text = erro,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Button(
                        onClick = {
                            when {
                                titulo.isBlank() -> {
                                    mensagemErro = "Informe o título da instrução."
                                }
                                descricaoInstrucoes.isBlank() -> {
                                    mensagemErro = "Escreva as instruções antes de salvar."
                                }
                                else -> {
                                    listaInstrucoes.add(
                                        0,
                                        InstrucaoVideo(
                                            id = System.currentTimeMillis(),
                                            titulo = titulo.trim(),
                                            descricaoInstrucoes = descricaoInstrucoes.trim(),
                                            uriVideo = uriVideoSelecionado
                                        )
                                    )
                                    titulo = ""
                                    descricaoInstrucoes = ""
                                    uriVideoSelecionado = null
                                    mensagemErro = null
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Salvar instrução")
                    }
                }
            }
        }

        if (listaInstrucoes.isNotEmpty()) {
            item {
                Text(
                    text = "Instruções adicionadas (${listaInstrucoes.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        items(listaInstrucoes, key = { it.id }) { itemInstrucao ->
            CartaoInstrucaoSalva(item = itemInstrucao)
        }
    }
}

class Icons(imageVector: Any, contentDescription: Nothing?) {
    class Default(imageVector: Any, contentDescription: Nothing?) {

    }

}

@Composable
private fun CartaoInstrucaoSalva(
    item: InstrucaoVideo
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.titulo,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = item.descricaoInstrucoes,
                style = MaterialTheme.typography.bodyMedium
            )

            item.uriVideo?.let { uri ->
                Spacer(modifier = Modifier.height(4.dp))
                ReprodutorVideo(uriVideo = uri)
            }
        }
    }
}
