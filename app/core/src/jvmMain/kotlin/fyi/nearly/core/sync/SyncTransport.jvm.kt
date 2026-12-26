package fyi.nearly.core.sync

/** No peer on the JVM test target. */
actual fun createSyncTransport(): SyncTransport = NoopSyncTransport()
