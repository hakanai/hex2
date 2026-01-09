package garden.ephemeral.hex.ui.mainwindow

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun BoxScope.LoadingOverlay() {
    CircularProgressIndicator(
        modifier = Modifier
            .width(64.dp)
            .align(Alignment.Center),
            // TODO: Check whether these are an improvement or whether the default is better.
            // color = MaterialTheme.colorScheme.secondary,
            // trackColor = MaterialTheme.colorScheme.surfaceVariant,
    )
}
