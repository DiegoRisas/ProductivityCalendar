package com.demo.appcalendar.mockup.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.demo.appcalendar.mockup.model.ShoppingItem

@Composable
fun ToBuyWidget(
    items: List<ShoppingItem>,
    onToggleItem: (String) -> Unit,
    onDeleteItem: (String) -> Unit,
    onAddItem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color.DarkGray)
            .padding(8.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            Text("TO BUY", color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(bottom = 8.dp))
            
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                items(items) { item ->
                    val textColor = if (item.isBought) Color.Gray else Color.White
                    val textDecoration = if (item.isBought) TextDecoration.LineThrough else null
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1E1E1E), RoundedCornerShape(4.dp))
                            .padding(end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isBought,
                            onCheckedChange = { onToggleItem(item.id) },
                            colors = CheckboxDefaults.colors(
                                checkedColor = Color.DarkGray,
                                uncheckedColor = Color.Gray,
                                checkmarkColor = Color.Black
                            )
                        )
                        
                        Text(
                            text = item.name,
                            color = textColor,
                            fontSize = 11.sp,
                            textDecoration = textDecoration,
                            modifier = Modifier.weight(1f).padding(vertical = 4.dp)
                        )
                        
                        Text(
                            text = "X",
                            color = Color.Gray,
                            fontSize = 11.sp,
                            modifier = Modifier
                                .clickable { onDeleteItem(item.id) }
                                .padding(4.dp)
                        )
                    }
                }
            }
            
            // Input Text Field
            var newItemText by remember { mutableStateOf("") }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .background(Color(0xFF1A1A1A), RoundedCornerShape(4.dp))
                    .border(1.dp, Color.DarkGray, RoundedCornerShape(4.dp))
                    .padding(8.dp)
            ) {
                BasicTextField(
                    value = newItemText,
                    onValueChange = { newItemText = it },
                    textStyle = TextStyle(color = Color.White, fontSize = 11.sp),
                    cursorBrush = SolidColor(Color.White),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            if (newItemText.isNotBlank()) {
                                onAddItem(newItemText)
                                newItemText = ""
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (newItemText.isEmpty()) {
                    Text("Añadir (Enter para guardar)...", color = Color.DarkGray, fontSize = 11.sp)
                }
            }
        }
    }
}
