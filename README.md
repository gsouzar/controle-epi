# ControleEPI

Projeto 04 de Desenvolvimento de Aplicativos Móveis

**Integrantes:** Gustavo de Souza, Gabriel Florindo e João Eduardo Melnic

## Problema

Quando a entrega de equipamentos de proteção individual é anotada em papel, o técnico pode perder o histórico e ter dificuldade para comprovar o recebimento. O ControleEPI registra quem recebeu cada equipamento, guarda a confirmação e mostra os certificados de aprovação (CAs) vencidos ou próximos do vencimento.

O app foi feito em Java para Android, com Firebase Authentication e Cloud Firestore. O técnico cadastra EPIs e colaboradores, registra entregas e consulta fichas e vencimentos. Cada colaborador vê e confirma apenas as próprias entregas.

## Telas

| Login | Painel do técnico | CAs vencidos e vencendo |
| :---: | :---: | :---: |
| <img src="docs/prints/login-local.png" alt="Tela de login" width="240"> | <img src="docs/prints/painel-local.png" alt="Painel do técnico" width="240"> | <img src="docs/prints/vencimentos-local.png" alt="Lista de CAs vencidos e próximos de vencer" width="240"> |

| Registrar entrega | EPIs e certificados |
| :---: | :---: |
| <img src="docs/prints/registrar-entrega.png" alt="Formulário para registrar uma entrega" width="240"> | <img src="docs/prints/epis-e-certificados.png" alt="Catálogo de EPIs e certificados" width="240"> |

| Colaboradores | Minhas entregas |
| :---: | :---: |
| <img src="docs/prints/colaboradores.png" alt="Lista de colaboradores e busca por matrícula" width="240"> | <img src="docs/prints/minhas-entregas.png" alt="Entrega confirmada na conta do colaborador" width="240"> |

Capturas do app no emulador, com dados ilustrativos.

## Configuração do Firebase

Abra a pasta que contém `settings.gradle` no Android Studio. Use o JDK integrado, Android SDK 36 e Build Tools 36. O passo a passo abaixo usa o console Firebase; as dependências Android já estão configuradas no projeto.

### 1. Criar o projeto Firebase

1. Abra https://console.firebase.google.com/ e entre na sua conta Google.
2. Clique em Adicionar projeto ou Criar um projeto.
3. Digite ControleEPI como nome. Avance até Criar projeto.
4. O Google Analytics é opcional para este app.
5. Quando terminar, abra a Visão geral do projeto ControleEPI.


### 2. Registrar o aplicativo Android

1. Na Visão geral do projeto, clique no ícone Android. Se o projeto já tiver outro app registrado, procure Adicionar app.
2. No campo Nome do pacote Android, cole este valor exato: br.edu.unisenai.controleepi
3. Pode usar ControleEPI como apelido. Deixe SHA-1 em branco.
4. Clique em Registrar app e depois em Baixar google-services.json.
5. No Explorador, copie o arquivo baixado para esta pasta: ControleEPI\app
6. Confira que nessa pasta estão build.gradle e google-services.json lado a lado. Se o arquivo veio como google-services (1).json, renomeie para google-services.json. Depois avance até o console. As dependências do Firebase já estão no código.


### 3. Habilitar autenticação por e-mail e senha

1. No menu esquerdo do Firebase, abra Authentication.
2. Se aparecer Começar, clique nele.
3. Abra a aba Método de login (Sign-in method).
4. Abra E-mail/senha (Email/Password), ative E-mail/senha e salve. A opção de login por link de e-mail pode ficar desligada.
5. Confira que E-mail/senha aparece como ativado.


### 4. Criar o Firestore e publicar as regras

1. No menu esquerdo, abra Firestore Database e clique em Criar banco de dados.
2. Use a edição Standard e mantenha o ID do banco como (default). Escolha a localização do banco e selecione Modo de produção. Confirme a criação.
3. Na pasta ControleEPI do computador, abra firestore.rules no Bloco de Notas. Pressione Ctrl+A e Ctrl+C para copiar o arquivo inteiro.
4. No console, abra Firestore Database > Regras (Rules).
5. Clique dentro do editor, pressione Ctrl+A e cole com Ctrl+V.
6. Clique em Publicar (Publish). Confira que o console aceitou as regras.


### 5. Criar o índice composto de entregas

1. Abra Firestore Database > Índices (Indexes).
2. Na parte de índices compostos, clique em Criar índice.
3. Preencha o ID da coleção com entregas.
4. Na primeira linha dos campos, digite colaboradorUid e selecione Crescente.
5. Na segunda linha, digite data e selecione Decrescente.
6. No escopo da consulta, selecione Coleção. Clique em Criar.
7. Aguarde o índice ficar ativo. Enquanto ele estiver sendo criado, a ficha e a lista de entregas podem mostrar erro.


### 6. Criar contas e provisionar perfis

1. Abra Authentication > Usuários (Users) > Adicionar usuário.
2. Crie uma conta de técnico com um e-mail e uma senha de teste.
3. Repita com outro e-mail para a conta de colaborador.
4. Na tabela de usuários, copie o UID da conta de técnico. O UID é o identificador da conta. Use o valor da coluna UID, sem espaços.
5. Abra Firestore Database > Dados (Data) > Iniciar coleção. No ID da coleção digite usuarios. Clique em Avançar.
6. No ID do documento, cole o UID do técnico. Evite ID automático. Adicione o campo perfil, tipo string, valor tecnico. Salve.
7. Volte a Authentication e copie o UID do colaborador.
8. Em Firestore Database > Dados > usuarios, clique em Adicionar documento. Cole o UID do colaborador como ID. Adicione o campo perfil, tipo string, valor colaborador. Salve.
9. Confira que a coleção usuarios tem dois documentos e que cada UID corresponde à conta certa. Guarde o UID do colaborador para o passo 7.


### 7. Executar o aplicativo e registrar a primeira entrega

1. No Android Studio, abra a pasta ControleEPI inteira, que contém settings.gradle. Clique em File > Sync Project with Gradle Files.
2. Depois da sincronização, selecione a configuração app e um aparelho ou emulador. Clique no botão verde Run para instalar a versão nova.
3. Entre com o e-mail e a senha do técnico. Deve aparecer o painel do técnico.
4. Abra Colaboradores e fichas > Adicionar. Cole o UID do colaborador. Preencha nome, matrícula e setor. Salve.
5. Abra EPIs e certificados > Adicionar. Cadastre um EPI com descrição, número do CA e validade no formato dia/mês/ano. Salve.
6. No painel, abra Registrar entrega. Escolha o colaborador e o EPI, informe a quantidade e salve.
7. Entre no app com a conta de colaborador. Abra Minhas entregas e toque em Confirmar recebimento. Se possível, deixe a ficha aberta no aparelho do técnico para ver a confirmação aparecer.


### Solução de problemas

- Configuração necessária no app: confira se google-services.json está
na pasta app e execute Run de novo. O APK anterior à configuração
precisa ser substituído pela nova versão.
- Aguardando liberação: confira o documento usuarios/UID_DA_CONTA.
O campo deve se chamar perfil e ter valor tecnico ou colaborador,
conforme a conta. Em seguida, volte ao app e verifique o acesso.
- Erro ao abrir a ficha ou Minhas entregas: confira se o índice
entregas está ativo e se as regras foram publicadas no projeto certo.


### Documentação de referência

- [Configurar Firebase no Android](https://firebase.google.com/docs/android/setup)
- [Autenticação por senha](https://firebase.google.com/docs/auth/android/password-auth)
- [Regras de segurança do Firestore](https://firebase.google.com/docs/firestore/security/get-started)
- [Índices do Firestore](https://firebase.google.com/docs/firestore/query-data/indexing)

### Arquivos de configuração

- [firestore.rules](firestore.rules): regras de autorização por perfil e titularidade.
- [firestore.indexes.json](firestore.indexes.json): índice de `entregas`, com `colaboradorUid` crescente e `data` decrescente.
- [firebase.json](firebase.json): referências usadas pelo Firebase CLI.
- `app/google-services.json`: configuração do projeto Firebase real, adicionada apenas no ambiente local e ignorada pelo Git.

Como alternativa ao console, com o Firebase CLI autenticado, publique regras e índices com:

```shell
firebase deploy --only firestore:rules,firestore:indexes --project ID_DO_PROJETO
```

No Windows, `./gradlew.bat assembleDebug` gera o APK em `app/build/outputs/apk/debug/app-debug.apk`.

## Contas de teste

| Perfil | E-mail | Senha |
| --- | --- | --- |
| Técnico | `tecnico@gmail.com` | Fornecida pelo grupo em privado |
| Colaborador | `colaborador@gmail.com` | Fornecida pelo grupo em privado |

Para a demonstração, entre com um perfil em cada aparelho. O técnico registra uma entrega, o colaborador confirma e o técnico acompanha a confirmação na ficha. Abra também a lista de CAs vencendo.

## Verificação da configuração

1. Em dois aparelhos com a mesma versão, registre uma entrega de luvas como técnico e mantenha a ficha aberta. A entrega deve chegar pendente à conta vinculada do colaborador.
2. Confirme o recebimento como colaborador. A mesma entrega deve aparecer confirmada na ficha do técnico sem recarregamento manual.
3. No simulador de regras, consulte o mesmo documento como titular e como outro colaborador: a leitura do titular deve ser permitida e a leitura alheia, negada. Confira que as regras simuladas correspondem às publicadas.
4. Tente alterar a quantidade junto da confirmação: a operação deve ser negada. O colaborador só pode alterar `confirmado` para `true` na própria entrega.
5. Abra a lista de CAs com exemplos vencido, dentro de 30 dias e fora da janela. Registre os resultados na issue correspondente, com a data, a versão e os aparelhos usados; mantenha parciais os critérios que falharem.

## Histórias e critérios de aceite

Cada issue contém a história e os critérios em Dado, Quando e Então.

| Requisito | História | Responsável |
| --- | --- | --- |
| C1 | [Cadastrar EPI #1](https://github.com/gsouzar/controle-epi/issues/1) | Gustavo |
| C2 | [Cadastrar colaborador #4](https://github.com/gsouzar/controle-epi/issues/4) | Gabriel |
| C3 | [Registrar entrega #2](https://github.com/gsouzar/controle-epi/issues/2) | Gustavo |
| C4 | [Consultar e confirmar minhas entregas #5](https://github.com/gsouzar/controle-epi/issues/5) | Gabriel |
| C5 | [Consultar ficha #3](https://github.com/gsouzar/controle-epi/issues/3) | Gustavo |
| C6 | [Consultar vencimentos #6](https://github.com/gsouzar/controle-epi/issues/6) | Gabriel |

O código entra em `develop` por PR e segue para `main` após revisão. O [PR #8](https://github.com/gsouzar/controle-epi/pull/8) reúne a versão inicial para revisão do grupo.

Acompanhe as seis histórias no [quadro ControleEPI do GitHub Projects](https://github.com/users/gsouzar/projects/1/views/1), organizado em **A fazer**, **Fazendo** e **Feito**.

## QA dos pull requests

A aba **Checks** mostra a compilação debug e o Android Lint. O relatório fica nos artefatos da execução. O build do GitHub roda sem `google-services.json` e sem acesso ao Firebase real.

Para comentários de revisão no diff, habilite **Automatic review** para este repositório nas [configurações do Codex](https://chatgpt.com/settings/code-review). A configuração segue os critérios de [AGENTS.md](AGENTS.md). Também é possível solicitar uma revisão com `@codex review` em um PR.

Depois dos checks e da revisão automática, o outro integrante confere o resultado, testa no aparelho quando necessário e aprova o PR no GitHub.
