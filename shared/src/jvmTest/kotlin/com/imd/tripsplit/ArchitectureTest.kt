package com.imd.tripsplit

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Confere a direção das dependências entre as camadas lendo o código-fonte
 * (imports e referências com nome qualificado, ignorando comentários).
 *
 * - O domínio não depende de frameworks (Compose, Ktor, DataStore, Koin) nem das outras camadas.
 * - Dados e apresentação dependem do domínio, mas a apresentação não conhece a camada de dados.
 */
class ArchitectureTest {
    private val sourceRoot = File("src/commonMain/kotlin/com/imd/tripsplit")

    private fun referencesOf(layer: String): List<Pair<File, String>> {
        val dir = File(sourceRoot, layer)
        assertTrue(dir.isDirectory, "Pacote da camada não encontrado: ${dir.path}")
        return dir
            .walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file ->
                file.readLines()
                    .map { it.trim() }
                    .filterNot { it.startsWith("//") || it.startsWith("*") || it.startsWith("/*") }
                    .map { file to it.removePrefix("import ").trim() }
            }.toList()
    }

    private fun assertNoImports(
        layer: String,
        forbidden: List<String>,
    ) {
        val violations =
            referencesOf(layer).filter { (_, line) ->
                forbidden.any { line.contains(it) }
            }
        if (violations.isNotEmpty()) {
            fail(
                "A camada '$layer' referencia pacotes proibidos:\n" +
                    violations.joinToString("\n") { (file, line) -> "  ${file.name}: $line" },
            )
        }
    }

    @Test
    fun dominioNaoImportaFrameworksNemOutrasCamadas() {
        assertNoImports(
            layer = "domain",
            forbidden =
                listOf(
                    "androidx.compose",
                    "androidx.lifecycle",
                    "androidx.datastore",
                    "io.ktor",
                    "org.koin",
                    "com.imd.tripsplit.data",
                    "com.imd.tripsplit.presentation",
                    "com.imd.tripsplit.di",
                ),
        )
    }

    @Test
    fun dadosNaoDependemDaApresentacao() {
        assertNoImports(
            layer = "data",
            forbidden =
                listOf(
                    "androidx.compose",
                    "com.imd.tripsplit.presentation",
                    "com.imd.tripsplit.di",
                ),
        )
    }

    @Test
    fun apresentacaoNaoConheceACamadaDeDados() {
        assertNoImports(
            layer = "presentation",
            forbidden =
                listOf(
                    "io.ktor",
                    "com.imd.tripsplit.data",
                    "com.imd.tripsplit.di",
                ),
        )
    }
}
