package de.einkauf

import android.content.Context
import android.content.Intent
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.layout.*
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextDecoration
import androidx.glance.text.TextStyle

private val ID_KEY = ActionParameters.Key<Long>("id")

class ShoppingWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val items = Store.load(context)
        provideContent {
            GlanceTheme {
                val left = items.count { !it.done }
                Column(
                    GlanceModifier.fillMaxSize()
                        .background(GlanceTheme.colors.primaryContainer)
                        .padding(16.dp),
                ) {
                    // Tipp auf Kopfzeile öffnet die App
                    Column(
                        GlanceModifier.fillMaxWidth()
                            .clickable(actionStartActivity(Intent(context, MainActivity::class.java))),
                    ) {
                        Text("Einkauf", style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer, fontSize = 14.sp))
                        Text(
                            if (items.isNotEmpty() && left == 0) "Alle ${items.size} gekauft" else "$left zu kaufen",
                            style = TextStyle(
                                color = GlanceTheme.colors.onPrimaryContainer,
                                fontSize = 26.sp, fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                    Spacer(GlanceModifier.height(10.dp))
                    if (items.isEmpty()) {
                        Text(
                            "Liste starten – in der App Artikel hinzufügen",
                            modifier = GlanceModifier.clickable(
                                actionStartActivity(Intent(context, MainActivity::class.java)),
                            ),
                            style = TextStyle(color = GlanceTheme.colors.onPrimaryContainer, fontSize = 14.sp),
                        )
                    } else {
                        LazyColumn(
                            GlanceModifier.fillMaxSize()
                                .cornerRadius(16.dp)
                                .background(GlanceTheme.colors.surface),
                        ) {
                            items(items, itemId = { it.id }) { item ->
                                Row(
                                    GlanceModifier.fillMaxWidth().padding(12.dp)
                                        .clickable(actionRunCallback<ToggleAction>(actionParametersOf(ID_KEY to item.id))),
                                    verticalAlignment = androidx.glance.layout.Alignment.CenterVertically,
                                ) {
                                    Text(
                                        item.name,
                                        modifier = GlanceModifier.defaultWeight(),
                                        maxLines = 2,
                                        style = TextStyle(
                                            color = GlanceTheme.colors.onSurface,
                                            fontSize = 15.sp,
                                            textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                                        ),
                                    )
                                    Text(
                                        if (item.done) "✓" else "○",
                                        style = TextStyle(color = GlanceTheme.colors.onSurface, fontSize = 18.sp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

class ToggleAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val id = parameters[ID_KEY] ?: return
        Store.toggle(context, id)
        ShoppingWidget().updateAll(context)
    }
}

class ShoppingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = ShoppingWidget()
}
