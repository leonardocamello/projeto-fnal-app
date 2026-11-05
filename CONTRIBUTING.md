# Padrões de Desenvolvimento - Agro Play

## Convenção de Branches
Utilizamos o padrão Git Flow simplificado:
- `main`: Código estável em produção.
- `develop`: Código em integração para a próxima versão.
- `feature/nome-da-feature`: Desenvolvimento de novas funcionalidades.
- `fix/nome-do-bug`: Correção de bugs.

## Padrão de Commits
As mensagens de commit devem seguir o padrão [Conventional Commits](https://www.conventionalcommits.org/):
- `feat:` para novas funcionalidades.
- `fix:` para correções de bugs.
- `docs:` para alterações na documentação.
- `style:` para alterações que não afetam o significado do código (espaços, formatação, etc).
- `refactor:` para alterações de código que não corrigem bugs nem adicionam funcionalidades.
- `test:` para adicionar ou corrigir testes.
- `chore:` para atualizações de tarefas de build, configurações de IDE, etc.

Exemplo: `feat: adiciona integração com Retrofit para sincronização de itens`
