import androidx.compose.ui.window.ComposeUIViewController
import io.coollabs.App
import platform.UIKit.UIViewController

fun MainViewController(): UIViewController = ComposeUIViewController { App() }
