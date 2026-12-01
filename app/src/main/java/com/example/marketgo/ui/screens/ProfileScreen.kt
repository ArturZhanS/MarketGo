package com.example.marketgo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.marketgo.ui.components.ProfileMenuItem
import com.example.marketgo.ui.components.SettingSwitchItem
import com.example.marketgo.ui.theme.MarketGoTheme
import com.example.marketgo.viewmodel.MarketViewModel

@Composable
fun ProfileScreen(
    viewModel: MarketViewModel,
    onHistoryClick: () -> Unit
) {
    val orders by viewModel.orders.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsState()

    ProfileScreenContent(
        ordersCount = orders.size,
        isDarkTheme = isDarkTheme,
        notificationsEnabled = notificationsEnabled,
        onDarkThemeChange = viewModel::setDarkTheme,
        onNotificationsChange = viewModel::setNotificationsEnabled,
        onHistoryClick = onHistoryClick
    )
}

@Composable
fun ProfileScreenContent(
    ordersCount: Int,
    isDarkTheme: Boolean,
    notificationsEnabled: Boolean,
    onDarkThemeChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onHistoryClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Profile",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Market Go customer",
                style = MaterialTheme.typography.titleLarge
            )
        }
        Spacer(modifier = Modifier.height(32.dp))
        ProfileMenuItem(
            icon = Icons.Filled.History,
            title = "Purchase history",
            subtitle = if (ordersCount == 1) "1 purchase" else "$ordersCount purchases",
            onClick = onHistoryClick
        )
        Spacer(modifier = Modifier.height(12.dp))
        SettingSwitchItem(
            icon = Icons.Filled.Notifications,
            title = "Notifications",
            subtitle = if (notificationsEnabled) {
                "Reminder if you leave items in the basket"
            } else {
                "Reminders are turned off"
            },
            checked = notificationsEnabled,
            onCheckedChange = onNotificationsChange
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingSwitchItem(
            icon = Icons.Filled.DarkMode,
            title = "Dark theme",
            subtitle = "Remembered after you close the app",
            checked = isDarkTheme,
            onCheckedChange = onDarkThemeChange
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
fun ProfileScreenPreview() {
    MarketGoTheme {
        ProfileScreenContent(
            ordersCount = 2,
            isDarkTheme = false,
            notificationsEnabled = true,
            onDarkThemeChange = {},
            onNotificationsChange = {},
            onHistoryClick = {}
        )
    }
}