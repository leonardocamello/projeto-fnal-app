# Roteiro de Testes - Agro Play (v1.0-beta - Auth Update)

Este roteiro visa validar a nova camada de autenticação e a integridade dos dados por usuário.

## 1. Instalação e Primeiro Acesso
- [ ] O ícone adaptativo aparece corretamente?
- [ ] O app abre na tela de **Login**?

## 2. Fluxo de Autenticação
- [ ] **Cadastro**: Criar novo usuário. Validações de campos vazios e senhas desiguais funcionam?
- [ ] **Persistência**: Ao fechar e abrir o app, o usuário continua logado?
- [ ] **Login**: Tentar entrar com senha errada. O erro é exibido?
- [ ] **Logout**: Ao clicar em "Sair" no perfil, o app volta para a tela de Login?

## 3. Isolamento de Dados
- [ ] Usuário A cadastra uma Fazenda.
- [ ] Usuário B faz login. A fazenda do Usuário A **não** deve aparecer para o B.

## 4. Gestão de Fazendas e Estoque
- [ ] Cadastro de fazenda associado ao perfil logado.
- [ ] Cadastro de itens no estoque da fazenda.
- [ ] Edição e exclusão de itens.

---
**Resultado Final:** [ ] Aprovado | [ ] Reprovado
