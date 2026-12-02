package localqa

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton

/** Offline share target used to verify the Android handoff without sending the file anywhere. */
class VideoShareReceiver : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        val uri = intent.getParcelableExtra<Uri>(Intent.EXTRA_STREAM)
        check(uri != null && intent.action == Intent.ACTION_SEND && intent.type == "video/mp4")
        check(intent.clipData?.getItemAt(0)?.uri == uri)
        check(intent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION != 0)
        check(contentResolver.openInputStream(uri)?.use { it.read() >= 0 } == true)
        setContent { TextButton(onClick = { finish() }) { Text("Return from QA video host") } }
    }
}
