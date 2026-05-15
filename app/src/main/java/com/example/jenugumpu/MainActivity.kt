package com.example.jenugumpu

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.room.Room
import com.example.jenugumpu.ui.theme.JenuGumpuTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class MainActivity : ComponentActivity() {
    private val db by lazy {
        Room.databaseBuilder(applicationContext, AppDatabase::class.java, "honey-db")
            .fallbackToDestructiveMigration()
            .build()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dao = db.honeyDao()
        setContent {
            JenuGumpuTheme {
                Surface(color = MaterialTheme.colorScheme.background) {
                    HomeScreen(dao)
                }
            }
        }
    }
}

@Composable
fun HomeScreen(dao: HoneyDao) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var showDialog by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var startDate by remember { mutableStateOf(0L) }
    var endDate by remember { mutableStateOf(Long.MAX_VALUE) }

    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val harvestList by dao.getAllHarvests().collectAsState(initial = emptyList())

    val filteredList = harvestList.filter {
        it.date in startDate..endDate &&
                (it.floralSource.contains(searchQuery, ignoreCase = true) ||
                        it.location.contains(searchQuery, ignoreCase = true))
    }

    val daysCount = if (startDate != 0L && endDate != Long.MAX_VALUE) {
        val diff = endDate - startDate
        (TimeUnit.MILLISECONDS.toDays(diff) + 1).coerceAtLeast(1)
    } else null

    val rangeValue = remember(filteredList) {
        filteredList.sumOf { h -> h.quantityKg * h.pricePerKg }.toInt()
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Color(0xFFFFB300)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Text("Jenu-Gumpu Dashboard", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFB300))

            Spacer(Modifier.height(12.dp))

            Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = if (daysCount == null) "Total Collective Value" else "Value for $daysCount Days", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1976D2))
                    Text("₹$rangeValue", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color(0xFF0D47A1))
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Search Source or Location...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                shape = MaterialTheme.shapes.medium,
                singleLine = true
            )

            Spacer(Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { showDatePicker(context, true) { startDate = it } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5))) {
                    Text(text = if (startDate == 0L) "From" else dateFormatter.format(Date(startDate)), color = Color.Black, fontSize = 11.sp)
                }
                Button(onClick = { showDatePicker(context, false) { endDate = it } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5))) {
                    Text(text = if (endDate == Long.MAX_VALUE) "To" else dateFormatter.format(Date(endDate)), color = Color.Black, fontSize = 11.sp)
                }
                IconButton(onClick = { startDate = 0L; endDate = Long.MAX_VALUE; searchQuery = "" }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.Red)
                }
            }

            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f).padding(top = 8.dp)) {
                items(filteredList) { harvest ->
                    ExpandableHarvestItem(
                        harvest = harvest,
                        // NEW: Pass the delete action to the card
                        onDelete = {
                            coroutineScope.launch {
                                dao.deleteHarvest(harvest)
                            }
                        }
                    )
                }
            }
        }
    }

    if (showDialog) {
        var selectedGrade by remember { mutableStateOf("Grade A") }
        var sourceInput by remember { mutableStateOf("") }
        var locationInput by remember { mutableStateOf("") }
        var quantityInput by remember { mutableStateOf("") }
        var priceInput by remember { mutableStateOf("600") }

        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Add New Harvest", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {

                    Text("Select Honey Grade:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        val grades = listOf("Grade A" to "600", "Grade B" to "450", "Grade C" to "300")
                        grades.forEach { (grade, defaultPrice) ->
                            val isSelected = selectedGrade == grade
                            Button(
                                onClick = {
                                    selectedGrade = grade
                                    priceInput = defaultPrice
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) Color(0xFFFFB300) else Color(0xFFE0E0E0),
                                    contentColor = if (isSelected) Color.Black else Color.DarkGray
                                ),
                                contentPadding = PaddingValues(horizontal = 4.dp),
                                modifier = Modifier.weight(1f).padding(horizontal = 2.dp)
                            ) {
                                Text(grade, fontSize = 12.sp)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = sourceInput,
                        onValueChange = { sourceInput = it },
                        label = { Text("Floral Source (e.g. Wildflower)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = locationInput,
                        onValueChange = { locationInput = it },
                        label = { Text("Location") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = quantityInput,
                            onValueChange = { quantityInput = it },
                            label = { Text("Qty (Kg)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = priceInput,
                            onValueChange = { priceInput = it },
                            label = { Text("Price (₹/Kg)") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val qty = quantityInput.toDoubleOrNull()
                        val price = priceInput.toDoubleOrNull() ?: 0.0

                        val combinedSource = if (sourceInput.isNotBlank()) "$selectedGrade - $sourceInput" else selectedGrade

                        if (combinedSource.isNotBlank() && locationInput.isNotBlank() && qty != null) {
                            coroutineScope.launch {
                                dao.insertHarvest(
                                    HoneyHarvest(
                                        floralSource = combinedSource,
                                        location = locationInput,
                                        quantityKg = qty,
                                        pricePerKg = price,
                                        date = System.currentTimeMillis()
                                    )
                                )
                                showDialog = false
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32))
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = Color.Gray)
                }
            }
        )
    }
}

fun showDatePicker(context: Context, isStart: Boolean, onDateSelected: (Long) -> Unit) {
    val calendar = Calendar.getInstance()
    DatePickerDialog(context, { _, year, month, day ->
        calendar.set(year, month, day)
        if (isStart) {
            calendar.set(Calendar.HOUR_OF_DAY, 0); calendar.set(Calendar.MINUTE, 0); calendar.set(Calendar.SECOND, 0)
        } else {
            calendar.set(Calendar.HOUR_OF_DAY, 23); calendar.set(Calendar.MINUTE, 59); calendar.set(Calendar.SECOND, 59)
        }
        onDateSelected(calendar.timeInMillis)
    }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).show()
}

@Composable
fun ExpandableHarvestItem(harvest: HoneyHarvest, onDelete: () -> Unit) { // NEW: Accepts the delete command
    var isExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { isExpanded = !isExpanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(harvest.floralSource, fontWeight = FontWeight.Bold)
                Text("₹${(harvest.quantityKg * harvest.pricePerKg).toInt()}", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
            }
            Text(harvest.location, style = MaterialTheme.typography.bodySmall, color = Color.Gray)

            AnimatedVisibility(visible = isExpanded) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    HorizontalDivider(thickness = 0.5.dp, color = Color.LightGray)
                    Text("Batch: #JG-${harvest.id}", color = Color(0xFF1976D2), style = MaterialTheme.typography.labelMedium)
                    Text("Quantity: ${harvest.quantityKg} Kg")
                    Text("Price Rate: ₹${harvest.pricePerKg} per Kg")
                    Text("Date: ${SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(harvest.date))}")
                    Text("Status: Authenticated Tribal Honey", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))

                    Spacer(modifier = Modifier.height(8.dp))

                    // NEW: Red Delete Button
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)), // Red color
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete", fontSize = 12.sp)
                    }
                }
            }
        }
    }
}