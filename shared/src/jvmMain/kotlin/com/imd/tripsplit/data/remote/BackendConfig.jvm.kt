package com.imd.tripsplit.data.remote

actual val backendBaseUrl: String =
    System.getenv("TRIPSPLIT_BACKEND_URL")?.takeIf { it.isNotBlank() } ?: "http://localhost:8080"
