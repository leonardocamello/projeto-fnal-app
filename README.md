Preparei um README profissional para o **Agro Play**, adequado para colocar na página inicial do GitHub. Ele apresenta o objetivo do aplicativo, funcionalidades, tecnologias, estrutura do projeto e instruções de execução.

# 🌱 Agro Play

### Tecnologia e organização para o gerenciamento de estoque rural.

O **Agro Play** é um aplicativo Android desenvolvido com o objetivo de facilitar o gerenciamento e a organização de estoques em propriedades rurais. A aplicação permite organizar fazendas, cadastrar produtos e insumos e acompanhar as informações dos itens armazenados.

O projeto foi desenvolvido como parte de uma atividade acadêmica, aplicando conhecimentos de desenvolvimento mobile, banco de dados e arquitetura de software.

---

## 📱 Sobre o projeto

O gerenciamento de estoque é uma atividade importante para a organização de uma propriedade rural. O Agro Play busca tornar esse processo mais simples por meio de uma aplicação digital, permitindo que o usuário tenha maior controle sobre os produtos e insumos cadastrados.

## ✨ Funcionalidades

- **Gerenciamento de fazendas:** organização das propriedades rurais cadastradas.
- **Gerenciamento de estoque:** visualização dos produtos e insumos armazenados.
- **Cadastro de itens:** inclusão de novos produtos no estoque.
- **Edição de itens:** atualização das informações dos produtos cadastrados.
- **Validação de quantidades:** controle para impedir quantidades negativas.
- **Armazenamento local:** persistência das informações utilizando banco de dados Room.
- **Interface reativa:** atualização das informações exibidas conforme os dados são modificados.

## 🛠️ Tecnologias utilizadas

| Tecnologia      | Utilização                           |
| --------------- | ------------------------------------ |
| Kotlin          | Linguagem principal                  |
| Android Studio  | Ambiente de desenvolvimento          |
| Jetpack Compose | Construção das interfaces            |
| Room            | Banco de dados local                 |
| ViewModel       | Gerenciamento dos dados da interface |
| MVVM            | Organização da arquitetura           |
| Navigation      | Navegação entre telas                |
| StateFlow       | Gerenciamento de estados reativos    |

## 🏗️ Arquitetura do projeto

O aplicativo utiliza o padrão arquitetural **MVVM (Model-View-ViewModel)**, buscando separar as responsabilidades e facilitar a manutenção do código.

A organização considera três partes principais:

- **Model:** representa os dados e as entidades do aplicativo.
- **View:** apresenta as interfaces e recebe as interações do usuário.
- **ViewModel:** gerencia os dados e a lógica relacionada às telas.

Também são utilizados repositórios e DAOs para organizar o acesso aos dados armazenados localmente.

## 📂 Organização do projeto

```
app/
 └── src/
     └── main/
         ├── java/
         │   └── br/edu/ifpe/agroplay/
         │       ├── data/
         │       │   ├── local/
         │       │   │   ├── dao/
         │       │   │   └── entity/
         │       │   └── repository/
         │       ├── ui/
         │       │   ├── screens/
         │       │   └── theme/
         │       └── ...
         └── res/
             └── values/
```

*Estrutura ilustrativa dos principais diretórios do projeto.*

## ⚙️ Como executar o projeto

### Pré-requisitos

- Android Studio instalado.
- JDK compatível com a configuração do projeto.
- Android SDK configurado.
- Git instalado.

### Instalação

1. Clone o repositório:

```
git clone https://github.com/leonardocamello/projeto-fnal-app.git
```

2. Entre na pasta do projeto:

```
cd projeto-fnal-app
```

3. Abra o projeto no Android Studio.
4. Aguarde a sincronização do Gradle.
5. Execute o aplicativo em um emulador ou dispositivo Android conectado.

### Gerar APK de depuração

No terminal, execute:

```
./gradlew assembleDebug
```

No Windows, utilize:

```
gradlew.bat assembleDebug
```

O APK de depuração normalmente será gerado em:

```
app/build/outputs/apk/debug/app-debug.apk
```

## 👥 Equipe de desenvolvimento

**Grupo B3 Pizza**

- Leonardo
- Raymison
- Josue

## 🎓 Projeto acadêmico

Desenvolvido como projeto acadêmico do curso de desenvolvimento de aplicativos Android.

## 🚀 Objetivo

Aplicar conhecimentos de programação mobile, arquitetura de software, persistência de dados e desenvolvimento de interfaces para criar uma solução que contribua para a organização do gerenciamento de estoque rural.

---

\<p align="center">\
&#x20; \<strong>🌱 AGRO PLAY\</strong>\<br>\
&#x20; Mais organização para o dia a dia no campo!\
\</p>

**Onde colocar:** crie ou abra o arquivo `README.md` na raiz do repositório, no mesmo nível do `settings.gradle.kts`, e cole o conteúdo.

Uma observação: a estrutura de pastas está apresentada como referência. Antes de publicar, vale conferir se ela corresponde exatamente à estrutura atual do seu código.
