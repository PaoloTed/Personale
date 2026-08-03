package com.example.calisthenicsapp.ui.programs

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*

import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.IconButton
import com.example.calisthenicsapp.ui.components.RadarChart
import com.example.calisthenicsapp.data.entities.SavedExercise

import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.calisthenicsapp.data.entities.WorkoutExercise
import com.example.calisthenicsapp.ui.theme.*
import com.example.calisthenicsapp.viewmodel.CalisthenicsViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgramDetailScreen(
    viewModel: CalisthenicsViewModel,
    programId: Long,
    onStartWorkout: () -> Unit
) {
    val exercisesFlow by viewModel.getExercisesForProgram(programId).collectAsState(initial = emptyList())
    val savedExercises by viewModel.savedExercises.collectAsState()
    
    // Local state for drag and drop
    var exercises by remember { mutableStateOf(exercisesFlow) }
    LaunchedEffect(exercisesFlow) {
        exercises = exercisesFlow
    }

    var showAddExerciseDialog by remember { mutableStateOf(false) }
    var exerciseToEdit by remember { mutableStateOf<WorkoutExercise?>(null) }
    
    val haptic = LocalHapticFeedback.current
    val coroutineScope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var draggedDistance by remember { mutableStateOf(0f) }
    var draggedItemIndex by remember { mutableStateOf<Int?>(null) }
    var initiallyDraggedElement by remember { mutableStateOf<Int?>(null) }
    var overscrollJob by remember { mutableStateOf<Job?>(null) }

    if (showAddExerciseDialog || exerciseToEdit != null) {
        AddExerciseDialog(
            initialExercise = exerciseToEdit,
            savedExercises = savedExercises,
            onDismiss = { 
                showAddExerciseDialog = false 
                exerciseToEdit = null
            },
            onConfirm = { name, sets, reps, weight, rest, muscleGroup, notes ->
                if (exerciseToEdit != null) {
                    viewModel.updateExercise(exerciseToEdit!!.copy(
                        exerciseName = name, sets = sets, repsTarget = reps, 
                        weightTarget = weight, restTimeSeconds = rest,
                        muscleGroup = muscleGroup, notes = notes
                    ))
                } else {
                    viewModel.addExerciseToProgram(
                        programId, name, sets, reps, weight, rest, 
                        orderIndex = exercises.size, muscleGroup = muscleGroup, notes = notes
                    )
                }
                showAddExerciseDialog = false
                exerciseToEdit = null
            },
            onSaveExercise = { n, mg, notes -> viewModel.insertSavedExercise(n, mg, notes) }
        )
    }

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = { Text("Esercizi", fontWeight = FontWeight.Bold, color = TextWhite) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DarkBackground)
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                FloatingActionButton(
                    onClick = { showAddExerciseDialog = true },
                    containerColor = CardBackground,
                    contentColor = NeonPurple
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Aggiungi Esercizio")
                }
                
                ExtendedFloatingActionButton(
                    onClick = onStartWorkout,
                    containerColor = NeonLime,
                    contentColor = DarkBackground,
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    text = { Text("Start Workout", fontWeight = FontWeight.Bold) }
                )
            }
        }
    ) { paddingValues ->
        if (exercises.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                Text("Nessun esercizio. Aggiungine uno con il tasto +", color = TextGray)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Radar Chart
                if (exercises.isNotEmpty()) {
                    item {
                        val muscleData = exercises.groupBy { it.muscleGroup }
                                                  .mapValues { it.value.size.toFloat() }
                        // Ensure all basic groups are present even if 0
                        val allGroups = listOf("Petto", "Dorso", "Spalle", "Bicipiti", "Tricipiti", "Addome", "Gambe", "Skill", "Cardio", "Altro")
                        val fullData = allGroups.associateWith { muscleData[it] ?: 0f }
                        val maxVal = fullData.values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
                        
                        RadarChart(
                            data = fullData,
                            modifier = Modifier.fillMaxWidth().height(250.dp),
                            maxValue = maxVal
                        )
                    }
                }
                
                itemsIndexed(exercises, key = { _, ex -> ex.id }) { index, exercise ->
                    val dismissState = rememberDismissState(
                        confirmValueChange = { dismissValue ->
                            when (dismissValue) {
                                DismissValue.DismissedToStart -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.deleteExercise(exercise)
                                    true
                                }
                                DismissValue.DismissedToEnd -> {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    exerciseToEdit = exercise
                                    false 
                                }
                                else -> false
                            }
                        }
                    )
                    
                    val isDragged = draggedItemIndex == index
                    val zIndex = if (isDragged) 1f else 0f
                    val translationY = if (isDragged) draggedDistance else 0f
                    
                    SwipeToDismiss(
                        state = dismissState,
                        modifier = Modifier
                            .zIndex(zIndex)
                            .graphicsLayer {
                                this.translationY = translationY
                            }
                            // Custom Pointer Input for Drag & Drop
                            .pointerInput(Unit) {
                                detectDragGesturesAfterLongPress(
                                    onDragStart = { offset ->
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        draggedItemIndex = index
                                        initiallyDraggedElement = index
                                        draggedDistance = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        draggedDistance += dragAmount.y
                                        
                                        val currentDraggedIndex = draggedItemIndex ?: return@detectDragGesturesAfterLongPress
                                        val currentItemInfo = listState.layoutInfo.visibleItemsInfo.find { it.index == currentDraggedIndex }
                                        
                                        if (currentItemInfo != null) {
                                            val startOffset = currentItemInfo.offset + draggedDistance
                                            val endOffset = startOffset + currentItemInfo.size
                                            
                                            // Find if we hover over another item
                                            val targetItem = listState.layoutInfo.visibleItemsInfo.find { item ->
                                                item.index != currentDraggedIndex && 
                                                startOffset < item.offset + item.size / 2 &&
                                                endOffset > item.offset + item.size / 2
                                            }
                                            
                                            if (targetItem != null) {
                                                val targetIndex = targetItem.index
                                                val newList = exercises.toMutableList()
                                                val itemToMove = newList.removeAt(currentDraggedIndex)
                                                newList.add(targetIndex, itemToMove)
                                                exercises = newList
                                                draggedItemIndex = targetIndex
                                                // Adjust drag distance
                                                draggedDistance += currentItemInfo.offset - targetItem.offset
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            }
                                        }
                                    },
                                    onDragEnd = {
                                        draggedItemIndex = null
                                        initiallyDraggedElement = null
                                        draggedDistance = 0f
                                        // Save new order to DB
                                        viewModel.reorderExercises(exercises)
                                    },
                                    onDragCancel = {
                                        draggedItemIndex = null
                                        initiallyDraggedElement = null
                                        draggedDistance = 0f
                                    }
                                )
                            },
                        background = {
                            val direction = dismissState.dismissDirection
                            val color by animateColorAsState(
                                when (dismissState.targetValue) {
                                    DismissValue.Default -> Color.Transparent
                                    DismissValue.DismissedToEnd -> NeonLime
                                    DismissValue.DismissedToStart -> Color(0xFFFF5252)
                                }, label = ""
                            )
                            val alignment = when (direction) {
                                DismissDirection.StartToEnd -> Alignment.CenterStart
                                DismissDirection.EndToStart -> Alignment.CenterEnd
                                else -> Alignment.Center
                            }
                            val icon = when (direction) {
                                DismissDirection.StartToEnd -> Icons.Default.Edit
                                DismissDirection.EndToStart -> Icons.Default.Delete
                                else -> Icons.Default.Delete
                            }
                            val iconColor = when (direction) {
                                DismissDirection.StartToEnd -> DarkBackground
                                DismissDirection.EndToStart -> TextWhite
                                else -> TextWhite
                            }
                            val scale by animateFloatAsState(
                                if (dismissState.targetValue == DismissValue.Default) 0.75f else 1f,
                                label = ""
                            )
                            
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(color, RoundedCornerShape(24.dp))
                                    .padding(horizontal = 24.dp),
                                contentAlignment = alignment
                            ) {
                                if (direction != null) {
                                    Icon(
                                        icon,
                                        contentDescription = null,
                                        modifier = Modifier.scale(scale),
                                        tint = iconColor
                                    )
                                }
                            }
                        },
                        dismissContent = {
                            ExerciseCard(exercise, isDragged)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: WorkoutExercise, isDragged: Boolean = false) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = if (isDragged) CardNeonPurple else CardNeonPurple.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDragged) 8.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = exercise.exerciseName, 
                style = MaterialTheme.typography.titleMedium,
                color = DarkBackground,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(), 
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                InfoBadge(label = "Sets", value = exercise.sets.toString())
                InfoBadge(label = "Reps", value = exercise.repsTarget.toString())
                InfoBadge(label = "Weight", value = "+${exercise.weightTarget}kg")
                InfoBadge(label = "Rest", value = "${exercise.restTimeSeconds}s")
                InfoBadge(label = "Type", value = exercise.muscleGroup)
            }
        }
    }
}

@Composable
fun InfoBadge(label: String, value: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(DarkBackground.copy(alpha = 0.1f))
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(text = value, fontWeight = FontWeight.ExtraBold, color = DarkBackground)
        Text(text = label, fontSize = 10.sp, color = DarkBackground.copy(alpha = 0.7f))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExerciseDialog(
    initialExercise: WorkoutExercise? = null,
    savedExercises: List<SavedExercise>,
    onDismiss: () -> Unit, 
    onConfirm: (name: String, sets: Int, reps: Int, weight: Float, rest: Int, muscleGroup: String, notes: String) -> Unit,
    onSaveExercise: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialExercise?.exerciseName ?: "") }
    var sets by remember { mutableStateOf(initialExercise?.sets?.toString() ?: "3") }
    var reps by remember { mutableStateOf(initialExercise?.repsTarget?.toString() ?: "10") }
    var weight by remember { mutableStateOf(initialExercise?.weightTarget?.toString() ?: "0.0") }
    var rest by remember { mutableStateOf(initialExercise?.restTimeSeconds?.toString() ?: "90") }
    var muscleGroup by remember { mutableStateOf(initialExercise?.muscleGroup ?: "Altro") }
    var notes by remember { mutableStateOf(initialExercise?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardBackground,
        titleContentColor = TextWhite,
        textContentColor = TextWhite,
        title = { Text(if (initialExercise == null) "Aggiungi Esercizio" else "Modifica Esercizio") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                var expanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = !expanded }
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { 
                            name = it
                            expanded = true
                        },
                        label = { Text("Nome Esercizio", color = TextGray) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        colors = TextFieldDefaults.outlinedTextFieldColors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = TextGray,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite
                        ),
                        trailingIcon = {
                            val isExisting = savedExercises.any { it.name.equals(name, ignoreCase = true) }
                            if (name.isNotBlank() && !isExisting) {
                                IconButton(onClick = { 
                                    onSaveExercise(name, muscleGroup, notes)
                                    expanded = false
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = "Salva", tint = NeonLime)
                                }
                            } else {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            }
                        }
                    )
                    val filtered = savedExercises.filter { it.name.contains(name, ignoreCase = true) }
                    if (filtered.isNotEmpty()) {
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            filtered.forEach { savedEx ->
                                DropdownMenuItem(
                                    text = { Text(savedEx.name) },
                                    onClick = {
                                        name = savedEx.name
                                        muscleGroup = savedEx.muscleGroup
                                        notes = savedEx.notes
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomTextField("Serie", sets, Modifier.weight(1f), true) { sets = it }
                    CustomTextField("Ripetizioni", reps, Modifier.weight(1f), true) { reps = it }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomTextField("Zavorra (kg)", weight, Modifier.weight(1f), true) { weight = it }
                    CustomTextField("Recupero (s)", rest, Modifier.weight(1f), true) { rest = it }
                }
                
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Nota (opzionale)", color = TextGray) },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = TextGray,
                        focusedTextColor = TextWhite,
                        unfocusedTextColor = TextWhite
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Gruppo Muscolare", color = TextWhite, fontSize = 14.sp)
                val muscleGroups = listOf("Petto", "Dorso", "Spalle", "Bicipiti", "Tricipiti", "Addome", "Gambe", "Skill", "Cardio", "Altro")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(muscleGroups) { group ->
                        val isSelected = group == muscleGroup
                        FilterChip(
                            selected = isSelected,
                            onClick = { muscleGroup = group },
                            label = { Text(group, color = if (isSelected) DarkBackground else TextWhite) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NeonLime,
                                containerColor = CardBackground
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { 
                    val s = sets.toIntOrNull() ?: 3
                    val r = reps.toIntOrNull() ?: 10
                    val w = weight.toFloatOrNull() ?: 0f
                    val re = rest.toIntOrNull() ?: 90
                    if(name.isNotBlank()) {
                        onSaveExercise(name, muscleGroup, notes)
                        onConfirm(name, s, r, w, re, muscleGroup, notes)
                    } 
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = DarkBackground)
            ) {
                Text("Salva")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annulla", color = NeonLime)
            }
        }
    )
}

@Composable
fun CustomTextField(
    label: String, 
    value: String, 
    modifier: Modifier = Modifier, 
    isNumber: Boolean = false, 
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextGray) },
        modifier = modifier,
        keyboardOptions = if (isNumber) KeyboardOptions(keyboardType = KeyboardType.Number) else KeyboardOptions.Default,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextWhite,
            unfocusedTextColor = TextWhite,
            focusedBorderColor = NeonLime,
            unfocusedBorderColor = TextGray
        )
    )
}
