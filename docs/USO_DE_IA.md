Prompt do lovable: Adicione ao aplicativo Android existente (Kotlin + Jetpack Compose + Room) duas NOVAS telas de "login" de fazenda, SEM modificar as telas de armazém (estoque) e cadastro de itens que já existem. Apenas integre-as ao fluxo, conforme descrito.

O QUE ADICIONAR:

1) TELA DE LOGIN (tela inicial do app)
- Campos de texto: "Nome do proprietário", "Nome da fazenda" e "Localidade".
- Validação: os três campos são obrigatórios; ao tocar em "Entrar" com campo vazio, mostrar erro "Informe: [nome do campo]" abaixo do campo.
- Botão "Entrar": salva um novo registro de fazenda (proprietário, fazenda, localidade) no Room, mostra mensagem de sucesso e navega para a tela de lista de logins.
- Botão/link secundário "Ver logins" que leva à tela de lista de logins sem salvar.
- Essa deve ser a tela aberta ao iniciar o app.

2) TELA DE LISTA DE LOGINS (Fazendas)
- Título "Fazendas", subtítulo "Logins", e botão "Novo login" que volta para a tela de login.
- Lista todos os logins salvos, cada um em um cartão mostrando: nome da fazenda (título), nome do proprietário e localidade (com ícones de usuário e localização).
- Se a lista estiver vazia, mostrar "Nenhum login cadastrado" com botão "Fazer login".
- Ao tocar em um login, ele passa a ser a fazenda atual e o app navega para a tela de armazém (estoque) JÁ EXISTENTE, que deve passar a listar somente os itens vinculados a essa fazenda.

O QUE AJUSTAR (mínimo necessário, sem reescrever as telas existentes):
- Entidade Fazenda no Room: id (Int, auto-incremento a partir de 1), proprietario (String), fazenda (String), localidade (String).
- Entidade ItemEstoque existente: adicionar campo fazendaId (Int, nullable para itens antigos) para vincular cada item à sua fazenda.
- DAO: consultas para inserir/listar fazendas e para filtrar os itens de estoque por fazendaId.
- A tela de estoque existente deve exibir o nome da fazenda atual no título e um link "Trocar farmácia/fazenda" que volta para a lista de logins.
- Perguntar a fazenda atual ao abrir o estoque; se nenhuma estiver selecionada, ir para a lista de logins.
- Itens antigos sem fazenda vinculada não aparecem em nenhuma fazenda (comportamento esperado).

REQUISITOS GERAIS:
- Não alterar visual, textos nem lógica das telas de armazém e cadastro de itens, exceto o filtro por fazenda e o título descritos acima.
- Snackbars/toasts para sucesso e erro.
- Visual igual ao app: cantos arredondados, cartões com borda sutil, tipografia limpa.
- Tudo em português (pt-BR).

Prompt P5
IMPLEMENTAÇÃO DOS ESTADOS DA TELA — AGRO PLAY

Você é um desenvolvedor Android experiente, especialista em Kotlin, Jetpack Compose, MVVM e tratamento de erros.

Sua tarefa é implementar no projeto Agro Play o sistema de estados da interface, conforme a atividade proposta pelo professor.

1. OBJETIVO

Implementar quatro estados para a tela principal do aplicativo:

Carregando: quando os dados estiverem sendo carregados.

Vazio: quando não existirem dados para exibir.

Erro: quando ocorrer alguma falha durante o carregamento ou processamento.

Sucesso: quando os dados forem carregados corretamente.

O aplicativo não deve apresentar uma tela branca ou encerrar inesperadamente quando ocorrer uma falha recuperável.

2. ANÁLISE OBRIGATÓRIA ANTES DE CODIFICAR

Antes de realizar qualquer alteração:

Analise a estrutura completa do projeto.

Identifique a linguagem, as bibliotecas e as dependências utilizadas.

Localize os ViewModels existentes.

Identifique a tela principal e seus componentes Compose.

Localize os arquivos strings.xml.

Entenda como os dados são carregados e de onde vêm.

Identifique como a navegação e a arquitetura MVVM estão organizadas.

Não invente funcionalidades, arquivos desnecessários ou estruturas que não correspondam ao projeto.

Preserve o código existente sempre que possível.

3. CRIAR UiState.kt

Crie o arquivo UiState.kt, seguindo a organização de pacotes já utilizada pelo projeto.

Implemente uma representação dos quatro estados:

Carregando

Vazio

Erro

Sucesso

Utilize uma estrutura adequada em Kotlin, como uma sealed interface ou sealed class.

O estado de erro deve permitir representar uma mensagem apropriada.

O estado de sucesso deve carregar os dados necessários para a tela, respeitando os modelos existentes.

Não crie modelos duplicados.

4. IMPLEMENTAR NO VIEWMODEL

Modifique o ViewModel responsável pela tela principal.

Requisitos:

O estado inicial deve ser Carregando quando houver carregamento inicial.

Utilize try/catch para tratar falhas durante a obtenção dos dados.

Se a operação estiver em andamento, mantenha Carregando.

Se os dados forem obtidos, mas estiverem vazios, apresente Vazio.

Se ocorrer uma exceção recuperável, apresente Erro.

Se os dados forem carregados corretamente, apresente Sucesso.

Utilize StateFlow e a estrutura reativa já adotada pelo projeto, caso existente.

Implemente também uma função para tentar novamente, que execute novamente o carregamento dos dados.

Não esconda exceções com blocos vazios de catch.

Não utilize dados fictícios para simular sucesso.

5. IMPLEMENTAR NA INTERFACE COM JETPACK COMPOSE

Modifique a tela principal para observar o estado disponibilizado pelo ViewModel.

Utilize um when para representar os quatro estados:

Carregando: apresentar indicador de progresso.

Vazio: apresentar uma mensagem informando que não existem dados.

Erro: apresentar uma mensagem explicando que ocorreu um problema e um botão "Tentar novamente".

Sucesso: apresentar a interface e os dados existentes no aplicativo.

IMPORTANTE:

Não acrescente um else ao final do when para esconder estados não tratados. Utilize uma estrutura exaustiva, que obrigue o tratamento dos quatro estados.

O botão "Tentar novamente" deve chamar a função correspondente do ViewModel.

A tela não deve quebrar quando ocorrer uma falha de conexão ou outra exceção recuperável.

6. STRINGS.XML

Todas as mensagens exibidas ao usuário devem ficar em res/values/strings.xml.

Crie strings adequadas para:

Carregando dados.

Nenhum dado encontrado.

Título de erro.

Descrição do erro.

Botão de tentar novamente.

Utilize stringResource() no Jetpack Compose.

Não deixe mensagens diretamente escritas nos componentes da interface.

7. TESTE DE SABOTAGEM

Prepare o projeto para cinco testes de falhas controladas.

Os testes devem verificar:

Falha de conexão com a internet.

Resposta vazia dos dados.

Exceção durante o carregamento.

Falha ao processar os dados recebidos.

Falha seguida de uma nova tentativa de carregamento bem-sucedida.

Para cada teste:

Descreva como provocar a falha.

Informe qual estado deve aparecer.

Verifique se o aplicativo continua funcionando.

Verifique se o botão de tentar novamente funciona quando aplicável.

Não registre resultados como aprovados sem executar os testes de verdade.

8. DOCUMENTAÇÃO

Crie o arquivo docs/sabotagem.md.

Organize a documentação com:

Nome do teste.

Procedimento realizado.

Resultado esperado.

Resultado observado.

Situação: aprovado ou reprovado.

Deixe os resultados observados para serem preenchidos após os testes reais.

9. REGRAS IMPORTANTES

Não adicione um else no final do when que representa os estados da tela.

Não utilize !! para forçar valores não nulos.

Não utilize catch vazio.

Não esconda erros.

Não remova funcionalidades existentes.

Não altere a identidade visual do aplicativo sem necessidade.

Não duplique ViewModels ou modelos existentes.

Não crie funcionalidades fictícias.

Não altere configurações do Gradle sem necessidade.

Não modifique arquivos fora do escopo da atividade sem justificar.

Preserve a compatibilidade com a versão atual do projeto.

10. GIT E PULL REQUEST

Prepare as alterações para a branch:

feature/estados-da-tela

Não faça alterações diretamente na main.

Organize os commits separadamente, por exemplo:

feat: criar estados da interface

feat: implementar estados no viewmodel

feat: exibir estados na tela principal

test: documentar testes de sabotagem

Não faça push ou abra o Pull Request sem autorização explícita.

11. VALIDAÇÃO FINAL

Antes de concluir:

Verifique se o projeto compila.

Verifique se os quatro estados são tratados.

Verifique se o botão de tentar novamente está conectado ao ViewModel.

Verifique se todas as mensagens estão no strings.xml.

Verifique se não existe else indevido no when.

Verifique se docs/sabotagem.md foi criado.

Informe quais testes foram realmente executados.

Informe quais testes ainda precisam ser realizados manualmente.

12. COMO VOCÊ DEVE TRABALHAR

Trabalhe em etapas.

Primeiro, faça uma análise do projeto e apresente os arquivos que precisam ser criados ou modificados.

Depois, implemente as alterações em pequenas etapas, explicando o que está fazendo.

Não reescreva o projeto inteiro.

Não avance sobre funcionalidades que não fazem parte da atividade.

Ao final de cada etapa, apresente:

Arquivos modificados.

Alterações realizadas.

Motivo de cada alteração.

Como verificar se está funcionando.

REGRA PRINCIPAL: o código precisa funcionar dentro da arquitetura real do Agro Play, e o desenvolvedor precisa conseguir explicar cada alteração realizada.
