package com.example.spendwise.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.spendwise.model.Expense
import com.example.spendwise.ui.components.ExpenseItem
import com.example.spendwise.ui.theme.*
import com.google.firebase.auth.FirebaseUser
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun DashboardScreen(
    user: FirebaseUser? = null, 
    onScanClick: () -> Unit = {}, 
    onProfileClick: () -> Unit = {}
) {
    var showAllExpenses by remember { mutableStateOf(false) }
    
    val initialExpenses = listOf(
        Expense("1", "Big Bazaar", 3240.0, "24 Mar", "grocery", "Weekly groceries"),
        Expense("2", "Swiggy", 450.0, "23 Mar", "food", "Lunch delivery"),
        Expense("3", "Ola Cabs", 280.0, "23 Mar", "transport", "Office commute"),
        Expense("4", "Apollo Pharmacy", 860.0, "21 Mar", "health", "Monthly meds")
    )
    
    val moreExpenses = listOf(
        Expense("5", "Netflix", 649.0, "20 Mar", "entertainment", "Subscription"),
        Expense("6", "Zomato", 520.0, "19 Mar", "food", "Dinner"),
        Expense("7", "DMart", 1850.0, "17 Mar", "grocery", "Household items"),
        Expense("8", "Electricity Bill", 1200.0, "15 Mar", "utilities", "BSES"),
        Expense("9", "Myntra", 2999.0, "13 Mar", "shopping", "Clothes")
    )

    val displayExpenses = if (showAllExpenses) initialExpenses + moreExpenses else initialExpenses

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(24.dp))
            HeaderSection(onScanClick = onScanClick, onProfileClick = onProfileClick)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Dashboard Points (Stats Section)
            DashboardStatsCard()
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Monthly Budget Progress Point
            BudgetSummaryCard()
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Recent Expenses Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "Recent Expenses", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextColor)
                TextButton(onClick = { showAllExpenses = !showAllExpenses }) {
                    Text(
                        text = if (showAllExpenses) "Show Less" else "View All", 
                        fontSize = 12.sp, 
                        color = AccentColor
                    )
                }
            }
        }

        items(displayExpenses) { expense ->
            ExpenseItem(expense)
        }
        
        item {
            Spacer(modifier = Modifier.height(80.dp)) // Nav spacing
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeaderSection(onScanClick: () -> Unit, onProfileClick: () -> Unit) {
    var currentMonth by remember { mutableStateOf("March 2025") }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        val date = Date(it)
                        val formatter = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
                        currentMonth = formatter.format(date)
                    }
                    showDatePicker = false
                }) {
                    Text("OK", color = AccentColor)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel", color = Text2Color)
                }
            },
            colors = DatePickerDefaults.colors(containerColor = Bg2Color)
        ) {
            DatePicker(state = datePickerState)
        }
    }
    
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Dashboard",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextColor
            )
            Text(
                text = "$currentMonth · Smart Expense Tracker",
                fontSize = 13.sp,
                color = Text2Color
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            // Scan Button
            IconButton(
                onClick = onScanClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Bg2Color)
            ) {
                Icon(
                    imageVector = Icons.Default.PhotoCamera,
                    contentDescription = "Scan",
                    tint = Text2Color,
                    modifier = Modifier.size(20.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(12.dp))

            // Profile Section
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(AccentColor)
                    .clickable { onProfileClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun DashboardStatsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Bg2Color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatItemPoint("Total Spent", "₹12,228", modifier = Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(30.dp).padding(horizontal = 4.dp), color = Text3Color.copy(alpha = 0.2f))
            StatItemPoint("Txns", "15", modifier = Modifier.weight(0.7f))
            VerticalDivider(modifier = Modifier.height(30.dp).padding(horizontal = 4.dp), color = Text3Color.copy(alpha = 0.2f))
            StatItemPoint("Left", "₹12,772", modifier = Modifier.weight(1f))
            VerticalDivider(modifier = Modifier.height(30.dp).padding(horizontal = 4.dp), color = Text3Color.copy(alpha = 0.2f))
            StatItemPoint("Daily", "₹394", modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun StatItemPoint(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label.uppercase(), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Text2Color, letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = value, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = TextColor)
    }
}

@Composable
fun BudgetSummaryCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Bg2Color),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("MONTHLY BUDGET", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Text2Color)
                Text("₹12,228 / ₹25,000", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextColor)
            }
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { 0.49f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = GreenColor,
                trackColor = Bg3Color
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(), 
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("49% of budget used", fontSize = 10.sp, color = GreenColor)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Good standing", fontSize = 10.sp, color = Text2Color)
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = GreenColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
