package dev.patrickgold.florisboard.pgp

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import org.florisboard.lib.snygg.ui.SnyggBox
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.snygg.ui.SnyggRow
import org.florisboard.lib.snygg.ui.SnyggText
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi

@Composable
fun PgpContactPicker() {
    val isEnabled by PgpState.isEnabled.collectAsState()
    val selectedRecipients by PgpState.selectedRecipients.collectAsState()
    val contacts = PgpManager.contacts.keys.toList()

    if (!isEnabled) return

    SnyggBox(
        elementName = FlorisImeUi.SmartbarExtendedActionsRow.elementName,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp, max = 160.dp),
    ) {
        if (contacts.isEmpty()) {
            SnyggRow(
                elementName = FlorisImeUi.SmartbarExtendedActionsRow.elementName,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SnyggIcon(imageVector = Icons.Default.Lock)
                Spacer(modifier = Modifier.width(8.dp))
                SnyggText(
                    elementName = FlorisImeUi.SmartbarExtendedActionsRow.elementName,
                    text = "No contacts yet. Add contacts in PGP settings.",
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(contacts) { email ->
                    val isSelected = email in selectedRecipients
                    SnyggRow(
                        elementName = FlorisImeUi.SmartbarExtendedActionsRow.elementName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (isSelected) PgpState.removeRecipient(email)
                                else PgpState.addRecipient(email)
                            }
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (isSelected) {
                            SnyggIcon(imageVector = Icons.Default.Check)
                        } else {
                            Spacer(modifier = Modifier.size(24.dp))
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        SnyggText(
                            elementName = FlorisImeUi.SmartbarExtendedActionsRow.elementName,
                            text = email,
                        )
                    }
                }
            }
        }
    }
}
