package co.zw.floki.observe.ui.permissions

import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext

@Composable
fun PermissionManager(
    permission: String,
    label: String = permission // Friendly label
) {
    val context = LocalContext.current
    val initialGranted =
        context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

    var granted by remember { mutableStateOf(initialGranted) }

    val permissionRequest = rememberLauncherForActivityResult(
        RequestPermission()
    ) { isGranted ->
        granted = isGranted
        // Show toast feedback when permission result comes back
        val message = if (isGranted) {
            "$label granted ✅"
        } else {
            "$label denied ❌"
        }
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }

    // Launch request only if not granted
    LaunchedEffect(Unit) {
        if (!granted) {
            permissionRequest.launch(permission)
        }
    }
}
