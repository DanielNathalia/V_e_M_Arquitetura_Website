# Nome da Empresa — aplicação web

Aplicação web Java empacotada como WAR, com páginas HTML/JSP, servlets, PostgreSQL, autenticação administrativa e portfólio público. A marca foi generalizada; e-mail, telefone, endereço e outros canais corporativos não estão preenchidos.

## Requisitos

- Java 21 (o código compila com `--release 11` e usa APIs Servlet `javax`, compatíveis com Tomcat 9).
- Maven 3.8 ou superior.
- PostgreSQL 12 ou superior.

## Configuração do banco

Defina estas variáveis no ambiente de execução; nenhum segredo fica versionado no código:

```sh
export DB_URL='jdbc:postgresql://HOST:5432/NOME_DO_BANCO?sslmode=require'
export DB_USER='USUARIO_DO_BANCO'
export DB_PASSWORD='SENHA_DO_BANCO'
```

Execute uma vez o script `src/main/resources/db/schema.sql` no banco PostgreSQL configurado. Para banco já existente, confira se as tabelas e colunas desse esquema estão presentes antes de implantar; o script não apaga dados existentes.

## Primeiro administrador

O bootstrap só cria a conta quando `usuarios_admin` está vazia. Use credenciais seguras via ambiente, sem colocá-las em arquivos do repositório:

```sh
export ADMIN_INITIAL_USERNAME='admin'
export ADMIN_INITIAL_PASSWORD='defina-uma-senha-forte-com-12-caracteres-ou-mais'
mvn -q dependency:build-classpath -Dmdep.outputFile=target/classpath.txt
java -cp "target/classes:$(cat target/classpath.txt)" com.vaomateria.tools.AdminBootstrap
unset ADMIN_INITIAL_PASSWORD ADMIN_INITIAL_USERNAME
```

A senha precisa ter ao menos 12 caracteres e no máximo 72 bytes em UTF-8, limite aplicado para não depender do truncamento do BCrypt. O bootstrap não substitui contas existentes. Depois de iniciar, acesse `/login.html`. A página administrativa exige sessão autenticada; tentativas inválidas para uma conta existente ativam bloqueio temporário após cinco falhas.

## Compilar e executar

```sh
mvn clean package
export PORT=8080
java -jar target/dependency/webapp-runner.jar --port "$PORT" target/vaomateria.war
```

O comando padrão de deploy está no `Procfile`. Também é possível construir a imagem com `docker build -t nome-da-empresa .` e iniciá-la com as mesmas variáveis de ambiente da aplicação.

## Contato e notificações opcionais

O formulário público grava as mensagens no PostgreSQL e as mantém pendentes até revisão no painel. As notificações por e-mail são opcionais e ficam desativadas até que todas estas variáveis estejam configuradas: `EMAIL_SMTP_HOST`, `EMAIL_SMTP_PORT`, `EMAIL_USERNAME`, `EMAIL_PASSWORD` e `EMAIL_TO_NOTIFY`. O serviço está configurado para SMTP com TLS implícito; use o host e a porta TLS fornecidos pelo seu provedor (normalmente porta 465). Não configure credenciais no código.

## Imagens de projetos

Os uploads aceitam PNG, JPEG e GIF, com tamanho máximo de 10 MB e validação do conteúdo e das dimensões. Projetos novos ficam privados por padrão; o administrador pode publicá-los ou ocultá-los no gerenciamento do portfólio. Se o ambiente tiver armazenamento persistente, configure `UPLOAD_DIR` para um diretório gravável nesse volume. Sem essa variável, os arquivos são gravados no diretório `/uploads` da aplicação em execução; em plataformas com disco efêmero, as imagens podem ser perdidas após novo deploy/reinício.

## Funcionalidades e rotas principais

- Página institucional e projetos publicados: `/` e `/api/projetos`.
- Envio de mensagens: `/api/feedbacks/enviar`.
- Login e saída: `/login.html`, `/login` e `/logout`.
- Painel protegido: `/admin/dashboard.html`.
- Revisão/moderação de mensagens: `/admin/feedbacks.html`.
- Cadastro/listagem de projetos: `/admin/cadastrar-projeto.jsp` e `/admin/gerenciar-portfolio.jsp`.
- Gestão de administradores: `/usuarios.html` e `/usuarios`.

As operações administrativas exigem sessão válida e, para alterações, verificação de origem same-origin. Senhas são armazenadas com BCrypt; SQL usa `PreparedStatement`; páginas administrativas não são indexáveis e respostas sensíveis usam `Cache-Control: no-store`.

## Revisão de código

Foram removidos arquivos sem referências ativas ou com código incompatível/inseguro: servlet de contato comentada, DAO legado de mensagens, script de login baseado em Vite/localStorage, JSP de login não utilizada e JSP de logout redundante. `/Admin.html` foi preservada como redirecionamento para a área protegida. Scripts do dashboard que chamavam serviços externos ou rotas inexistentes foram substituídos por chamadas same-origin às rotas existentes.

## Verificação

A revisão foi compilada com `mvn clean package` (19 classes Java; o projeto não contém suíte de testes automatizados). Também foram verificados sintaxe dos arquivos JavaScript, referências locais de páginas e uma inicialização local do WAR: páginas públicas e login responderam HTTP 200, áreas administrativas sem sessão redirecionaram para o login e endpoints administrativos retornaram HTTP 401. Uma tentativa de caminho de upload com traversal não acessou recursos internos. Para validar operações de banco e envio de e-mail, configure PostgreSQL e as variáveis opcionais acima; esses serviços não foram exercitados porque não há banco/SMTP configurados neste ambiente.
