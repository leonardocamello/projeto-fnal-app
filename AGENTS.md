# AGENTS.md — Agro Play

## 1. Sobre o projeto

O Agro Play é um aplicativo Android desenvolvido para auxiliar produtores rurais e trabalhadores do campo no gerenciamento de produtos e insumos agrícolas.

O aplicativo tem como objetivo facilitar a organização e o controle do estoque das propriedades rurais.

## 2. Tecnologias utilizadas

- Kotlin
- Android Studio
- Gradle
- Jetpack Compose, quando utilizado nas telas existentes
- Room, quando utilizado na persistência local

## 3. Organização do projeto

- `app/src/main/java/`: arquivos Kotlin e código-fonte.
- `app/src/main/res/`: recursos visuais, layouts, cores e textos.
- `app/src/main/AndroidManifest.xml`: configurações do aplicativo.
- `docs/`: documentação do projeto.
- `loja/`: materiais destinados à divulgação e publicação do aplicativo.
- `AGENTS.md`: instruções para desenvolvimento e manutenção.

## 4. Regras de desenvolvimento

1. Preservar todas as funcionalidades existentes.
2. Não criar funcionalidades sem solicitação.
3. Não excluir arquivos importantes sem verificar suas dependências.
4. Utilizar Kotlin nos arquivos de código.
5. Manter os pacotes organizados conforme a estrutura do projeto.
6. Utilizar nomes claros e consistentes para classes, funções e variáveis.
7. Evitar duplicação de código.
8. Manter os textos da interface em `strings.xml`.
9. Manter cores e temas nos arquivos de recursos apropriados.
10. Atualizar os imports quando houver movimentação de arquivos.

## 5. Padronização dos estados da interface

Os estados das telas devem utilizar nomes em português:

- `Carregando`
- `Vazio`
- `Erro`
- `Sucesso`

A implementação deve manter compatibilidade com os ViewModels e as telas existentes.

## 6. Banco de dados

- Preservar as entidades e os relacionamentos existentes.
- Não alterar nomes de tabelas ou colunas sem necessidade.
- Preservar as anotações do Room.
- Verificar os impactos de qualquer alteração nas entidades e nos DAOs.

## 7. Segurança

- Nunca enviar senhas para o GitHub.
- Nunca versionar arquivos `.jks` ou `.keystore`.
- Não armazenar credenciais diretamente no código-fonte.
- Não versionar arquivos locais de configuração.

## 8. Arquivos que não devem ser versionados

- Pastas `build/`.
- Pasta `.gradle/`.
- Arquivo `local.properties`.
- Arquivos de assinatura e keystore.
- Arquivos temporários gerados durante a compilação.

## 9. Commits

Utilizar mensagens descritivas que indiquem as alterações realizadas.

Exemplos:

- `fix: corrige estrutura dos pacotes Kotlin`
- `fix: corrige nome da UserEntity`
- `chore: atualiza gitignore`
- `docs: adiciona documentacao do projeto`
- `refactor: padroniza estados da interface`

Evitar mensagens genéricas como `P5`, `p6` ou `alterações`.

## 10. Verificação antes de finalizar

Antes de concluir qualquer alteração:

1. Verificar possíveis erros de código.
2. Conferir os imports e pacotes.
3. Verificar a compatibilidade com as funcionalidades existentes.
4. Executar a compilação quando possível.
5. Conferir os arquivos modificados no Git.
6. Garantir que informações sensíveis não sejam enviadas ao repositório.