package com.camiguinmarket.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send

import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.camiguinmarket.app.data.model.Thread
import com.camiguinmarket.app.state.MarketViewModel
import com.camiguinmarket.app.ui.theme.*

@Composable
fun MessagesDialog(vm: MarketViewModel) {
    var input by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = { vm.showMessagesModal = false },
        title = { Text("Camiguin Market Messages", fontWeight = FontWeight.Bold) },
        text = {
            Row(Modifier.fillMaxWidth().height(400.dp)) {
                // thread list
                LazyColumn(Modifier.weight(0.4f)) {
                    items(vm.threads) { t ->
                        val selected = t.id == vm.activeThreadId
                        Surface(
                            onClick = { vm.selectThread(t.id) },
                            color = if (selected) Lagoon50 else Color.Transparent,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                    Text(t.partner, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    if (t.unread) Box(Modifier.size(6.dp).background(Lanzones500, shape = androidx.compose.foundation.shape.CircleShape))
                                }
                                Text(t.subject, fontSize = 10.sp, color = Lagoon700)
                                val last = t.messages.lastOrNull()
                                if (last != null) Text(last.text, fontSize = 10.sp, color = Slate500, maxLines = 1)
                            }
                        }
                    }
                }
                HorizontalDivider(Modifier.fillMaxHeight().width(1.dp))
                // chat
                Column(Modifier.weight(0.6f).padding(8.dp)) {
                    val active = vm.threads.find { it.id == vm.activeThreadId }
                    if (active != null) {
                        Text(active.partner, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text("\uD83D\uDCCD ${active.town} \u2022 ${active.subject}", fontSize = 10.sp, color = Slate500)
                        LazyColumn(Modifier.weight(1f).padding(vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            items(active.messages) { m ->
                                val isMe = m.sender == "me"
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start) {
                                    Surface(
                                        color = if (isMe) Lagoon700 else Color.White,
                                        shape = MaterialTheme.shapes.medium,
                                    ) {
                                        Column(Modifier.padding(6.dp)) {
                                            Text(m.text, fontSize = 12.sp, color = if (isMe) Color.White else Volcanic900)
                                            Text(m.time, fontSize = 9.sp, color = if (isMe) Lagoon100 else Slate400)
                                        }
                                    }
                                }
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = input, onValueChange = { input = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message...") }, singleLine = true)
                            IconButton(onClick = { if (input.isNotBlank()) { vm.sendMessage(input); input = "" } }) {
                                Icon(Icons.AutoMirrored.Filled.Send, null)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { vm.showMessagesModal = false }) { Text("Close") } },
    )
}
