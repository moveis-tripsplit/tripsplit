package com.imd.tripsplit.data.remote

/**
 * Endereço do backend do TripSplit, declarado por plataforma:
 *
 * - Android (emulador): http://10.0.2.2:8080, que aponta para o computador que roda o emulador
 * - Desktop: http://localhost:8080 (pode ser trocado pela variável de ambiente TRIPSPLIT_BACKEND_URL)
 * - iOS (simulador): http://localhost:8080
 *
 * O servidor fica no módulo :server e roda com ./gradlew :server:run.
 */
expect val backendBaseUrl: String
