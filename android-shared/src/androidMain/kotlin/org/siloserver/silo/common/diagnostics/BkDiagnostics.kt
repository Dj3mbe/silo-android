package org.siloserver.silo.common.diagnostics

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.java.KoinJavaComponent.get

/** BK: diagnostics go to the signed-in BK server, never Silo's hosted service. */
object BkDiagnostics {
    private const val SILO_PREFIX = "SILO-"
    private const val BK_PREFIX = "BK-"

    /**
     * Switches this device to its own server. Goes through the coordinator, so
     * Silo's privacy handling for a destination change still applies; a no-op once set.
     */
    fun useOwnServer() {
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            runCatching {
                get<DiagnosticsCoordinator>(DiagnosticsCoordinator::class.java)
                    .setDestination(DiagnosticsDestinationKind.SELF_HOSTED)
            }
        }
    }

    /** The server's report ID as shown in the app: SILO-XXXX reads BK-XXXX. */
    fun reportId(shortId: String): String =
        if (shortId.startsWith(SILO_PREFIX)) BK_PREFIX + shortId.removePrefix(SILO_PREFIX) else shortId
}
