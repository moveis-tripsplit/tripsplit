# Arquitetura do TripSplit

Este documento descreve como o código do TripSplit está organizado em camadas,
como o estado das telas é gerenciado e por que essas escolhas foram feitas.
Para tecnologias e versões, veja a seção 7 do [README](../README.md).

## 1. Visão geral

O TripSplit é um projeto Kotlin Multiplatform. Quase todo o código fica no
módulo `shared`, e os módulos `androidApp`, `iosApp` e `desktopApp` são apenas
pontos de entrada. O módulo `server` é um backend Ktor separado, acessado por
HTTP.

```mermaid
flowchart TB
    subgraph Apps["Pontos de entrada"]
        A[androidApp]
        I[iosApp]
        D[desktopApp]
    end

    subgraph Shared["shared (commonMain)"]
        P["presentation<br/>telas Compose · ViewModels · UiState"]
        DO["domain<br/>modelos · regras · contratos de repositório"]
        DA["data<br/>repositórios · clientes Ktor · armazenamento local"]
        DI["di<br/>módulos do Koin"]
    end

    S[("server<br/>Ktor REST · dados em memória")]

    A --> P
    I --> P
    D --> P
    P --> DO
    DA --> DO
    DI -.monta.-> P
    DI -.monta.-> DA
    DA -- HTTP --> S
```

## 2. Camadas

As setas do diagrama mostram a **direção das dependências**: quem importa quem.

| Camada | Pacote | Conteúdo | Pode depender de |
|---|---|---|---|
| Apresentação | `presentation` | Telas Compose, ViewModels, `UiState`, navegação, tema, mensagens de erro | `domain` |
| Domínio | `domain` | Modelos (`Trip`, `Despesa`, `Cobranca`...), regras (`CalculoDeAcertos`, `RegrasDeCobranca`, validações), contratos (`TripRepository`...), falhas (`FalhaDeRede`) | Nada além da biblioteca padrão e coroutines |
| Dados | `data` | Implementações dos repositórios, clientes Ktor e DTOs, `LocalDataManager`, `PlatformStorage` (`expect`/`actual` por plataforma) | `domain` |
| Injeção de dependência | `di` | `dataModule`, `presentationModule`, `initKoin()` | Todas (é quem liga as peças) |

Regras principais:

- **O domínio não conhece frameworks.** Ele não importa Compose, Lifecycle,
  Ktor, DataStore nem Koin. Por isso as regras financeiras rodam em testes JVM
  puros, sem emulador.
- **A apresentação não conhece a camada de dados.** Um ViewModel recebe um
  `TripRepository` (interface do domínio), nunca um `TripRepositoryImpl`. Quem
  escolhe a implementação é o Koin.
- **As falhas de rede são traduzidas na fronteira.** A camada de dados converte
  as exceções do Ktor em `FalhaDeRede.SemConexao` ou
  `FalhaDeRede.RespostaInvalida` (`FalhaDeRedeMapper.kt`). A apresentação
  escolhe uma mensagem para cada caso (`MensagensDeFalha.kt`) sem saber que o
  Ktor existe.

Essas regras são verificadas automaticamente pelo `ArchitectureTest`
(`shared/src/jvmTest`), que roda no CI a cada PR. Um import proibido faz o
build falhar.

## 3. Gerenciamento de estado

### 3.1 Como funciona

```mermaid
flowchart LR
    UI["Tela Compose"] -- "evento<br/>(onFilterSelected, salvar...)" --> VM["ViewModel"]
    VM -- "chama" --> R["Repository<br/>(interface do domínio)"]
    R -- "StateFlow&lt;List&lt;Trip&gt;&gt;" --> VM
    VM -- "StateFlow&lt;HomeUiState&gt;" --> UI
    R -. "refresh / sync" .-> API[("backend")]
    R -. "lê / grava" .-> L[("armazenamento<br/>local")]
```

1. **Fonte da verdade local.** Os repositórios expõem os dados como
   `StateFlow` (por exemplo, `TripRepository.trips`). Os dados vêm do
   `LocalDataManager`, que os mantém em memória e os grava no aparelho.
2. **ViewModel combina e transforma.** Cada ViewModel guarda um
   `MutableStateFlow` privado e expõe apenas a versão somente-leitura
   (`val uiState: StateFlow<...> = _uiState.asStateFlow()`). Ele combina vários
   fluxos com `combine` (viagens + usuário + totais de despesas + status da
   sincronização) e produz um único objeto de estado da tela.
3. **Estado imutável.** O estado de cada tela é uma `data class`
   (`HomeUiState`, por exemplo) e muda só por `_uiState.update { it.copy(...) }`.
4. **Listas carregadas usam `UiState`.** A classe selada `UiState<T>` tem
   quatro casos: `Carregando`, `Vazio`, `Sucesso(dados)` e `Erro(mensagem)`.
5. **A tela só observa e envia eventos.** A tela coleta o estado com
   `collectAsStateWithLifecycle()` e chama funções do ViewModel. Ela não guarda
   regra de negócio.
6. **Rede em segundo plano.** O ViewModel dispara `refreshTrips()` no
   `viewModelScope`. Quando a resposta chega, o repositório atualiza o
   `StateFlow` local e a tela é recomposta sozinha. Se a rede falhar, os dados
   locais continuam na tela e aparece um aviso.

### 3.2 Por que essa abordagem

| Decisão | Motivo |
|---|---|
| **MVVM com `ViewModel` do AndroidX Lifecycle** | O Lifecycle tem versão multiplataforma, então o mesmo ViewModel funciona em Android, iOS e Desktop. No Android, ele sobrevive à rotação de tela sem recarregar os dados. |
| **`StateFlow` em vez de `LiveData`** | `LiveData` só existe no Android e não serviria ao `commonMain`. `StateFlow` faz parte do kotlinx.coroutines, sempre tem um valor atual (a tela nunca começa "sem estado") e ignora emissões repetidas. |
| **`StateFlow` em vez de `mutableStateOf` dentro do ViewModel** | O ViewModel não depende do runtime do Compose, então pode ser testado em JVM puro com `runTest`. A tela converte o fluxo em estado Compose na borda. |
| **Um objeto de estado por tela** (não vários fluxos soltos) | A tela recebe um retrato coerente: lista e aviso de rede chegam juntos e nunca ficam dessincronizados. Também fica fácil reproduzir um estado num teste ou num `@Preview`. |
| **`UiState` selado** | O `when` sobre `UiState` não usa `else`. Se um quinto estado for criado, todas as telas que não o tratam deixam de compilar, em vez de falhar em produção. |
| **Repositório como fonte da verdade local (offline primeiro)** | As telas leem sempre do aparelho, então funcionam sem conexão e não mostram tela vazia enquanto o backend responde. O backend é sincronizado por cima. |
| **Koin para injeção de dependência** | O Koin é multiplataforma, sem geração de código (o Hilt só existe no Android) e tem integração com ViewModels no Compose (`koinViewModel()`). Os ViewModels recebem interfaces, o que permite usar fakes nos testes. |

### 3.3 Alternativas consideradas

- **MVI com reducer e store único** (Redux, Orbit, MVIKotlin): dá mais
  rastreabilidade de eventos, mas cada ação vira várias classes. Para o tamanho
  do MVP, o MVVM com um estado imutável por tela resolve com menos código. As
  partes que importam do MVI (estado imutável e fluxo unidirecional) já estão
  presentes.
- **Estado só em Compose** (`remember`/`rememberSaveable`): é simples, mas
  mistura lógica com interface, perde dados ao sair da composição e é difícil
  de testar sem UI.
- **Store global compartilhado entre telas:** os repositórios já fazem esse
  papel para os dados (cada um expõe um `StateFlow` único). O estado *de tela*
  (filtro selecionado, diálogo aberto) fica no ViewModel de cada tela, onde é
  descartado ao sair.

## 4. Exemplo: tela inicial

`HomeViewModel` (`presentation/screens/home/`) mostra o padrão completo:

```kotlin
private val _uiState = MutableStateFlow(HomeUiState())
val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

fun carregarViagens() {
    _uiState.update { it.copy(viagens = UiState.Carregando) }
    viewModelScope.launch {
        launch { sincronizacao.value = tripRepository.refreshTrips().fold(...) }
        combine(
            tripRepository.trips,
            userRepository.currentUser,
            despesasRepository.observarTotaisPorViagem(),
            sincronizacao,
        ) { trips, user, totais, sync -> estadoDaTela(...) }
            .collect { (viagens, aviso) ->
                _uiState.update { it.copy(viagens = viagens, avisoDeRede = aviso) }
            }
    }
}
```

E a tela:

```kotlin
val state by viewModel.uiState.collectAsStateWithLifecycle()
when (val viagens = state.viagens) {
    UiState.Carregando -> ...
    UiState.Vazio -> ...
    is UiState.Sucesso -> ...
    is UiState.Erro -> ...
}
```

## 5. Onde ficam as coisas

| Preciso de... | Onde |
|---|---|
| Uma nova regra de cálculo | `domain/` (+ teste em `commonTest`/`jvmTest`) |
| Um novo endpoint | `data/remote/` (cliente + DTO) e `server/` |
| Um novo repositório | Interface em `domain/repository/`, implementação em `data/repository/`, registro em `di/AppModule.kt` |
| Uma nova tela | `presentation/screens/`: `XxxScreen`, `XxxViewModel`, `XxxUiState`; registrar o ViewModel em `presentationModule` e a rota em `navigation/` |
| Código específico de uma plataforma | `shared/src/androidMain`, `iosMain` ou `jvmMain` com `expect`/`actual` |
