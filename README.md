
# Documentação de Requisitos e Arquitetura — Tech Challenge (Fase 01)

## 1. Informações Gerais e Equipe

* **Projeto:** Sistema Compartilhado de Gestão para Restaurantes (Backend — Fase 01)
* **Curso / Turma:** Pós-Tech — Arquitetura e Desenvolvimento Java (FIAP)
* **Repositório:** `https://github.com/Felpes513/fase-um-fiap.git`
* **Integrantes do Grupo 43**
    * `Vitor Felipe Galvão` — `vitorfelipepereira@gmail.com`
    * `Eduardo Jerônimo Bernardino` — `netedj@gmail.com`
    * `Marcos Romero Nascimento Cabral da Costa` — `romero.marcos@gmail.com`
    * `Felipe Souza Moreira` — `felipemoreira2003@gmail.com`
    * `Henrique Vita Velloso` — `hvita33@gmail.com`


---

## 2. Objetivo e Limites do Escopo

### 2.1 Objetivo
Desenvolver o backend inicial de um sistema único e compartilhado de gestão para um grupo de restaurantes, utilizando **Spring Boot** e boas práticas de arquitetura Java, contemplando o gerenciamento completo de usuários e a validação de acesso.

### 2.2 Limites do Escopo (Entrega Faseada)
Devido à restrição orçamentária dos restaurantes contratantes, o desenvolvimento foi dividido em fases incrementais:

* **Dentro do escopo (Fase 01):**
    * Operações de cadastro, consulta por nome, atualização de dados cadastrais, troca exclusiva de senha e exclusão de usuários.
    * Suporte obrigatório aos perfis **Dono de Restaurante** e **Cliente**.
    * Validação de credenciais de login com armazenamento seguro de senha (*hash*).
    * Documentação interativa da API (Swagger/OpenAPI), padronização de erros (`ProblemDetail` - RFC 7807), versionamento de rotas, coleção Postman e ambiente containerizado com Docker Compose.
* **Fora do escopo (Fases Futuras):**
    * Gestão operacional interna dos restaurantes, consulta de cardápios e informações de estabelecimentos, avaliações de clientes e fluxo de pedidos online.

---

## 3. Requisitos Funcionais (RF)

| ID | Requisito | Descrição Detalhada |
| :--- | :--- | :--- |
| **RF001** | **Cadastrar usuário** | Permitir a criação de um usuário informando obrigatoriamente: nome, e-mail, login, senha, endereço e tipo de usuário, gravando automaticamente a data e hora da última alteração. |
| **RF002** | **Buscar usuários por nome** | Disponibilizar consulta para localizar usuários cadastrados filtrando pelo atributo nome. (Avaliar se parcial ou exata, sensível ou insensível a maiúsculas) |
| **RF003** | **Atualizar dados cadastrais** | Disponibilizar endpoint exclusivo para alteração das informações do usuário (nome, e-mail, login, endereço, tipo), separado do endpoint de alteração de senha. |
| **RF004** | **Alterar senha do usuário** | Disponibilizar endpoint dedicado e independente para alteração exclusiva da senha do usuário. |
| **RF005** | **Excluir usuário** | Permitir a remoção de um usuário existente no sistema. |
| **RF006** | **Registrar data da última alteração** | Registrar e atualizar automaticamente a data e hora (`LocalDateTime` / `TIMESTAMP`) no momento da criação e a cada alteração efetuada no cadastro do usuário. |
| **RF007** | **Validar login do usuário** | Disponibilizar serviço/endpoint que receba login e senha, valide a autenticidade das credenciais contra os dados persistidos e retorne o resultado da validação. |
| **RF008** | **Gerenciar tipos de usuário** | Suportar obrigatoriamente a distinção entre os perfis **Dono de Restaurante** e **Cliente**, permitindo extensão para novos perfis caso necessário. |

---

## 4. Regras de Negócio (RN)

| ID | Regra de Negócio | Descrição |
| :--- | :--- | :--- |
| **RN001** | **Unicidade de e-mail** | Não pode haver dois usuários cadastrados com o mesmo endereço de e-mail. Tentativas de cadastro ou atualização com e-mail já existente devem ser bloqueadas com status HTTP `409 Conflict`. |
| **RN002** | **Unicidade de login** | Recomenda-se garantir a unicidade do campo `login` na base de dados para evitar conflitos na validação de acesso. |
| **RN003** | **Segurança de credenciais em repouso** | Senhas jamais devem ser armazenadas em texto puro; devem ser persistidas exclusivamente utilizando algoritmo de *hash* criptográfico (ex.: BCrypt). |
| **RN004** | **Segregação de atualização de senha** | A alteração de senha não pode ocorrer no mesmo endpoint responsável pela atualização dos demais dados cadastrais do usuário. |
| **RN005** | **Acesso para avaliação (se houver JWT)** | Caso o grupo implemente autenticação JWT, o acesso aos endpoints protegidos deve ser garantido ao avaliador sem intervenção manual via **Condição A** (usuário de exemplo criado automaticamente na inicialização via migration/seed com permissões totais e credenciais em texto claro no PDF e no `README.md`) ou **Condição B** (endpoint público de cadastro que bloqueia/ignora definição de `role` + endpoint público de login). |

---

## 5. Requisitos Não Funcionais (RNF)

| ID | Categoria | Requisito | Critério de Aceitação |
| :--- | :--- | :--- | :--- |
| **RNF001** | **Segurança** | Armazenamento seguro de senhas | Todas as senhas persistidas no banco devem estar protegidas por *hash* forte (ex.: BCrypt), mesmo sem adoção do Spring Security. |
| **RNF002** | **Padronização / Contrato** | Tratamento padronizado de erros | Todas as respostas de erro da API devem seguir o padrão **ProblemDetail (RFC 7807)** com códigos HTTP semânticos (`400`, `401`, `404`, `409`). |
| **RNF003** | **Evolução / Manutenibilidade** | Versionamento de API | Todos os endpoints devem declarar explicitamente a versão na URI (ex.: `/api/v1/users`). |
| **RNF004** | **Portabilidade** | Ambiente reproduzível em contêineres | A aplicação e o banco de dados devem subir de forma isolada e funcional por meio do comando `docker compose up`, utilizando variáveis externas configuradas via `.env` (documentadas em `.env.example`). |
| **RNF005** | **Documentabilidade** | Especificação OpenAPI / Swagger | Todos os endpoints devem estar documentados no Swagger/OpenAPI com exemplos de requisições e respostas de sucesso e erro. |
| **RNF006** | **Manutenibilidade** | Qualidade de código e design | Código estruturado segundo os princípios **SOLID**, Orientação a Objetos e boas práticas do Spring Boot, garantindo legibilidade e testabilidade. |
| **RNF007** | **Governança** | Rastreabilidade no controle de versão | Histórico de commits distribuído entre todos os membros da equipe, com commits atômicos, mensagens claras e `.gitignore` impedindo versionamento de `target/`, `.idea/` e `.env`. |

---

## 6. Restrições Arquiteturais e Tecnológicas

Imposições definidas no escopo do projeto que delimitam as decisões técnicas:

* **Stack Principal:** Backend desenvolvido obrigatoriamente em **Java** com **Spring Boot**.
* **Banco de Dados:** Uso obrigatório de **banco de dados relacional**, com recomendação explícita para **MySQL** ou **PostgreSQL**.
* **Empacotamento e Orquestração:**
    * `Dockerfile` construído obrigatoriamente com **multi-stage build**.
    * Orquestração via `docker-compose.yml` contendo os serviços da aplicação e do banco de dados relacional.
    * Arquivo `.env.example` versionado no repositório sem credenciais reais.
* **Testes de Contrato:** Entrega obrigatória de coleção **Postman** (`.json`) e arquivo de *environment* (`.json` com variável `baseUrl`) cobrindo cenários de sucesso e falha.
* **Entregáveis Oficiais:** Repositório aberto no GitHub/GitLab contendo código-fonte, `README.md`, documentação Swagger e coleção Postman, além do Relatório Técnico final em **PDF** submetido na plataforma da FIAP.

---

## 7. Tecnologias, Ferramentas e Justificativas

*(Preencher/ajustar conforme as escolhas finais do grupo)*

| Tecnologia / Dependência | Finalidade | Justificativa Técnica |
| :--- | :--- | :--- |
| **Java / Spring Boot** | Plataforma base e framework web/REST | Restrição do projeto; oferece produtividade, injeção de dependências nativa e suporte maduro a APIs REST e `ProblemDetail`. |
| **Spring Web** | Exposição de endpoints REST e tratamento HTTP | Permite construção de controladores versionados e manipulação nativa de respostas no padrão RFC 7807. |
| **Spring Data JPA / Hibernate** | Mapeamento objeto-relacional e persistência | Abstrai o acesso ao banco relacional, facilita consultas derivadas (como busca por nome) e auditoria de timestamps. |
| **Bean Validation** | Validação de payloads de entrada | Garante integridade dos campos obrigatórios e formatos (ex.: e-mail válido) antes da camada de negócio. |
| **BCrypt (Spring Security Crypto)** | Geração e verificação de *hash* de senhas | Atende ao requisito de não armazenar senhas em texto puro sem exigir a configuração completa de filtros de segurança, caso não utilizada. |
| **PostgreSQL** | Sistema Gerenciador de Banco de Dados Relacional | Banco relacional definido para o projeto; oferece integridade referencial, restrições `UNIQUE` e estabilidade em contêiner. |
| **Springdoc OpenAPI (Swagger)** | Documentação interativa da API | Gera automaticamente a especificação OpenAPI e interface web para visualização e teste de contratos. |
| **Docker & Docker Compose** | Containerização e orquestração local | Padroniza o ambiente de execução entre desenvolvedores e avaliadores, isolando aplicação e banco de dados. |
| **Postman** | Testes automatizados e manuais de API | Permite validar todos os fluxos de sucesso e erro e compartilhar a coleção executável no repositório. |

---

## 8. Requisitos Opcionais (Desafio Extra)

* **Autenticação e Autorização com JWT:** Implementação de segurança com **Spring Security + JWT** (caso adotado, torna obrigatório o cumprimento da **RN005**).
* **Testes Unitários Automatizados:** Cobertura de testes com **JUnit** e **Mockito**, priorizando a camada de serviço (*Service*).

---

## 9. Pontos de Decisão Colegiada (Alinhamento do Grupo)

Os itens em aberto devem ser decididos em conjunto pela equipe:

1. **Representação do Tipo de Usuário:** Definir como modelar *Dono de Restaurante* e *Cliente* (**Enum**, **Entidade própria** ou **Herança JPA**) e se haverá perfis adicionais.
3. **Modelagem de Endereço:** Decidir entre armazenar o endereço como campo simples (`String`) ou como estrutura composta/objeto de valor (`rua`, `número`, `cidade`, `CEP`).
4. **Escopo de Segurança (Login Simples vs. JWT):** Decidir entre implementar apenas o serviço de validação de credenciais no banco ou adotar o desafio extra com **Spring Security + JWT** (definindo entre **Condição A** com usuário seed ou **Condição B** com cadastro público sem privilégios).
5. **Design de URIs e Semântica de Busca:** Padronizar os caminhos dos endpoints (ex.: `POST /api/v1/users`, `GET /api/v1/users?name=...`, `PUT /api/v1/users/{id}`, `PATCH /api/v1/users/{id}/password`, `POST /api/v1/users/login`) e o comportamento da busca por nome (parcial *case-insensitive* vs. exata).
6. **Fluxo Git e Padrão de Commits:** Alinhar o uso de **Conventional Commits** (`feat:`, `fix:`, `docs:`, `test:`, `chore:`, `refactor:`), branches (`main` + `feature/...`), revisões via Pull Request e configuração de `user.name` e `user.email` de todos os membros.
8. **Contrato HTTP:** Os endpoints serão disponibilizados sob `/api/v1` e os erros seguirão o formato ProblemDetail (RFC 7807).
9. **Padrão de nomes de pacotes:** Código Java organizado em pacotes da base `br.com.fiap.restaurante`.
<<<<<<< HEAD
=======

## RF001 — Cadastro de usuários

Foi implementado o cadastro inicial em `POST /api/v1/users`.

### Exemplo de requisição

```json
{
  "name": "Maria Silva",
  "email": "maria@email.com",
  "login": "maria",
  "password": "SenhaSegura123",
  "address": "Rua das Flores, 100 - São Paulo/SP",
  "userType": "CLIENTE"
}
```

O campo `userType` aceita `CLIENTE` ou `DONO_RESTAURANTE`. A resposta retorna HTTP `201 Created`, o identificador, os dados cadastrais e `lastUpdatedAt`. A senha não é devolvida e é persistida usando BCrypt. E-mail e login possuem restrição de unicidade; duplicidades retornam HTTP `409 Conflict`. Campos obrigatórios e e-mail inválido retornam HTTP `400 Bad Request` em `ProblemDetail`.

### Testes

Os testes de integração do cadastro ficam em `src/test/java/br/com/fiap/restaurante/user/controller/UserControllerTest.java` e usam H2 em memória, sem alterar o PostgreSQL de desenvolvimento. Eles cobrem cadastro com sucesso, validação de campos obrigatórios, e-mail duplicado, timestamp e armazenamento da senha em hash.

Execute na raiz do projeto:

```bash
./gradlew test
```

No Windows:

```bat
gradlew.bat test
```

O banco PostgreSQL é criado/evoluído pela migration `V1__create_users.sql` via Flyway.
>>>>>>> eb1352a (feat(user): implementa cadastro de usuarios (RF001))
