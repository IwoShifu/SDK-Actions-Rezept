package de.einkauf

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.updateAll
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private var items by mutableStateOf(emptyList<Item>())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = dynamicColorScheme()) {
                Surface(Modifier.fillMaxSize()) { Screen() }
            }
        }
    }

    // Änderungen am Widget werden beim Zurückkehren übernommen.
    override fun onResume() {
        super.onResume()
        items = Store.load(this)
    }

    @Composable
    private fun dynamicColorScheme() =
        if (android.os.Build.VERSION.SDK_INT >= 31) dynamicLightColorScheme(this) else lightColorScheme()

    @Composable
    private fun Screen() {
        val scope = rememberCoroutineScope()
        var text by remember { mutableStateOf("") }
        fun change(block: (Context) -> Unit) {
            block(this)
            items = Store.load(this)
            scope.launch { ShoppingWidget().updateAll(this@MainActivity) }
        }
        val left = items.count { !it.done }
        val got = items.size - left

        Column(Modifier.statusBarsPadding().padding(20.dp)) {
            Text("Einkauf", style = MaterialTheme.typography.titleMedium)
            Text(
                if (items.isNotEmpty() && left == 0) "Alle ${items.size} gekauft" else "$left zu kaufen",
                style = MaterialTheme.typography.displaySmall,
            )
            Spacer(Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text, onValueChange = { text = it }, singleLine = true,
                    label = { Text("Artikel hinzufügen") }, modifier = Modifier.weight(1f),
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(onClick = {
                    val t = text
                    text = ""
                    change { Store.add(it, t) }
                }) { Text("+") }
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(Modifier.weight(1f)) {
                if (items.isEmpty()) item {
                    Text("Liste starten – mit + ersten Artikel hinzufügen", Modifier.padding(16.dp))
                }
                items(items, key = { it.id }) { item ->
                    Row(
                        Modifier.fillMaxWidth().clickable { change { Store.toggle(it, item.id) } }.padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(checked = item.done, onCheckedChange = { change { c -> Store.toggle(c, item.id) } })
                        Text(
                            item.name,
                            textDecoration = if (item.done) TextDecoration.LineThrough else null,
                        )
                    }
                }
            }
            if (got > 0) {
                OutlinedButton(onClick = { change { Store.clearDone(it) } }, Modifier.fillMaxWidth()) {
                    Text("$got gekaufte entfernen")
                }
            }
        }
    }
}
