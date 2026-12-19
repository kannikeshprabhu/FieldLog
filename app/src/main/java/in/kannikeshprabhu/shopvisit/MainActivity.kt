package `in`.kannikeshprabhu.shopvisit

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.kannikeshprabhu.shopvisit.app.ShopApplication
import `in`.kannikeshprabhu.shopvisit.model.SyncStatus
import `in`.kannikeshprabhu.shopvisit.ui.VisitsViewmodel
import `in`.kannikeshprabhu.shopvisit.ui.theme.ShopVisitTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val shopApplication = application as ShopApplication
        val networkManager = shopApplication.appContainer.networkManager

        setContent {
            val viewmodel = viewModel<VisitsViewmodel>(
                factory = VisitsViewmodel.factory(shopApplication)
            )

            ShopVisitTheme {
                val visits by viewmodel.visits.collectAsStateWithLifecycle()

                var adding by remember { mutableStateOf(false) }

                MaterialTheme {
                    Scaffold { padding ->
                        Column(Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(20.dp)
                        ) {
                            Text("FieldLog", style = MaterialTheme.typography.headlineMedium)

                            Text("Your shop visits", style = MaterialTheme.typography.bodyLarge)

                            Spacer(Modifier.height(20.dp))

                            if (adding) {
                                VisitForm(
                                    onCancel = { adding = false },
                                    onSave = { shop, outcome, note ->
                                        viewmodel.saveVisits(shop, outcome, note, isOnline = networkManager.isOnline)
                                        adding = false
                                    })
                            } else {
                                Button(
                                    onClick = { adding = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("＋  Log a visit")
                                }

                                Spacer(Modifier.height(16.dp))

                                Text(
                                    "TODAY · ${visits.size} ${if (visits.size == 1) "VISIT" else "VISITS"}",
                                    style = MaterialTheme.typography.labelLarge
                                )

                                Spacer(Modifier.height(8.dp))

                                if (visits.isEmpty()) {
                                    Text(
                                        "No visits yet. Log your first shop visit.",
                                        modifier = Modifier.padding(vertical = 24.dp)
                                    )
                                }

                                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    items(visits, key = { it.id }) { visit ->
                                        val synced = visit.syncStatus == SyncStatus.SYNCED

                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(Modifier.padding(16.dp)) {
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        visit.shopName,
                                                        style = MaterialTheme.typography.titleMedium
                                                    )
                                                    Text(
                                                        if (synced) "Synced" else "Pending",
                                                        color = if (synced) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.tertiary,
                                                        style = MaterialTheme.typography.labelMedium
                                                    )
                                                }
                                                Text(
                                                    "${visit.outcome} · ${
                                                        SimpleDateFormat(
                                                            "h:mm a",
                                                            Locale.getDefault()
                                                        ).format(Date(visit.visitedAt))
                                                    }"
                                                )

                                                if (visit.note.isNotBlank()) Text(
                                                    visit.note,
                                                    modifier = Modifier.padding(top = 6.dp)
                                                )

                                                if (!synced) {
                                                    TextButton(
                                                        onClick = {
                                                            viewmodel.markAsSynced(visit.id, networkManager.isOnline)

                                                            if (!networkManager.isOnline) {
                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    "No Internet Available",
                                                                    Toast.LENGTH_LONG
                                                                ).show()
                                                            }
                                                        }
                                                    ) {
                                                        Text("Retry sync")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun VisitForm(onCancel: () -> Unit, onSave: (String, String, String) -> Unit) {
    var shop by remember { mutableStateOf("") }
    var outcome by remember { mutableStateOf("Visited") }
    var note by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Log a visit", style = MaterialTheme.typography.headlineSmall)

        OutlinedTextField(
            shop,
            { shop = it },
            label = { Text("Shop name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                outcome,
                {},
                readOnly = true,
                label = { Text("Outcome") },
                modifier = Modifier
                    .menuAnchor()
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                listOf(
                    "Visited",
                    "Order placed",
                    "Shop closed",
                    "Owner unavailable"
                ).forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { outcome = option; expanded = false })
                }
            }
        }

        OutlinedTextField(
            note,
            { note = it },
            label = { Text("Note (optional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onCancel, modifier = Modifier.weight(1f)) { Text("Cancel") }
            Button(
                onClick = { if (shop.isNotBlank()) onSave(shop.trim(), outcome, note.trim()) },
                enabled = shop.isNotBlank(),
                modifier = Modifier.weight(1f)
            ) { Text("Save visit") }
        }
    }
}
