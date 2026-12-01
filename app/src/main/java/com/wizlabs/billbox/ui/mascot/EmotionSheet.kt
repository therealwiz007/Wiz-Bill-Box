package com.wizlabs.billbox.ui.mascot

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wizlabs.billbox.engine.Action
import com.wizlabs.billbox.engine.Expression
import com.wizlabs.billbox.engine.Mood
import com.wizlabs.billbox.ui.theme.Wiz

/** Debug-only (`--es wiz_route emotions`): all ten Tally emotions in one still sheet, for store-assets/mascot/emotion-sheet.png. */
@Composable
fun EmotionSheet() {
    val c = Wiz.c
    Column(Modifier.fillMaxSize().background(c.bg).statusBarsPadding().padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Tally: 10 emotions", color = c.text)
        Expression.entries.chunked(2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                row.forEach { e ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Tally(Mood(e, Action.STILL, null), 112.dp, sound = false)
                        Text(e.name.lowercase(), color = c.muted)
                    }
                }
            }
        }
    }
}
