package com.example.pontoleve.ui.theme.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.pontoleve.viewmodel.RecipeUiState
import com.exemplo.receitas.model.MealCategory
import com.exemplo.receitas.model.Recipe
import java.io.File

private val AccentRed = Color(0xFFE53935)
private val SoftBorderRed = Color(0xFFE58A8A)
private val SoftButtonBg = Color(0xFFFDE2DF)
private val DrawerGray = Color(0xFFAEAEAE)

@Composable
private fun TopBrandHeader(
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Default.Menu,
                    contentDescription = "Menu de filtros",
                    tint = Color.Black
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            // Marca circular estilizada do topo
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .border(3.dp, Color(0xFFF6A26B), RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "G",
                    color = Color(0xFFF6A26B),
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.width(48.dp))
        }
    }
}

@Composable
private fun BottomBackBar(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        IconButton(onClick = onBackClick) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Voltar",
                tint = AccentRed,
                modifier = Modifier.size(34.dp)
            )
        }
    }
}

private fun createTempVideoUri(context: Context): Uri {
    val videoDir = File(context.cacheDir, "videos").apply { mkdirs() }
    val videoFile = File(videoDir, "receita_${System.currentTimeMillis()}.mp4")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        videoFile
    )
}

/**
 * Tela 1 e 2 do Figma: Cadastro de receita + Gravação de vídeo + Salvar / Confirmação
 */
@Composable
fun AddRecipeScreen(
    uiState: RecipeUiState,
    onCategorySelected: (MealCategory) -> Unit,
    onTitleChanged: (String) -> Unit,
    onIngredientsChanged: (String) -> Unit,
    onPreparationChanged: (String) -> Unit,
    onVideoRecorded: (String?) -> Unit,
    onSaveClick: () -> Unit,
    onExploreNewRecipesClick: () -> Unit,
    onOpenFiltersClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var pendingVideoUri by remember { mutableStateOf<Uri?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    val captureVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success) {
            onVideoRecorded(pendingVideoUri?.toString())
        }
    }

    val startRecordingVideo = {
        val uri = createTempVideoUri(context)
        pendingVideoUri = uri
        captureVideoLauncher.launch(uri)
    }

    if (uiState.recipeSavedSuccess) {
        // Tela de confirmação ("RECEITA SALVA")
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TopBrandHeader(onMenuClick = onOpenFiltersClick)
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "VÍDEO",
                fontSize = 12.sp,
                modifier = Modifier
                    .align(Alignment.Start)
                    .padding(bottom = 6.dp)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFECECEC))
                    .clickable {
                        uiState.videoUri?.let { uriStr ->
                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                setDataAndType(Uri.parse(uriStr), "video/*")
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(intent)
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproduzir vídeo",
                        tint = Color(0xFFF6A26B),
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
            Text(
                text = "RECEITA SALVA",
                color = AccentRed,
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(20.dp))
            OutlinedButton(
                onClick = onExploreNewRecipesClick,
                border = BorderStroke(1.dp, SoftBorderRed),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(
                    text = "EXPLORAR NOVAS RECEITAS",
                    color = AccentRed,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBrandHeader(onMenuClick = onOpenFiltersClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            // Ícone de câmera com "+" para filmar receita
            IconButton(
                onClick = startRecordingVideo,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.AddAPhoto,
                    contentDescription = "Filmar receita",
                    tint = Color.Black,
                    modifier = Modifier.size(32.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Seletor de Categoria
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .border(1.dp, SoftBorderRed)
                        .clickable { categoryDropdownExpanded = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CATEGORIA",
                        color = Color.DarkGray,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    VerticalDivider(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 4.dp),
                        color = SoftBorderRed
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Escolher categoria",
                        tint = AccentRed
                    )
                }

                DropdownMenu(
                    expanded = categoryDropdownExpanded,
                    onDismissRequest = { categoryDropdownExpanded = false }
                ) {
                    MealCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.label) },
                            onClick = {
                                onCategorySelected(cat)
                                categoryDropdownExpanded = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Selecionada: ${uiState.category.label}",
                fontSize = 12.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "NOME DO PRATO", color = Color.Gray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.title,
                onValueChange = onTitleChanged,
                singleLine = true,
                placeholder = { Text("Ex: OVO FRITO") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftBorderRed,
                    unfocusedBorderColor = SoftBorderRed
                ),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "INGREDIENTES", color = Color.Gray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.ingredientsText,
                onValueChange = onIngredientsChanged,
                minLines = 4,
                placeholder = { Text("Um ingrediente por linha...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftBorderRed,
                    unfocusedBorderColor = SoftBorderRed
                ),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "MODO DE PREPARO", color = Color.Gray, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = uiState.preparation,
                onValueChange = onPreparationChanged,
                minLines = 5,
                placeholder = { Text("Descreva o passo a passo...") },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SoftBorderRed,
                    unfocusedBorderColor = SoftBorderRed
                ),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "VÍDEO", fontSize = 12.sp, color = Color.Black)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color(0xFFEEEEEE))
                    .border(1.dp, SoftBorderRed)
                    .clickable { startRecordingVideo() },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Gravar vídeo",
                        tint = AccentRed,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = if (uiState.videoUri != null) "Vídeo gravado com sucesso!" else "Toque para filmar a receita",
                        color = Color.DarkGray,
                        fontSize = 13.sp
                    )
                }
            }

            if (uiState.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = uiState.errorMessage,
                    color = AccentRed,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            OutlinedButton(
                onClick = onSaveClick,
                enabled = !uiState.isSaving,
                border = BorderStroke(1.dp, AccentRed),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(
                        text = "SALVAR",
                        color = AccentRed,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        BottomBackBar(onBackClick = onBackClick)
    }
}

/**
 * Tela 3 do Figma: Menu de categorias ("BUSCAR POR") + botão "ADICIONAR RECEITA"
 */
@Composable
fun CategoryHomeScreen(
    onCategoryClick: (MealCategory) -> Unit,
    onAddRecipeClick: () -> Unit,
    onOpenFiltersClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val topRow = listOf(MealCategory.CAFE_DA_MANHA, MealCategory.ALMOCO)
    val bottomRow = listOf(MealCategory.LANCHE, MealCategory.JANTA)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp)
    ) {
        TopBrandHeader(onMenuClick = onOpenFiltersClick)

        Text(
            text = "BUSCAR POR",
            color = Color.Gray,
            fontSize = 12.sp,
            modifier = Modifier.padding(top = 8.dp, bottom = 12.dp)
        )

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            listOf(topRow, bottomRow).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    rowItems.forEach { category ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(135.dp)
                                .border(1.5.dp, AccentRed)
                                .clickable { onCategoryClick(category) }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category.label,
                                color = Color.DarkGray,
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onAddRecipeClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftButtonBg,
                    contentColor = AccentRed
                ),
                border = BorderStroke(1.dp, SoftBorderRed),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "ADICIONAR RECEITA",
                    fontWeight = FontWeight.Medium
                )
            }
        }

        BottomBackBar(onBackClick = onBackClick)
    }
}

/**
 * Telas 4, 5 e 6 do Figma: Busca por palavra-chave, gaveta lateral de FILTROS e resultados
 */
@Composable
fun SearchRecipesScreen(
    uiState: RecipeUiState,
    onSearchCategoryChanged: (MealCategory) -> Unit,
    onQueryChanged: (String) -> Unit,
    onSearchClick: () -> Unit,
    onToggleFilterDrawer: (Boolean) -> Unit,
    onMaxCaloriesChanged: (String) -> Unit,
    onToggleSemTempero: (String) -> Unit,
    onToggleIntolerancia: (String) -> Unit,
    onRecipeClick: (Recipe) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    var categoryMenuOpen by remember { mutableStateOf(false) }

    val temperoOptions = listOf("SAL", "ALHO", "CEBOLA", "CHEIRO_VERDE")
    val intoleranciaOptions = listOf("LACTOSE", "GLÚTEN", "FRUTOSE", "CAFEINA")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            TopBrandHeader(onMenuClick = { onToggleFilterDrawer(true) })

            // Caixa de categoria selecionada (ex: CAFÉ DA MANHÃ)
            Box(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .border(1.dp, SoftBorderRed)
                        .clickable { categoryMenuOpen = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.filter.category?.label ?: "TODAS",
                        color = AccentRed,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Alterar categoria",
                        tint = AccentRed
                    )
                }

                DropdownMenu(
                    expanded = categoryMenuOpen,
                    onDismissRequest = { categoryMenuOpen = false }
                ) {
                    MealCategory.entries.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat.label) },
                            onClick = {
                                onSearchCategoryChanged(cat)
                                categoryMenuOpen = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Campo de busca com lupa
            TextField(
                value = uiState.filter.query,
                onValueChange = onQueryChanged,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Buscar",
                        tint = Color.Black
                    )
                },
                placeholder = { Text("Ex: ovos", textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                singleLine = true,
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedIndicatorColor = Color.DarkGray,
                    unfocusedIndicatorColor = Color.DarkGray
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isSearching) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color.Black,
                        trackColor = Color.LightGray,
                        strokeWidth = 5.dp,
                        modifier = Modifier.size(64.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    if (uiState.searchResults.isEmpty()) {
                        item {
                            Text(
                                text = "Nenhuma receita encontrada com esses filtros.",
                                color = Color.Gray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp)
                            )
                        }
                    }

                    items(uiState.searchResults, key = { it.id }) { recipe ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onRecipeClick(recipe) },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = recipe.title,
                                color = Color.Gray,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(175.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFE6E6E6)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.Black),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Assistir vídeo",
                                        tint = Color.Gray,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }

                            // Ícones inferiores da receita (comentário, baixar, curtir, salvar)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, end = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End)
                            ) {
                                Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                                Icon(Icons.Outlined.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onSearchClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SoftButtonBg,
                    contentColor = AccentRed
                ),
                border = BorderStroke(1.dp, SoftBorderRed),
                shape = RoundedCornerShape(0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 24.dp)
            ) {
                Text(text = "BUSCAR", fontWeight = FontWeight.Medium)
            }

            BottomBackBar(onBackClick = onBackClick)
        }

        // Gaveta lateral cinza ("FILTROS") conforme o Figma
        if (uiState.isFilterDrawerOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable { onToggleFilterDrawer(false) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(0.68f)
                        .background(DrawerGray)
                        .clickable(enabled = false) {}
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onToggleFilterDrawer(false) }) {
                            Icon(Icons.Default.Menu, contentDescription = "Fechar filtros", tint = Color.Black)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "FILTROS", fontSize = 13.sp, color = Color.DarkGray)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "CALORIAS", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = uiState.filter.maxCalories?.toString() ?: "",
                        onValueChange = onMaxCaloriesChanged,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = AccentRed,
                            unfocusedBorderColor = AccentRed
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "SEM TEMPERO", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    val temperoOptions = listOf(
                        "Sal",
                        "Pimenta",
                        "Orégano",
                        "Alho",
                        "Cebola"
                    )
                    temperoOptions.forEach { item ->

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleSemTempero(item) }
                        ) {
                            Text(
                                text = item,
                                fontSize = 14.sp
                            )
                            Checkbox(
                                checked = item in uiState.filter.semTempero,
                                onCheckedChange = { onToggleSemTempero(item) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFB34A4A),
                                    uncheckedColor = AccentRed
                                )
                            )
                            Text(text = item, fontSize = 13.sp)
                        }
                    }


                    Spacer(modifier = Modifier.height(12.dp))
                    Text(text = "INTOLERANCIA", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    intoleranciaOptions.forEach { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onToggleIntolerancia(item) }
                        ) {
                            Checkbox(
                                checked = item in uiState.filter.intolerancias,
                                onCheckedChange = { onToggleIntolerancia(item) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Color(0xFFB34A4A),
                                    uncheckedColor = AccentRed
                                )
                            )
                            Text(text = item, fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onSearchClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFC85A5A),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .width(120.dp)
                    ) {
                        Text(text = "SALVAR")
                    }
                }
            }
        }
    }
}

/**
 * Tela 7 do Figma: Detalhes completos da receita (Vídeo, INGREDIENTES e MODO DE PREPARO)
 */
@Composable
fun RecipeDetailScreen(
    recipe: Recipe,
    onOpenFiltersClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopBrandHeader(onMenuClick = onOpenFiltersClick)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(185.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFE6E6E6)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Reproduzir vídeo",
                        tint = Color.Gray,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "INGREDIENTES", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorderRed)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                recipe.ingredients.forEach { ing ->
                    Row(verticalAlignment = Alignment.Top) {
                        Text(text = "•  ", fontWeight = FontWeight.Bold)
                        Text(text = ing, fontSize = 13.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "MODO DE PREPARO", color = Color.Gray, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SoftBorderRed)
                    .padding(14.dp)
            ) {
                Text(text = recipe.preparation, fontSize = 13.sp, lineHeight = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        BottomBackBar(onBackClick = onBackClick)
    }
}