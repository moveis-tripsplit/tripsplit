# TripSplit --- Documentação do Projeto

> Aplicativo multiplataforma para organizar viagens, registrar despesas
> e dividir os custos entre os participantes.

**Disciplina:** Desenvolvimento para Dispositivos Móveis\
**Equipe:** Thereza Angélica · Beatriz Camilo · Clara Macedo · Fernando Santos\
**Repositório:**
[moveis-tripsplit/tripsplit](https://github.com/moveis-tripsplit/tripsplit)\
**Quadro de tarefas:** [GitHub
Projects](https://github.com/users/moveis-tripsplit/projects)\
**Versão deste documento:** 1.2\
**Status:** Em desenvolvimento\
**Última revisão:** Novembro de 2026

> \[!NOTE\] Este documento reúne as informações conhecidas sobre o
> TripSplit e descreve a organização planejada do projeto.
> A documentação não considera uma funcionalidade
> concluída apenas por ela estar especificada aqui.

------------------------------------------------------------------------

## Início rápido (Android)

Para ver o app rodando no emulador Android em poucos minutos. Detalhes e
outras plataformas na [seção 14](#14-configuração-e-execução).

**Antes de começar:** Android Studio instalado, com o **Android SDK 37**
(SDK Manager → *SDK Platforms* → Android API 37) e um emulador criado
(Device Manager, API 24 ou mais). O Android Studio já traz um JDK
compatível.

1.  **Clone o repositório e abra a pasta no Android Studio.** Espere a
    sincronização do Gradle terminar (a primeira leva alguns minutos). O
    Android Studio cria o `local.properties` com o caminho do SDK.

    ``` bash
    git clone https://github.com/moveis-tripsplit/tripsplit.git
    ```

2.  **Suba o backend** num terminal, na raiz do projeto, e deixe-o
    aberto. Ele já começa com viagens de exemplo.

    ``` powershell
    .\gradlew.bat :server:run     # Windows
    ./gradlew :server:run         # Linux/macOS
    ```

3.  **Inicie o emulador** pelo Device Manager.

4.  **Instale e abra o app:** escolha a configuração `androidApp` e
    clique em *Run* (▶). Pelo terminal:

    ``` powershell
    .\gradlew.bat :androidApp:installDebug
    ```

    Depois, abra o TripSplit na lista de apps do emulador.

5.  **Crie uma conta** na tela de cadastro e entre no app.

> \[!TIP\] Se preferir não compilar, baixe o APK de debug na página de
> [Releases](https://github.com/moveis-tripsplit/tripsplit/releases) e
> arraste-o para a janela do emulador. O backend (passo 2) continua
> necessário.

**Problemas comuns:**

-   *"SDK location not found"* ou *"failed to find target android-37"*:
    instale o SDK 37 pelo SDK Manager, ou crie o `local.properties` com
    `sdk.dir=<caminho do SDK>`.
-   *"Sem conexão com o servidor"* no app: o backend do passo 2 não está
    rodando. O emulador acessa o computador por `10.0.2.2:8080`.
-   Em aparelho físico, veja a [seção 14.4](#144-executar-por-plataforma).

A arquitetura e o gerenciamento de estado estão explicados em
[`docs/arquitetura.md`](docs/arquitetura.md).

------------------------------------------------------------------------

## Sumário

1.  [Apresentação](#1-apresentação)
2.  [Objetivos e escopo](#2-objetivos-e-escopo)
3.  [Público-alvo e atores](#3-público-alvo-e-atores)
4.  [Funcionalidades](#4-funcionalidades)
5.  [Requisitos do sistema](#5-requisitos-do-sistema)
6.  [Regras de negócio](#6-regras-de-negócio)
7.  [Arquitetura e tecnologias](#7-arquitetura-e-tecnologias)
8.  [Estrutura do projeto](#8-estrutura-do-projeto)
9.  [Modelo conceitual de dados](#9-modelo-conceitual-de-dados)
10. [Navegação e telas](#10-navegação-e-telas)
11. [Design System](#11-design-system)
12. [Casos de uso](#12-casos-de-uso)
13. [Testes e qualidade](#13-testes-e-qualidade)
14. [Configuração e execução](#14-configuração-e-execução)
15. [Organização da equipe e
    desenvolvimento](#15-organização-da-equipe-e-desenvolvimento)
16. [Estado atual e pendências](#16-estado-atual-e-pendências)
17. [Histórico de alterações](#17-histórico-de-alterações)

------------------------------------------------------------------------

## 1. Apresentação

### 1.1 Sobre o TripSplit

O TripSplit é um aplicativo voltado à organização financeira de viagens
em grupo. Seu propósito é facilitar o registro das despesas realizadas
durante uma viagem e tornar mais simples a divisão dos valores entre os
participantes.

Em viagens com várias pessoas, é comum que diferentes integrantes paguem
por alimentação, transporte, hospedagem, passeios e outras despesas.
Quando esses pagamentos são anotados separadamente, pode ser difícil
identificar quanto cada pessoa gastou, quanto deveria contribuir e quem
ainda precisa acertar sua parte.

O TripSplit propõe centralizar essas informações em uma única viagem,
permitindo registrar participantes e despesas, calcular a divisão dos
custos e acompanhar valores pagos e pendentes.

Um ponto importante do projeto é contemplar participantes que utilizam o
aplicativo e pessoas que participam da viagem sem possuir uma conta.
Dessa forma, o organizador pode manter todos os integrantes no controle
financeiro da viagem, mesmo que nem todos utilizem o aplicativo
diretamente.

### 1.2 Problema

A divisão de despesas em viagens pode gerar:

-   Dificuldade para acompanhar quem pagou cada despesa.
-   Cálculos manuais e possibilidade de erros.
-   Falta de transparência sobre quanto cada participante deve.
-   Confusão entre valores já pagos e valores ainda pendentes.
-   Dificuldade para organizar os acertos financeiros ao final da
    viagem.

### 1.3 Solução proposta

Desenvolver um aplicativo que permita criar viagens, adicionar
participantes, registrar despesas e distribuir os valores entre as
pessoas envolvidas.

O sistema deverá apresentar uma visão organizada dos gastos e dos
acertos financeiros, ajudando o grupo a entender quanto foi gasto,
quanto cabe a cada participante e quais valores ainda estão pendentes.

### 1.4 Objetivo geral

Desenvolver um aplicativo multiplataforma para gerenciamento e divisão
de despesas de viagens em grupo, oferecendo uma forma simples e
transparente de registrar gastos e acompanhar os pagamentos dos
participantes.

### 1.5 Objetivos específicos

-   Permitir organizar despesas por viagem.
-   Cadastrar e gerenciar participantes.
-   Permitir incluir participantes que não possuem conta no aplicativo.
-   Registrar despesas e identificar quem realizou cada pagamento.
-   Dividir automaticamente os valores entre os participantes definidos
    para cada despesa.
-   Exibir valores individuais e totais da viagem.
-   Diferenciar valores pagos e pendentes.
-   Facilitar a conferência dos acertos entre os participantes.
-   Disponibilizar informações para apoiar cobranças e pagamentos via
    Pix, conforme o escopo implementado.
-   Manter uma interface consistente nas plataformas contempladas pelo
    projeto.

------------------------------------------------------------------------

## 2. Objetivos e escopo

### 2.1 Escopo funcional

O núcleo do TripSplit é a organização de viagens e suas despesas. A
aplicação deve permitir que o usuário trabalhe com:

-   Viagens.
-   Participantes.
-   Despesas.
-   Divisão dos valores.
-   Situação dos pagamentos.
-   Resumo financeiro da viagem.
-   Cobranças e informações para pagamento via Pix, conforme
    implementação.

### 2.2 Plataformas

O projeto utiliza Kotlin Multiplatform e Compose Multiplatform, com
estrutura prevista para compartilhar código entre plataformas.

| Plataforma | Módulo | Situação |
|---|---|---|
| Android | `androidApp` | Compila no CI (`:androidApp:assembleDebug`) |
| iOS | `iosApp` | Alvos `iosArm64` e `iosSimulatorArm64` no `shared`; compila só em macOS com Xcode |
| Desktop JVM | `desktopApp` | Executa com `:desktopApp:run` |
| Código compartilhado | `shared` | Telas, ViewModels, domínio e dados |
| Backend | `server` | API REST em Kotlin + Ktor, com dados em memória |

**TO DO ---** Confirmar quais plataformas fazem parte da entrega
acadêmica obrigatória e quais são mantidas como plataformas adicionais
de desenvolvimento.

### 2.3 Limites do escopo

A documentação descreve o aplicativo TripSplit. Serviços externos,
sincronização remota, autenticação em servidor e processamento
financeiro real só devem ser considerados disponíveis quando houver
implementação e configuração correspondentes.

Situação atual (detalhes na seção 9.4):

-   Os dados ficam num arquivo JSON no aparelho e as viagens,
    participantes, atividades e cobranças são enviados ao backend do
    módulo `server`.
-   O backend guarda tudo em memória: os dados voltam aos exemplos
    iniciais quando o servidor reinicia.
-   Login e cadastro são locais, no próprio aparelho. Não há autenticação
    no servidor.
-   Não há processamento financeiro real: o Pix é apenas exibido para o
    participante copiar.

------------------------------------------------------------------------

## 3. Público-alvo e atores

### 3.1 Público-alvo

-   Pessoas que organizam viagens com amigos ou familiares.
-   Grupos que compartilham despesas durante viagens.
-   Participantes que precisam acompanhar sua parte nos gastos.
-   Organizadores que registram despesas pagas por diferentes
    integrantes.

### 3.2 Atores

  -----------------------------------------------------------------------
  Ator                                Descrição
  ----------------------------------- -----------------------------------
  Usuário                             Pessoa que utiliza o aplicativo
                                      para criar ou participar de
                                      viagens.

  Organizador                         Usuário responsável por criar ou
                                      administrar uma viagem.

  Participante com conta              Integrante da viagem que possui
                                      acesso ao aplicativo.

  Participante sem conta              Integrante registrado na viagem,
                                      mas que não utiliza uma conta no
                                      aplicativo.
  -----------------------------------------------------------------------

**Observação:** um participante sem conta deve poder fazer parte dos
cálculos e dos registros da viagem. Isso não significa que ele tenha
acesso próprio ao aplicativo.

**Permissões implementadas** (`TripParticipantValidator`,
`LocalDataManager.updateTrip` e `RegrasDeCobranca`):

| Ação | Quem pode |
|---|---|
| Editar título, descrição, datas e roteiro da viagem | Só o criador |
| Adicionar participantes | Só o criador |
| Definir alguém como organizador | Só o criador |
| Editar e excluir participantes | Organizadores |
| Registrar, editar e excluir despesas | Qualquer pessoa com acesso à viagem (sem restrição no código) |
| Registrar pagamentos na tela de acertos | Qualquer pessoa com acesso à viagem (sem restrição no código) |
| Cobrar uma pendência (CU06) | Só quem pagou a despesa |
| Confirmar o recebimento de uma cobrança | Só quem pagou a despesa |

Regras adicionais: o criador é sempre organizador e não pode ser
excluído nem ter o papel alterado, e toda viagem precisa de pelo menos
um organizador.

**TO DO ---** A equipe precisa decidir se despesas e pagamentos também
devem ficar restritos a algum papel.

------------------------------------------------------------------------

## 4. Funcionalidades

### 4.1 Gerenciamento de viagens

O aplicativo deve organizar as informações financeiras em viagens
independentes. Cada viagem reúne seus participantes e despesas.

Funcionalidades previstas:

-   Criar uma viagem.
-   Informar os dados básicos da viagem.
-   Consultar viagens cadastradas.
-   Abrir os detalhes de uma viagem.
-   Gerenciar os participantes associados.
-   Consultar o resumo financeiro da viagem.

**Campos atuais do formulário:** título, descrição, data de início e
data de término (formato `DD/MM/AAAA`), além do roteiro de atividades e
dos participantes. O modelo `Trip` também tem `destination`, mas o
formulário ainda não tem esse campo: hoje o destino recebe o próprio
título. Toda viagem nova começa com o status `UPCOMING`. Viagens com o
status `FINISHED` abrem um resumo em vez da tela de edição.

### 4.2 Gerenciamento de participantes

Uma viagem pode possuir diversos participantes. O aplicativo deve
permitir registrar pessoas que utilizam o TripSplit e pessoas que não
possuem conta.

Funcionalidades previstas:

-   Adicionar participantes à viagem.
-   Identificar participantes com conta e participantes sem conta.
-   Associar despesas a quem realizou o pagamento.
-   Incluir participantes na divisão de uma despesa.
-   Consultar os valores atribuídos a cada pessoa.

**Regras implementadas:**

-   Participante sem conta precisa de nome com pelo menos 2 caracteres.
    Participante com conta precisa de um e-mail válido, usado para
    vincular a conta.
-   Um organizador só pode ser rebaixado ou excluído se houver outro
    organizador na viagem.
-   O validador recusa a exclusão de quem tem despesas ou débitos em
    aberto, mas a tela da viagem ainda não informa essa situação a ele.
    Na prática, a regra não é aplicada hoje.
-   Ao excluir um participante, ele também sai das atividades do roteiro.

### 4.3 Gerenciamento de despesas

As despesas representam os gastos realizados durante a viagem.

Funcionalidades previstas:

-   Registrar uma despesa.
-   Informar sua descrição e valor.
-   Identificar quem realizou o pagamento.
-   Selecionar os participantes que dividirão a despesa.
-   Consultar as despesas registradas.
-   Atualizar ou excluir uma despesa, respeitando as regras que forem
    definidas.

**Campos atuais** (modelo `Despesa`): descrição, valor total, pagador,
participantes da divisão, valor de cada participante e pagamentos já
recebidos. Opcionalmente, a despesa aponta para uma atividade do roteiro
(`activityId`). Não há categoria, observação nem comprovante, e o campo
`data` ainda é salvo vazio pelo formulário. Editar e excluir ficam no
card da despesa; a exclusão pede confirmação.

### 4.4 Divisão automática

O TripSplit deve calcular a participação financeira de cada integrante
de acordo com as pessoas selecionadas para dividir determinada despesa.

No caso de uma divisão igualitária, o valor é distribuído entre os
participantes selecionados. O sistema deve considerar valores monetários
e arredondamento para centavos.

**Modos de divisão implementados:**

-   **Simples:** o valor é dividido igualmente entre os participantes
    selecionados (algoritmo na seção 6.2).
-   **Personalizada:** cada participante recebe um valor informado à mão.
    A soma não pode passar do total. Se ficar abaixo, o restante fica sem
    ser atribuído a ninguém.

Divisão por pesos ou percentuais não está implementada.

### 4.5 Acompanhamento de pagamentos

O sistema deve permitir visualizar a situação dos valores associados aos
participantes.

Informações previstas:

-   Total de despesas da viagem.
-   Total pago por cada participante.
-   Valor que cabe a cada participante.
-   Valores já acertados.
-   Valores pendentes.
-   Resumo de quem deve receber e quem deve pagar, conforme a regra de
    acerto definida.

**Como o pagamento é registrado hoje:**

-   Na tela de acertos de cada despesa, é possível registrar um pagamento
    parcial, marcar o restante como pago ou desfazer um pagamento.
-   Pelo fluxo de cobrança (CU06), a pessoa cobrada informa que pagou e
    só quem pagou a despesa confirma o recebimento. A confirmação lança o
    pagamento nos acertos.
-   A tela de acertos não restringe quem registra pagamentos (seção 3.2).


### 4.6 Pix e cobranças

O TripSplit permite que os participantes realizem o acerto dos valores devidos por meio do Pix, facilitando a divisão e o pagamento das despesas da viagem.

A funcionalidade prevê a disponibilização dos dados necessários para que um participante possa efetuar o pagamento ao responsável pela cobrança.

**Como funciona hoje:**

-   **Cadastro:** a chave Pix (ou outro contato) é informada no campo
    `contactOrPix` ao adicionar ou editar um participante.
-   **Exibição:** a tela de acertos mostra o Pix de quem pagou a despesa,
    com botão para copiar. O cartão de pendência dentro da viagem (CU06)
    também mostra o Pix do responsável.
-   **Compartilhamento:** para participantes sem conta, o responsável
    copia uma mensagem pronta com o valor e o Pix e envia por WhatsApp ou
    SMS.
-   **Registro do pagamento:** pelo fluxo descrito em 4.5 e no CU06
    (seção 12.4).
-   **Limites:** não há QR Code, Pix Copia e Cola nem integração com
    bancos. O aplicativo não confirma pagamentos automaticamente.

------------------------------------------------------------------------

## 5. Requisitos do sistema

### 5.1 Prioridades

| **Prioridade** | **Significado** |
|----------------|-----------------|
| P1 | Essencial para o fluxo principal do aplicativo. |
| P2 | Importante, mas pode ser desenvolvido após o núcleo funcional. |
| P3 | Evolução ou melhoria futura. |

As prioridades são uma proposta de organização. Devem ser comparadas
com o backlog e com os critérios oficiais da disciplina.

### 5.2 Requisitos funcionais

#### Módulo de viagens

| **ID** | **Requisito** | **Prioridade** |
|--------|---------------|----------------|
| RF01 | O sistema deve permitir criar uma viagem. | P1 |
| RF02 | O sistema deve apresentar as viagens disponíveis ao usuário. | P1 |
| RF03 | O sistema deve permitir visualizar os detalhes de uma viagem. | P1 |
| RF04 | O sistema deve permitir editar os dados de uma viagem, conforme permissões definidas. | P2 |
| RF05 | O sistema deve permitir encerrar ou arquivar uma viagem, conforme regra definida. | P2 |

---

#### Módulo de participantes

| **ID** | **Requisito** | **Prioridade** |
|--------|---------------|----------------|
| RF06 | O sistema deve permitir adicionar participantes a uma viagem. | P1 |
| RF07 | O sistema deve permitir registrar participantes sem conta. | P1 |
| RF08 | O sistema deve distinguir participantes com conta e sem conta. | P1 |
| RF09 | O sistema deve permitir consultar os participantes de uma viagem. | P1 |
| RF10 | O sistema deve permitir editar ou remover participantes, respeitando as regras de negócio. | P2 |

---

#### Módulo de despesas

| **ID** | **Requisito** | **Prioridade** |
|--------|---------------|----------------|
| RF11 | O sistema deve permitir registrar despesas em uma viagem. | P1 |
| RF12 | O sistema deve permitir identificar quem pagou uma despesa. | P1 |
| RF13 | O sistema deve permitir selecionar os participantes que dividirão uma despesa. | P1 |
| RF14 | O sistema deve calcular a divisão do valor entre os participantes selecionados. | P1 |
| RF15 | O sistema deve apresentar a lista de despesas da viagem. | P1 |
| RF16 | O sistema deve permitir consultar os detalhes de uma despesa. | P1 |
| RF17 | O sistema deve permitir editar ou excluir despesas conforme regras definidas. | P2 |

---

#### Módulo financeiro

| **ID** | **Requisito** | **Prioridade** |
|--------|---------------|----------------|
| RF18 | O sistema deve apresentar o total de despesas da viagem. | P1 |
| RF19 | O sistema deve apresentar o valor atribuído a cada participante. | P1 |
| RF20 | O sistema deve distinguir valores pagos e pendentes. | P1 |
| RF21 | O sistema deve apresentar um resumo financeiro por participante. | P1 |
| RF22 | O sistema deve auxiliar na identificação de quem deve pagar ou receber. | P2 |
| RF23 | O sistema deve permitir consultar informações de cobrança via Pix, conforme escopo aprovado. | P2 |

---

#### Módulos complementares

| **ID** | **Requisito** | **Prioridade** |
|--------|---------------|----------------|
| RF24 | O sistema poderá permitir o compartilhamento de informações da viagem. | P2 |
| RF25 | O sistema poderá apresentar histórico de alterações financeiras. | P3 |
| RF26 | O sistema poderá oferecer notificações de despesas e cobranças. | P3 |

> **TO DO ---** Conferir a numeração e a descrição dos requisitos com a especificação oficial da equipe. Ajustar os IDs caso já exista uma matriz de requisitos aprovada.

### 5.3 Requisitos não funcionais

| **ID** | **Requisito não funcional** |
|--------|-----------------------------|
| RNF01 | A aplicação deve manter uma experiência consistente nas plataformas suportadas. |
| RNF02 | A interface deve se adaptar a diferentes dimensões de tela. |
| RNF03 | A lógica de divisão de despesas deve ser separada dos componentes visuais. |
| RNF04 | O código compartilhado deve ser organizado de forma que possa ser reutilizado entre plataformas. |
| RNF05 | Os valores monetários devem ser tratados com precisão de centavos. |
| RNF06 | A aplicação deve apresentar feedback para operações realizadas pelo usuário. |
| RNF07 | A interface deve tratar estados de carregamento, erro e ausência de dados quando aplicável. |
| RNF08 | O projeto deve utilizar controle de versão. |
| RNF09 | As regras centrais de cálculo devem possuir testes automatizados. |
| RNF10 | Dados pessoais e financeiros devem ser tratados com cuidado e não devem ser expostos desnecessariamente. |

> **TO DO ---** Definir requisitos mensuráveis de desempenho, acessibilidade, compatibilidade mínima de sistema operacional e política de armazenamento de dados.

---

## 6. Regras de negócio

As regras abaixo descrevem o comportamento esperado do domínio. Devem ser confirmadas pela equipe antes de serem tratadas como regras definitivas.

| **ID** | **Regra de negócio** |
|--------|----------------------|
| RN01 | Uma viagem pode possuir vários participantes. |
| RN02 | Uma viagem pode possuir várias despesas. |
| RN03 | Cada despesa deve estar associada a uma viagem. |
| RN04 | Uma despesa deve possuir um valor monetário válido e positivo. |
| RN05 | Uma despesa deve identificar quem realizou o pagamento. |
| RN06 | A divisão de uma despesa deve considerar somente os participantes selecionados para aquela despesa. |
| RN07 | Participantes sem conta devem poder ser considerados nos cálculos da viagem. |
| RN08 | A soma das parcelas atribuídas aos participantes deve corresponder ao valor total da despesa, respeitando o arredondamento monetário. |
| RN09 | O status de pagamento deve permitir distinguir valores pagos e pendentes. |
| RN10 | O resumo financeiro deve considerar as despesas registradas e os pagamentos confirmados conforme as regras do sistema. |
| RN11 | Só quem pagou a despesa pode cobrar os participantes da divisão (CU06). |
| RN12 | A mesma pessoa só pode ser cobrada de novo pela mesma despesa depois de 24 horas (CU06). |

**Observação sobre a RN08:** na divisão personalizada, a soma pode ficar
abaixo do total, e o restante fica sem ser atribuído (seção 4.4). Nesse
modo, a RN08 não é garantida hoje.

### 6.1 Exemplo de divisão igualitária

Exemplo ilustrativo: uma despesa de R\$ 120,00 dividida igualmente entre
quatro participantes resulta em R\$ 30,00 para cada pessoa.

  Participante              Parcela
  ---------------- ----------------
  Participante A          R\$ 30,00
  Participante B          R\$ 30,00
  Participante C          R\$ 30,00
  Participante D          R\$ 30,00
  **Total**          **R\$ 120,00**

### 6.2 Arredondamento

Divisões monetárias podem gerar frações de centavo. O sistema deverá
distribuir eventuais centavos residuais de forma determinística para que
a soma das parcelas seja exatamente igual ao valor original.

**Algoritmo implementado** (`CalculoDeAcertos.divisaoIgual` e a
divisão simples do formulário de despesa):

1.  O total é convertido para centavos (número inteiro).
2.  Cada participante recebe `total ÷ quantidade` centavos (divisão
    inteira).
3.  Os centavos que sobram (`total mod quantidade`) vão, um para cada,
    aos primeiros participantes da lista de seleção.

Exemplo: R\$ 100,00 entre três pessoas resulta em R\$ 33,34, R\$ 33,33 e
R\$ 33,33. O teste `divisaoIgualDistribuiOsCentavosQueSobram`
(`CobrarDividaTest`) cobre esse caso.

### 6.3 Acerto entre participantes

O objetivo do resumo financeiro é apresentar a situação de cada pessoa e
facilitar a identificação dos acertos necessários.

**Cálculo implementado (por despesa):** para cada participante da
divisão, exceto quem pagou, o valor pendente é a parte dele menos o que
ele já devolveu ao pagador (`CalculoDeAcertos.pendenteCentavos`). Esse
valor nunca fica negativo.

**TO DO ---** Ainda não há consolidação entre despesas, ou seja,
compensar o que A deve a B com o que B deve a A. O saldo exibido no card
da viagem (`myBalance`) vem do backend, ou fica zerado nas viagens
criadas no aparelho, e não é calculado a partir das despesas.

------------------------------------------------------------------------

## 7. Arquitetura e tecnologias

### 7.1 Tecnologias conhecidas

  -----------------------------------------------------------------------
  Área                    Tecnologia              Utilização
  ----------------------- ----------------------- -----------------------
  Linguagem               Kotlin                  Linguagem principal do
                                                  projeto.

  Multiplataforma         Kotlin Multiplatform    Compartilhamento de
                          (KMP)                   código entre
                                                  plataformas.

  Interface               Compose Multiplatform   Construção de
                                                  interfaces
                                                  compartilhadas.

  IDE                     Android Studio          Ambiente principal de
                                                  desenvolvimento.

  Build                   Gradle com Kotlin DSL   Configuração e
                                                  compilação.

  Controle de versão      Git e GitHub            Histórico e
                                                  colaboração.

  Testes                  Testes Kotlin/Gradle    Validação do código
                                                  compartilhado e das
                                                  plataformas.
  -----------------------------------------------------------------------

Bibliotecas usadas no código:

| Área | Biblioteca | Utilização |
|---|---|---|
| Navegação | Navigation Compose | Rotas tipadas com Kotlin Serialization |
| Estado de tela | Lifecycle ViewModel | ViewModels compartilhados |
| Injeção de dependência | Koin | Repositórios e ViewModels (`di/AppModule.kt`) |
| HTTP (app) | Ktor Client | Comunicação com o backend |
| Backend | Ktor Server (Netty) | API REST do módulo `server` |
| Serialização | kotlinx.serialization | JSON da API e do arquivo local |
| Datas | kotlinx-datetime | Validação de datas da viagem e das atividades |
| Qualidade | ktlint e detekt | Estilo e análise estática, verificados no CI |

### 7.2 Arquitetura da aplicação

O projeto utiliza uma organização multiplataforma. O código comum fica
no módulo compartilhado, enquanto os pontos de entrada e integrações
específicas de cada plataforma ficam nos módulos correspondentes.

A organização das telas segue a separação entre interface,
estado/apresentação e lógica de dados. A intenção é manter os
componentes visuais independentes das regras de negócio.

Visão conceitual:

``` text
┌─────────────────────────────────────────────────────┐
│                   APLICAÇÕES                         │
├───────────────────┬─────────────────┬───────────────┤
│     Android       │       iOS       │   Desktop JVM │
│   androidApp      │     iosApp      │   desktopApp  │
└─────────┬─────────┴────────┬────────┴───────┬───────┘
          │                  │                │
          └──────────────────┼────────────────┘
                             │
                    ┌────────▼────────┐
                    │      shared     │
                    │                 │
                    │ UI / Compose    │
                    │ Presentation    │
                    │ Domain          │
                    │ Data            │
                    │ Repositories    │
                    └────────┬────────┘
                             │ HTTP (Ktor Client)
                    ┌────────▼────────┐
                    │      server     │
                    │  Ktor (REST)    │
                    │  dados em       │
                    │  memória        │
                    └─────────────────┘
```

### 7.3 Separação de responsabilidades

  -----------------------------------------------------------------------
  Camada/área                         Responsabilidade
  ----------------------------------- -----------------------------------
  UI                                  Exibir telas, componentes e
                                      informações.

  Presentation                        Manter estado de tela e coordenar
                                      ações do usuário.

  Domain                              Concentrar modelos e regras
                                      centrais do negócio.

  Data                                Fornecer e organizar o acesso aos
                                      dados.

  Repository                          Abstrair a origem dos dados para as
                                      demais camadas.

  Platform source sets                Implementar integrações que
                                      dependem de uma plataforma
                                      específica.
  -----------------------------------------------------------------------

### 7.4 Padrões e decisões de arquitetura

A organização do código deve evitar que regras financeiras sejam
implementadas diretamente nos componentes de interface. Cálculos de
divisão e consolidação de saldos devem ser isoláveis e testáveis.

**Padrão adotado: MVVM com Repository e injeção de dependência pelo
Koin.**

-   **Camadas:** `domain` (modelos, regras e contratos de repositório),
    `data` (implementações, cliente HTTP e armazenamento local) e
    `presentation` (telas Compose, ViewModels e estados).
-   **Direção das dependências:** o domínio não depende de frameworks
    (Compose, Ktor, Koin) nem das outras camadas. A apresentação não
    conhece a camada de dados. O teste `ArchitectureTest` confere essas
    regras a cada execução.
-   **Estado de tela:** cada ViewModel expõe um `StateFlow` imutável. As
    listas usam a classe selada `UiState` (`Carregando`, `Vazio`,
    `Sucesso`, `Erro`).
-   **Falhas de rede:** a camada de dados traduz as exceções do Ktor para
    `FalhaDeRede` (`SemConexao`, `RespostaInvalida`), e a apresentação
    escolhe uma mensagem para cada caso.
-   **Offline primeiro:** as alterações são salvas no aparelho antes de ir
    ao backend. Quando o envio falha, os dados locais continuam valendo.
-   **Injeção de dependência:** `dataModule` e `presentationModule`, em
    `di/AppModule.kt`, iniciados uma única vez por `initKoin()`.

O diagrama de camadas, o fluxo de estado e a justificativa dessas escolhas
(por que `StateFlow`, `UiState` selado, Koin e as alternativas descartadas)
estão em [`docs/arquitetura.md`](docs/arquitetura.md).

### 7.5 Versões das ferramentas

Valores conferidos em `gradle/libs.versions.toml`,
`gradle/wrapper/gradle-wrapper.properties` e nos arquivos Gradle:

| Componente | Versão configurada |
|---|---|
| Kotlin / Kotlin Multiplatform | 2.4.10 |
| Compose Multiplatform | 1.11.1 |
| Material 3 (Compose) | 1.11.0-alpha07 |
| Android Gradle Plugin | 9.1.1 |
| Gradle (wrapper) | 9.3.1 |
| Kotlin Coroutines | 1.11.0 |
| Lifecycle | 2.11.0 |
| Navigation Compose | 2.10.0-beta01 |
| Ktor (cliente e servidor) | 3.1.1 |
| Koin | 4.2.2 |
| kotlinx.serialization | 1.11.0 |
| kotlinx-datetime | 0.7.1 |
| Android SDK | compileSdk 37 · targetSdk 37 · minSdk 24 |
| Alvo de bytecode JVM | 11 |
| ktlint (plugin Gradle) / detekt | 12.1.1 / 1.23.6 |
| Android Studio | Não é fixado pelo repositório |

------------------------------------------------------------------------

## 8. Estrutura do projeto

### 8.1 Organização de módulos

A estrutura conhecida do projeto utiliza módulos de aplicação por
plataforma e um módulo compartilhado.

``` text
tripsplit/
├── .github/workflows/
│   ├── ci-verde.yaml                 # CI: ktlint, detekt, testes e build Android
│   └── release.yaml                  # Release: APK de debug anexado a cada tag v*
├── androidApp/                       # Ponto de entrada Android
├── desktopApp/                       # Ponto de entrada Desktop JVM
├── iosApp/                           # Projeto Xcode (ponto de entrada iOS)
├── server/                           # Backend Kotlin + Ktor
│   └── src/
│       ├── main/kotlin/com/imd/tripsplit/server/
│       └── test/kotlin/com/imd/tripsplit/server/
├── shared/                           # Código multiplataforma
│   └── src/
│       ├── commonMain/kotlin/com/imd/tripsplit/
│       │   ├── App.kt                # Raiz Compose (tema + navegação)
│       │   ├── di/                   # Módulos do Koin
│       │   ├── domain/               # Modelos, regras e contratos de repositório
│       │   ├── data/                 # Repositórios, clientes Ktor e dados locais
│       │   └── presentation/         # Telas, ViewModels e estados
│       ├── commonTest/
│       ├── androidMain/
│       ├── androidHostTest/
│       ├── iosMain/
│       ├── iosTest/
│       ├── jvmMain/
│       └── jvmTest/
├── config/detekt/detekt.yml
├── docs/                             # Arquitetura, Design System, proposta, telas
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

### 8.2 Pacote principal

O pacote Kotlin utilizado no projeto é:

``` text
com.imd.tripsplit
```

### 8.3 Organização interna do código compartilhado

A organização interna deve refletir as funcionalidades e
responsabilidades do aplicativo, evitando que todas as telas e regras
fiquem concentradas em poucos arquivos.

Árvore de `shared/src/commonMain/kotlin/com/imd/tripsplit/`:

``` text
com/imd/tripsplit/
├── App.kt                      # Raiz Compose (tema + navegação)
├── di/                         # Módulos do Koin
├── domain/
│   ├── model/                  # Trip, Participant, TripActivity, Despesa, Cobranca, User…
│   ├── repository/             # Contratos dos repositórios
│   ├── cobranca/               # Cálculo de acertos e regras de cobrança (CU06)
│   ├── validation/             # Regras de participantes e de datas
│   └── error/                  # FalhaDeRede
├── data/
│   ├── repository/             # Implementações dos repositórios
│   ├── remote/                 # Clientes Ktor, DTOs e endereço do backend
│   ├── local/                  # LocalDataManager (dados no aparelho)
│   └── storage/                # Arquivo JSON por plataforma (expect/actual)
└── presentation/
    ├── navigation/             # Rotas e NavHost
    ├── state/                  # UiState e mensagens de falha
    ├── theme/                  # Cores, tipografia, espaçamentos, formas
    ├── components/             # Componentes reutilizáveis
    ├── mapper/                 # Conversões entre domínio e estado de tela
    ├── cobranca/               # Textos do CU06
    └── screens/
        ├── login/              # Login, cadastro e recuperação de senha
        └── home/               # Home, perfil e viagem
            └── trip/           # Criação/edição, participantes, despesas e acertos
```

Os arquivos `Greeting.kt`, `GreetingUtil.kt` e `Platform.kt` vieram do
modelo inicial do projeto.

------------------------------------------------------------------------

## 9. Modelo conceitual de dados

Esta seção apresenta os principais conceitos do domínio do TripSplit.
Ela não substitui o modelo de persistência efetivamente implementado.

### 9.1 Entidades principais

  -----------------------------------------------------------------------
  Entidade                Descrição               Atributos conceituais
  ----------------------- ----------------------- -----------------------
  Viagem                  Agrupa participantes e  identificador, nome,
                          despesas de uma viagem. destino, datas

  Participante            Pessoa que participa de identificador, nome,
                          uma viagem.             vínculo com conta

  Despesa                 Gasto registrado dentro identificador,
                          de uma viagem.          descrição, valor, data,
                                                  pagador

  Divisão da despesa      Parcela atribuída a um  despesa, participante,
                          participante.           valor atribuído

  Pagamento/Acerto        Registro de um valor    identificador, origem,
                          quitado entre           destino, valor, status
                          participantes.          

  Usuário                 Pessoa que possui uma   identificador, nome,
                          conta no aplicativo.    e-mail
  -----------------------------------------------------------------------

**Modelos Kotlin implementados** (`domain/model`):

| Modelo | Campos principais |
|---|---|
| `Trip` | `id`, `userId` (criador), `title`, `destination`, `description`, `status` (`ONGOING`, `UPCOMING`, `FINISHED`), `startDate`, `endDate`, `totalAmount`, `myBalance`, `participants`, `activities` |
| `Participant` | `id`, `name`, `email?`, `hasAccount`, `userId?`, `role`, `isOrganizer`, `isCreator`, `contactOrPix?`, `avatarUrl?` |
| `TripActivity` | `id`, `title`, `dateHour`, `location`, `estimatedCost?`, `participantIds`, `remoteId?` |
| `Despesa` | `id`, `tripId`, `activityId?`, `descricao`, `valorTotal`, `pagadorId?`, `participantesIds`, `valoresPorParticipante`, `pagamentos`, `origem` (`MANUAL`, `ROTEIRO`), `data` |
| `PagamentoDespesa` | `id`, `participanteId`, `valor` (quanto o participante devolveu ao pagador) |
| `Cobranca` | `id`, `tripId`, `despesaId`, `activityId?`, `descricao`, `credorId`, `devedorId`, `valor`, `criadaEm`, `status` (`PENDENTE`, `AGUARDANDO_CONFIRMACAO`, `PAGA`, `CANCELADA`) |
| `User` | `id`, `name`, `email`, `password`, `birthDate?` |

Comparando com a tabela conceitual: a "divisão da despesa" é o mapa
`valoresPorParticipante` dentro de `Despesa`, e o "pagamento/acerto" é
`PagamentoDespesa`, sempre do participante para o pagador da despesa.

### 9.2 Relacionamentos conceituais

``` text
USUÁRIO       1 ───── N VIAGEM (como criador, por Trip.userId)
USUÁRIO       1 ───── N PARTICIPANTE (vínculo opcional, por userId ou e-mail)
VIAGEM        1 ───── N PARTICIPANTE
VIAGEM        1 ───── N DESPESA
DESPESA       1 ───── N DIVISÃO_DESPESA
PARTICIPANTE  1 ───── N DIVISÃO_DESPESA
PARTICIPANTE  1 ───── N DESPESA (como pagador)
PARTICIPANTE  1 ───── N PAGAMENTO (como quem paga ao pagador da despesa)
DESPESA       1 ───── N COBRANÇA (uma por participante cobrado)
VIAGEM        1 ───── N ATIVIDADE (roteiro)
```

### 9.3 Participante com e sem conta

O modelo deve distinguir a pessoa registrada como participante da
eventual conta de usuário.

Um participante sem conta continua sendo uma pessoa considerada na
divisão das despesas. A associação a uma conta deve ser opcional no
modelo conceitual.

**Representação atual:** `Participant.hasAccount` indica se a pessoa tem
conta. Com conta, o participante é vinculado ao usuário por `userId` ou,
na falta dele, pelo e-mail. Ao adicionar alguém com conta, o app procura
o usuário pelo e-mail e preenche o `userId`.

**TO DO ---** Não há verificação contra participantes duplicados, como o
mesmo e-mail duas vezes na mesma viagem.

### 9.4 Persistência

**No aparelho:** um arquivo JSON, `tripsplit_db.json`, gravado pelo
`LocalDataManager` por meio de `PlatformStorage` (expect/actual):

| Plataforma | Local do arquivo |
|---|---|
| Android | Diretório interno do app (`filesDir`) |
| Desktop | `~/.tripsplit/` |
| iOS | Pasta Documents do app |

| Dado | No aparelho | No backend |
|---|---|---|
| Usuários e sessão | Arquivo JSON | Não |
| Viagens, participantes e roteiro | Arquivo JSON | Sim |
| Cobranças (CU06) | Arquivo JSON | Sim |
| Despesas e pagamentos | Só em memória (`DespesasRepositoryImpl`) | Não |

**Sincronização:** ao abrir a Home, o app busca as viagens e as
cobranças no backend. Os dados do servidor substituem os locais, exceto
os que foram alterados no aparelho e ainda não foram enviados.

**Migrações:** não há. O JSON é lido com `ignoreUnknownKeys` e valores
padrão, então campos novos não quebram arquivos antigos.

**Limitações conhecidas:**

-   As despesas se perdem quando o app é fechado. O `LocalDataManager`
    já tem funções para salvar despesas, mas o repositório não as usa.
-   A senha do usuário fica em texto puro no arquivo local. Isso é
    aceitável só como protótipo acadêmico.
-   O backend guarda tudo em memória e não tem autenticação.

------------------------------------------------------------------------

## 10. Navegação e telas

### 10.1 Áreas do aplicativo

As telas devem apoiar o fluxo de organização da viagem, registro de
gastos e acompanhamento dos acertos.

| Área | Finalidade | Situação no código |
|---|---|---|
| Login | Acesso à conta | Implementada (conta local) |
| Cadastro | Criação de conta | Implementada (conta local) |
| Recuperação de senha | Apoio ao acesso | Tela existe, mas o link "Esqueceu a senha?" ainda não leva a nenhuma rota |
| Home | Lista de viagens com filtros por status e aviso de pendências (CU06) | Implementada |
| Nova viagem | Criar viagem, roteiro e participantes | Implementada |
| Detalhes/edição da viagem | Dados, roteiro, participantes, resumo financeiro e pendências | Implementada |
| Resumo da viagem | Diálogo exibido ao tocar numa viagem finalizada | Implementada |
| Despesas | Registrar, editar e excluir gastos | Implementada |
| Acertos da despesa | Pagamentos, Pix e cobranças | Implementada |
| Perfil | Dados do usuário e logout | Implementada |

### 10.2 Navegação

O projeto utiliza Navigation Compose/Kotlin Serialization conforme a
estrutura de rotas adotada no desenvolvimento.

Rotas definidas em `presentation/navigation/Route.kt`:

| Rota | Tela |
|---|---|
| `Login` | Login (destino inicial) |
| `Register` | Cadastro |
| `Home` | Lista de viagens |
| `Perfil` | Perfil e logout |
| `NewTrip` | Criação de viagem |
| `TripDetail(tripId)` | Detalhes e edição da viagem; deep link `tripsplit://trip` |
| `TripExpenses(tripId)` | Despesas da viagem |
| `DespesaAcertos(tripId, despesaId)` | Acertos e cobranças de uma despesa |

A navegação deve transportar identificadores necessários, como `tripId`,
evitando depender de objetos completos passados diretamente entre telas.

**TO DO ---** Criar a rota da recuperação de senha. O componente
`TripDetailsScreen` também existe, mas não está em nenhuma rota.

### 10.3 Fluxo principal

``` text
Login ──> Cadastro
  |
  v
Home (aviso de pendências)
  |
  +----> Nova viagem: dados, datas, roteiro e participantes
  |
  v
Detalhes da viagem (cartão de valor a pagar, se houver)
  |
  +----> Participantes: adicionar, editar, excluir
  |
  +----> Gerenciar despesas
            |
            v
        Despesas: registrar (pagador, participantes, divisão)
            |
            v
        Acertos da despesa: pagamentos, Pix, cobrar e confirmar recebimento
```

### 10.4 Responsabilidade das telas

As telas devem receber os dados e callbacks necessários para apresentar
o conteúdo e comunicar ações. A navegação deve permanecer concentrada na
camada responsável por coordenar as rotas, evitando acoplamento
desnecessário entre telas.

------------------------------------------------------------------------

## 11. Design System

O TripSplit possui uma identidade visual baseada em tons de azul, verde
e laranja, com cores de fundo claras e suporte a tema escuro.

### 11.1 Paleta de cores

| **Token**   | **Nome**     | **Hex**   | **Uso**                  |
|-------------|--------------|-----------|--------------------------|
| `Primary`   | Azul Oceano  | `#2563EB` | Ações principais         |
| `Secondary` | Verde Viagem | `#16A34A` | Sucesso / saldo positivo |
| `Accent`    | Laranja      | `#F97316` | Viagens / destaques      |

---

### 11.2 Cores de superfície

| **Token**    | **Nome**       | **Hex**   | **Uso**            |
|--------------|----------------|-----------|--------------------|
| `Background` | Branco Azulado | `#F8FAFC` | Fundo das telas    |
| `Surface`    | Branco         | `#FFFFFF` | Cards e containers |
| `Border`     | Cinza Claro    | `#E2E8F0` | Bordas e divisores |

---

### 11.3 Cores de texto

| **Token**       | **Nome**         | **Hex**   | **Uso**                 |
|-----------------|------------------|-----------|-------------------------|
| `TextPrimary`   | Azul Quase Preto | `#172033` | Texto principal         |
| `TextSecondary` | Cinza Azulado    | `#64748B` | Texto secundário        |
| `TextDisabled`  | Cinza            | `#94A3B8` | Elementos desabilitados |

---

### 11.4 Cores semânticas

| **Token** | **Hex**   | **Significado**      |
|-----------|-----------|----------------------|
| `Success` | `#16A34A` | Positivo / concluído |
| `Error`   | `#DC2626` | Dívida / erro        |
| `Warning` | `#EAB308` | Atenção              |
| `Info`    | `#2563EB` | Informação           |

### 11.5 Princípios visuais

- Azul como cor de identidade e ação principal.
- Verde para comunicar estados positivos e informações financeiras
  favoráveis.
- Laranja para chamar atenção para ações ou informações que exigem
  destaque.
- Fundos claros e superfícies com contraste suficiente.
- Componentes reutilizáveis e consistentes.
- Suporte a tema escuro.

---

### 11.6 Tipografia, espaçamento e componentes

O projeto utiliza tokens de tema e espaçamento para evitar valores
visuais repetidos diretamente nas telas.

Tokens definidos em `presentation/theme`:

| Tipografia (`Type.kt`) | Tamanho | Peso |
|---|---|---|
| `displayLarge` | 32sp | Bold |
| `headlineLarge` | 28sp | Bold |
| `headlineMedium` | 24sp | Bold |
| `headlineSmall` | 20sp | SemiBold |
| `bodyLarge` | 18sp | Normal |
| `bodyMedium` | 16sp | Normal |
| `bodySmall` | 14sp | Normal |
| `labelSmall` | 12sp | Medium |

| Espaçamento (`Spacing.kt`) | XS | SM | MD | LG | XL | 2XL | 3XL | 4XL |
|---|---|---|---|---|---|---|---|---|
| Valor | 4dp | 8dp | 12dp | 16dp | 24dp | 32dp | 40dp | 48dp |

| Raio (`Shapes.kt`) | Valor | Uso |
|---|---|---|
| `RadiusSM` | 8dp | Badges, tags, botões pequenos |
| `RadiusMD` | 12dp | Campos de texto, botões padrão |
| `RadiusLG` | 16dp | Cards pequenos e modais |
| `RadiusXL` | 24dp | Cards de destaque, formulários |

**TO DO ---** Documentar elevações e especificações de componentes,
seguindo o `docs/designSystem.md`.

---

### 11.7 Referência oficial

A documentação completa do Design System está disponível no arquivo
[`docs/designSystem.md`](https://github.com/moveis-tripsplit/tripsplit/blob/main/docs/designSystem.md),
no repositório oficial do TripSplit.

------------------------------------------------------------------------

## 12. Casos de uso

### 12.1 Atores principais

-   Usuário autenticado.
-   Organizador da viagem.
-   Participante com conta.
-   Participante sem conta, representado no registro da viagem.

### 12.2 Identificação dos casos de uso

O projeto possui uma referência a casos de uso numerados de **CU01 a
CU14**.

**TO DO ---** Inserir a tabela oficial com o nome, ator, pré-condições e
pós-condições de cada CU01--CU14. A descrição individual de todos os
casos não está suficientemente registrada nesta versão da documentação e
não deve ser inventada.

### 12.3 Modelo de descrição recomendado

Para manter consistência, cada caso de uso deve apresentar:

  Campo                 Conteúdo
  --------------------- -------------------------------------------------
  Identificador         CUxx
  Nome                  Nome da funcionalidade.
  Ator principal        Quem inicia a ação.
  Objetivo              Resultado esperado.
  Pré-condições         O que precisa ser verdadeiro antes da execução.
  Fluxo principal       Sequência normal de ações.
  Fluxos alternativos   Variações e situações de exceção.
  Pós-condições         Estado do sistema após a execução.

### 12.4 CU06 --- Cobrar dívida

| Campo | Conteúdo |
|---|---|
| Identificador | CU06 |
| Nome | Cobrar dívida |
| Ator principal | Responsável pela despesa (quem pagou a conta) |
| Objetivo | Avisar quem participou da divisão e ainda deve que há um valor a pagar |
| Pré-condições | A despesa tem um pagador e a pessoa cobrada faz parte da divisão com valor pendente |
| Pós-condições | A cobrança fica registrada com o status `PENDENTE`, `AGUARDANDO_CONFIRMACAO` ou `PAGA` |

**Fluxo principal**

1.  Na tela de acertos da despesa, o responsável toca em **Cobrar**.
2.  A cobrança é salva no aparelho e enviada ao backend.
3.  Ao abrir o app, a pessoa cobrada vê na página inicial: *"Você tem
    uma pendência de R\$ 50,00 com Ana na viagem Praia 2027, na atividade
    Passeio de barco."* O card da viagem fica com borda vermelha e o selo
    "Você deve R\$ 50,00".
4.  Dentro da viagem, um cartão de borda vermelha mostra o valor, o Pix do
    responsável e o botão **Já paguei**.
5.  O responsável vê "*Bruno* informou que pagou" e toca em **Confirmar
    recebimento**. O pagamento entra nos acertos e o aviso some.

**Fluxos alternativos**

-   **Participante sem conta:** **Cobrar por mensagem** registra a
    cobrança e copia um texto com o valor e o Pix, para enviar por
    WhatsApp ou SMS.
-   **Não recebi:** a cobrança volta a ficar pendente para a pessoa.
-   **Pagamento registrado direto nos acertos** ("Marcar como pago"): a
    cobrança é quitada automaticamente.
-   **Sem conexão:** a cobrança fica salva no aparelho e é reenviada na
    próxima atualização.
-   **Cobrar de novo:** a mesma pessoa só pode ser cobrada outra vez pela
    mesma despesa depois de 24 horas.

**Fora do escopo:** notificações push (RF26, P3). O aviso aparece quando a
pessoa abre o aplicativo ou entra na viagem.

**Limitação atual:** as despesas ainda ficam só na memória do aparelho
(`DespesasRepositoryImpl`). As cobranças guardam o valor e a descrição no
momento da cobrança, para a pessoa cobrada ver o aviso no próprio aparelho.

------------------------------------------------------------------------

## 13. Testes e qualidade

### 13.1 Objetivo

Os testes devem verificar o comportamento das funcionalidades,
principalmente os cálculos financeiros e a consistência dos dados
relacionados às viagens.

### 13.2 Testes prioritários

-   Criação e consulta de viagens.
-   Inclusão de participantes com conta.
-   Inclusão de participantes sem conta.
-   Registro de despesas.
-   Identificação do pagador.
-   Seleção dos participantes que dividem uma despesa.
-   Divisão igualitária e tratamento de centavos.
-   Atualização dos valores pagos e pendentes.
-   Cálculo do resumo financeiro.
-   Navegação entre as telas.
-   Comportamento em diferentes plataformas.

**Testes existentes:**

| Arquivo | O que cobre |
|---|---|
| `commonTest/UiStateTest` | Conversão para `UiState` e filtro de viagens por status |
| `commonTest/AppModuleTest` | Montagem dos módulos Koin e criação de todos os ViewModels |
| `commonTest/TripParticipantCrudTest` | Permissões de participantes (adicionar, editar, excluir, mudar papel) e de edição da viagem |
| `commonTest/ActivityApiClientTest` | Cliente HTTP das atividades (MockEngine) |
| `commonTest/TripRemoteRepositoryTest` | Busca e sincronização de viagens com o backend |
| `commonTest/FalhaDeRedeViewModelTest` | Mensagens por tipo de falha de rede e dados mantidos na tela |
| `commonTest/CobrarDividaTest` | Divisão em centavos, valor pendente e regras de cobrança (CU06) |
| `commonTest/CobrarDividaViewModelTest` | Fluxo do CU06 nos ViewModels de acertos, Home e viagem |
| `commonTest/CobrancaApiClientTest` | Cliente HTTP das cobranças (MockEngine) |
| `jvmTest/ArchitectureTest` | Direção das dependências entre as camadas |
| `server/.../TripRoutesTest` | Rotas de viagens, participantes e atividades |
| `server/.../CobrancaRoutesTest` | Rotas e validações das cobranças |

### 13.3 Testes multiplataforma conhecidos

Comandos para executar os testes por alvo:

``` powershell
.\gradlew.bat :shared:jvmTest
.\gradlew.bat :server:test
.\gradlew.bat :shared:testAndroidHostTest
.\gradlew.bat :shared:iosSimulatorArm64Test
```

O `testAndroidHostTest` exige o Android SDK instalado.

A disponibilidade do alvo iOS depende do ambiente de compilação e das
ferramentas Apple instaladas.

### 13.4 Qualidade e integração contínua

O repositório possui uma verificação obrigatória de CI identificada como
`build-and-lint`, definida em `.github/workflows/ci-verde.yaml`.

| Item | Configuração |
|---|---|
| Eventos | `push` e `pull_request` para a `main` |
| Ambiente | `ubuntu-latest` com JDK 17 (Temurin) e cache do Gradle e do Kotlin/Native |
| Concorrência | Uma nova execução cancela a anterior da mesma branch |
| Passo 1 | `./gradlew ktlintCheck`: estilo de código (`.editorconfig`, máximo de 200 colunas) |
| Passo 2 | `./gradlew detekt`: análise estática (`config/detekt/detekt.yml`, máximo de 120 colunas) |
| Passo 3 | `./gradlew :shared:jvmTest :server:test`: testes do módulo compartilhado (incluindo o `ArchitectureTest`) e do backend |
| Passo 4 | `./gradlew :androidApp:assembleDebug`: compilação do app Android |

Para corrigir o estilo automaticamente, use `./gradlew ktlintFormat`.

### 13.5 Release com APK de debug

O workflow `.github/workflows/release.yaml` roda quando uma tag no formato
`v*` é enviada. Ele executa os testes, gera o `assembleDebug` e cria uma
release no GitHub com o arquivo `tripsplit-<tag>-debug.apk` anexado.

``` bash
git checkout main && git pull
git tag v1.0.0
git push origin v1.0.0
```

A release aparece em
[Releases](https://github.com/moveis-tripsplit/tripsplit/releases) quando o
workflow termina. O APK aponta para o backend em `10.0.2.2:8080`, então
funciona no emulador com o `:server:run` rodando no computador.

------------------------------------------------------------------------

## 14. Configuração e execução

### 14.1 Ferramentas

-   Android Studio.
-   Kotlin Multiplatform Plugin.
-   Gradle Wrapper do repositório.
-   Git.
-   JDK compatível com a configuração Gradle do projeto.
-   Xcode para compilação e execução do iOS.

### 14.2 Clonar o projeto

``` bash
git clone https://github.com/moveis-tripsplit/tripsplit.git
cd tripsplit
```

### 14.3 Sincronizar o Gradle

Abra o projeto no Android Studio e aguarde a sincronização do Gradle.
Utilize o Gradle Wrapper incluído no repositório para executar as
tarefas.

No Windows PowerShell:

``` powershell
.\gradlew.bat tasks
```

### 14.4 Executar por plataforma

**Backend (módulo `:server`)**

O aplicativo busca as viagens no backend Kotlin + Ktor que fica no módulo
`server/`. Suba o servidor antes de abrir o app:

``` powershell
.\gradlew.bat :server:run
```

O servidor escuta em `http://localhost:8080` (ou na porta definida na
variável de ambiente `PORT`) e já começa com viagens de exemplo, mantidas em
memória. Rotas principais:

| Método | Rota | Descrição |
|---|---|---|
| GET | `/api/v1/trips` | Lista as viagens |
| GET | `/api/v1/trips/{tripId}` | Busca uma viagem |
| PUT | `/api/v1/trips/{tripId}` | Cria ou atualiza uma viagem |
| GET/POST | `/api/v1/trips/{tripId}/participants` | Lista ou adiciona participantes |
| PUT/DELETE | `/api/v1/trips/{tripId}/participants/{id}` | Edita ou remove um participante |
| GET/POST | `/api/v1/trips/{tripId}/activities` | Lista ou adiciona atividades |
| PUT/DELETE | `/api/v1/trips/{tripId}/activities/{id}` | Edita ou remove uma atividade |
| GET | `/api/v1/cobrancas[?tripId=]` | Lista as cobranças (CU06) |
| PUT | `/api/v1/cobrancas/{id}` | Cria ou atualiza uma cobrança (CU06) |

O endereço do backend é declarado por plataforma em
`shared/src/*Main/kotlin/com/imd/tripsplit/data/remote/BackendConfig.*.kt`:

| Plataforma | Endereço |
|---|---|
| Android (emulador) | `http://10.0.2.2:8080` (o computador que roda o emulador) |
| Desktop | `http://localhost:8080`, ou o valor da variável `TRIPSPLIT_BACKEND_URL` |
| iOS (simulador) | `http://localhost:8080` |

Em um celular Android físico, troque o endereço em
`BackendConfig.android.kt` pelo IP do computador na rede local e inclua esse
IP em `androidApp/src/main/res/xml/network_security_config.xml`.

Comandos registrados para as configurações do projeto:

**Android**

``` powershell
.\gradlew.bat :androidApp:assembleDebug   # gera o APK em androidApp/build/outputs/apk/debug/
.\gradlew.bat :androidApp:installDebug    # gera e instala no emulador ou aparelho conectado
```

Também é possível rodar pelo Android Studio, escolhendo a configuração
`androidApp` e clicando em *Run*.

**Desktop JVM**

``` powershell
.\gradlew.bat :desktopApp:run
```

Para execução contínua durante o desenvolvimento, quando suportado pela
configuração do projeto:

``` powershell
.\gradlew.bat :desktopApp:hotRun --auto
```

**iOS**

A compilação e execução do aplicativo iOS exigem macOS e Xcode. O
projeto iOS utiliza o módulo `iosApp` como ponto de entrada da
plataforma.

### 14.5 Observações sobre ambiente

-   O Android pode ser desenvolvido e executado em Windows, desde que o
    ambiente Android esteja configurado.
-   O alvo Desktop JVM pode ser executado em ambiente compatível com a
    configuração Gradle.
-   A compilação e execução local do iOS exigem macOS e Xcode.

**Versões conhecidas:**

-   **JDK:** o CI usa o 17. O código é compilado para bytecode JVM 11.
-   **Android:** o app roda a partir do Android 7.0 (`minSdk 24`) e
    compila com o SDK 37, que precisa estar instalado.
-   **Sistemas operacionais:** Android e Desktop funcionam em Linux,
    macOS e Windows. iOS exige macOS.

**TO DO ---** Registrar as versões mínimas de Android Studio e Xcode.

------------------------------------------------------------------------

## 15. Organização da equipe e desenvolvimento

### 15.1 Equipe

  Integrante         Participação
  ------------------ -------------------------------
  Thereza Angélica   Desenvolvimento do TripSplit.
  Beatriz Camilo     Desenvolvimento do TripSplit.
  Clara Macedo       Desenvolvimento do TripSplit.
  Fernando Santos    Desenvolvimento do TripSplit.

**TO DO ---** Atualizar a tabela com as responsabilidades atuais de cada
integrante, módulos atribuídos e responsáveis por revisão.

### 15.2 Organização do trabalho

O desenvolvimento deve ser acompanhado pelo quadro de tarefas do GitHub,
mantendo as atividades relacionadas a funcionalidades, correções, testes
e documentação.

### 15.3 Git e branches

Convenções de branches registradas para o projeto:

  Prefixo       Finalidade            Exemplo
  ------------- --------------------- ----------------------------
  `feat/`       Nova funcionalidade   `feat/login`
  `fix/`        Correção de defeito   `fix/top-safe-area`
  `hotfix/`     Correção urgente      `hotfix/navigation-crash`
  `refactor/`   Refatoração           `refactor/register-screen`
  `docs/`       Documentação          `docs/readme`
  `test/`       Testes                `test/expense-calculation`
  `chore/`      Manutenção            `chore/update-gradle`

**Na prática:** as branches recentes seguem o formato
`<tipo>-<número da issue>-<descrição>`, por exemplo
`feat-59-organização-da-arquitetura-em-camadas` e
`feat-7-cu06-cobrar-divida`.

### 15.4 Commits

O projeto utiliza convenção inspirada em Conventional Commits:

  Tipo         Uso
  ------------ -------------------------------------------------
  `feat`       Nova funcionalidade.
  `fix`        Correção de defeito.
  `refactor`   Refatoração sem alteração funcional pretendida.
  `test`       Inclusão ou alteração de testes.
  `docs`       Alterações na documentação.
  `chore`      Tarefas de manutenção.
  `ci`         Configuração de integração contínua.
  `perf`       Melhoria de desempenho.
  `build`      Alterações no sistema de build.

Exemplos:

``` text
feat(home): exibir carregamento, lista vazia, sucesso e erro na lista de viagens
refactor(arch): separar domínio, dados e apresentação e injetar repositórios com Koin
chore(deps): adicionar Koin 4.2.2 para injeção de dependências
chore(test): verificar montagem dos módulos Koin e dependências entre camadas
```

As mensagens recentes são escritas em português e usam escopo entre
parênteses.

### 15.5 Pull Requests

O fluxo de colaboração deve utilizar branches por tarefa e revisão antes
da integração à branch principal.

O check `build-and-lint` (seção 13.4) precisa passar.

**TO DO ---** Registrar as regras de proteção da branch principal, a
exigência de aprovação e o modelo de Pull Request.

------------------------------------------------------------------------

## 16. Estado atual e pendências

### 16.1 Informações e decisões conhecidas

-   [x] O projeto se chama TripSplit.
-   [x] O objetivo é organizar e dividir despesas de viagens em grupo.
-   [x] O projeto utiliza Kotlin, Kotlin Multiplatform e Compose
    Multiplatform.
-   [x] Existem os módulos `shared`, `androidApp`, `iosApp`,
    `desktopApp` e `server`.
-   [x] O pacote principal é `com.imd.tripsplit`.
-   [x] A arquitetura é MVVM com Repository, em camadas
    `domain`/`data`/`presentation`, e com injeção de dependência pelo
    Koin (seção 7.4).
-   [x] O app busca e envia dados ao backend Ktor com o Ktor Client.
-   [x] O domínio contempla viagens, participantes, roteiro, despesas,
    pagamentos e cobranças.
-   [x] O projeto considera participantes sem conta (seção 9.3).
-   [x] A divisão de despesas tem os modos simples e personalizado
    (seção 4.4).
-   [x] Os valores pagos e pendentes são acompanhados na tela de acertos
    (seção 4.5).
-   [x] O CU06 (cobrar dívida) está implementado (seção 12.4).
-   [x] O Design System utiliza azul, verde e laranja como cores
    principais.
-   [x] O CI verifica ktlint, detekt, os testes e o build Android (seção 13.4).
-   [x] Cada tag `v*` gera uma release com o APK de debug (seção 13.5).
-   [x] A arquitetura e o gerenciamento de estado estão documentados em
    `docs/arquitetura.md`.
-   [x] O projeto utiliza GitHub e fluxo de branches por
    funcionalidade/correção.
-   [x] Há referência a casos de uso CU01--CU14.

### 16.2 Pendências para completar esta documentação

-   [ ] **TO DO:** Inserir a descrição oficial dos casos de uso
    CU01--CU14. Só o CU06 está descrito, e o `docs/proposta.md` não traz
    os demais.
-   [x] Atualizar a árvore de diretórios com a estrutura real (seções 8.1
    e 8.3).
-   [x] Registrar as versões das ferramentas e bibliotecas (seção 7.5).
-   [x] Documentar os modelos Kotlin existentes (seção 9.1).
-   [x] Documentar a estratégia de persistência (seção 9.4).
-   [x] Formalizar o algoritmo de divisão e arredondamento (seção 6.2).
-   [ ] **TO DO:** Formalizar a consolidação de saldos entre despesas
    (seção 6.3). O cálculo por despesa já está documentado.
-   [x] Descrever o fluxo de cobrança via Pix e seus limites (seções 4.6
    e 12.4).
-   [x] Completar a especificação das telas e rotas (seção 10).
-   [ ] **TO DO:** Inserir a divisão atual de responsabilidades da
    equipe.
-   [x] Documentar o workflow de CI e o check `build-and-lint` (seção
    13.4).
-   [ ] **TO DO:** Registrar as regras de proteção da branch principal
    e o modelo de Pull Request.
-   [ ] **TO DO:** Registrar os critérios de aceite definidos para a
    entrega acadêmica.

### 16.3 Pendências de produto e implementação

-   [x] Funcionalidades implementadas e planejadas: veja as seções 10.1
    e 16.1.
-   [x] Regras de edição e exclusão de despesas: qualquer pessoa com
    acesso à viagem edita ou exclui, e a exclusão pede confirmação
    (seção 4.3).
-   [x] Permissões de organizadores e participantes (seção 3.2).
-   [x] Modos de divisão: simples e personalizada, sem pesos nem
    percentuais (seção 4.4).
-   [x] Comportamento de participantes sem conta: entram na divisão e
    são cobrados por mensagem copiada (seções 9.3 e 12.4).
-   [x] Atualização do status de pagamento (seção 4.5).
-   [x] Sincronização entre dispositivos: viagens, participantes, roteiro
    e cobranças passam pelo backend; despesas e usuários, não (seção
    9.4).
-   [ ] **TO DO:** Persistir as despesas no aparelho e enviá-las ao
    backend.
-   [ ] **TO DO:** Ligar a tela de recuperação de senha à navegação.
-   [ ] **TO DO:** Adicionar o campo de destino ao formulário da viagem.
-   [ ] **TO DO:** Impedir participantes duplicados na mesma viagem.
-   [ ] **TO DO:** Informar as pendências financeiras ao excluir um
    participante (seção 4.2).
-   [ ] **TO DO:** Decidir se despesas e pagamentos devem ser restritos
    a algum papel (seção 3.2).
-   [ ] **TO DO:** Autenticação no backend e armazenamento seguro de
    senhas.
-   [x] Executar os testes no CI (seção 13.4).

------------------------------------------------------------------------

## 17. Histórico de alterações

| Versão | Data | Alterações |
|---|---|---|
| 1.0 | Novembro de 2026 | Primeira versão da documentação. |
| 1.2 | 30/11/2026 | Início rápido no topo, `docs/arquitetura.md` (camadas e gerenciamento de estado), testes no CI (seção 13.4) e release com APK de debug (seção 13.5). |
| 1.1 | 30/11/2026 | Documentação atualizada com o que já está implementado: arquitetura em camadas com Koin, backend Ktor e Ktor Client, persistência, permissões, modos de divisão, arredondamento, Pix, rotas, testes, CI, versões e CU06 (cobrar dívida). Corrigido o nome de um integrante na seção 15.1. |

------------------------------------------------------------------------

## Documentos complementares

Os seguintes documentos podem detalhar aspectos específicos do projeto:

-   [`docs/arquitetura.md`](docs/arquitetura.md) --- diagrama de
    camadas, fluxo de estado e justificativa das decisões de arquitetura.
-   [`docs/designSystem.md`](docs/designSystem.md) --- identidade
    visual, tokens e componentes.
-   [`docs/proposta.md`](docs/proposta.md) --- proposta inicial do
    projeto (visão geral, requisitos e arquitetura planejada).
-   [`docs/README_LOGIN_TUTORIAL.md`](docs/README_LOGIN_TUTORIAL.md) ---
    guia de estudo sobre a construção da tela de login.
-   [`docs/interface/`](docs/interface/) --- telas de login e de
    cadastro de viagem.
-   **TO DO:** criar o `CONTRIBUTING.md` com as convenções de
    contribuição (hoje elas estão nas seções 15.3 a 15.5).
-   **TO DO:** criar ou atualizar documentação dos casos de uso.

------------------------------------------------------------------------

*TripSplit --- Projeto acadêmico de Desenvolvimento para Dispositivos
Móveis.*

> **Manutenção:** manter este documento alinhado ao código e às decisões
> da equipe. Ao concluir uma funcionalidade, atualizar sua situação e
> substituir os itens `TO DO` correspondentes por informações
> verificadas.
