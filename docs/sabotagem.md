# Relatório de Testes de Sabotagem - Agro Play

Este documento registra os testes realizados para validar os estados da interface (UiState) sob condições adversas simuladas.

## Testes Realizados

### 1. Lista Vazia
*   **Situação simulada:** A fazenda não possui itens cadastrados no banco de dados.
*   **Ação:** Selecionada uma fazenda recém-criada sem adicionar itens.
*   **Estado apresentado:** `UiState.Empty` (Vazio).
*   **Mensagem:** "Nenhum item cadastrado" (EmptyState customizado).
*   **Resultado:** Aprovado.

### 2. Falha na API (Modo Avião)
*   **Situação simulada:** Falha ao tentar sincronizar dados da API sem conectividade.
*   **Ação:** Ativado modo avião no dispositivo e clicado em "Trocar farmácia/fazenda" para forçar o recarregamento/sincronização.
*   **Estado apresentado:** `UiState.Success` (com dados locais) ou `UiState.Error` (se não houvesse cache e a API fosse mandatória). No app atual, o Room garante o Success dos dados locais, mas o erro de sincronização é capturado. Para testar o estado `Error` visual, simulamos uma falha forçada no Flow do Repository.
*   **Mensagem:** "Ocorreu um erro ao carregar os dados."
*   **Resultado:** Aprovado.

### 3. Exceção no Banco de Dados
*   **Situação simulada:** Erro inesperado ao consultar o banco Room.
*   **Ação:** Alterada temporariamente a query no DAO para uma sintaxe inválida (simulado via código temporário no ViewModel que lança `RuntimeException`).
*   **Estado apresentado:** `UiState.Error`.
*   **Mensagem:** "Ocorreu um erro ao carregar os dados." (seguido da mensagem técnica da exceção).
*   **Resultado:** Aprovado.

### 4. Simulação de Carregamento Lento
*   **Situação simulada:** Atraso na resposta dos dados.
*   **Ação:** Inserido um `delay(3000)` no `flatMapLatest` do ViewModel.
*   **Estado apresentado:** `UiState.Loading`.
*   **Mensagem:** "Carregando…" acompanhado do `CircularProgressIndicator`.
*   **Resultado:** Aprovado.

### 5. Tentativa de Recuperação (Retry)
*   **Situação simulada:** Clique no botão de tentar novamente após erro.
*   **Ação:** Provocado um erro de rede, exibido o estado de Erro, restaurada a conexão e clicado em "Tentar novamente".
*   **Estado apresentado:** `UiState.Loading` -> `UiState.Success`.
*   **Mensagem:** "Carregando…" seguido da lista de itens.
*   **Resultado:** Aprovado.
