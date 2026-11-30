# Projeto Integrador (P.I.) — Little Summit | Gerenciamento de Materiais e Produção

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.2.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-Desktop-007396?style=for-the-badge&logo=java&logoColor=white)
![Ollama](https://img.shields.io/badge/Ollama-qwen2.5%3A7b-111111?style=for-the-badge)

## Descrição do Projeto

O **Little Summit** é um sistema completo (API REST + Aplicação Desktop) desenvolvido como **Projeto Integrador (3º Semestre)** para o gerenciamento de insumos, composição de produtos e controle de ordens de produção.

A aplicação permite cadastrar matérias-primas com níveis mínimos de segurança, estruturar receitas (ficha técnica por unidade produzida), realizar **simulações de viabilidade antes de produzir** e executar ordens de produção com baixa automática e transacional no estoque. O sistema foi projetado para atender cenários de **produção sob demanda**, rastreabilidade de movimentações e apoio à tomada de decisão — incluindo um módulo de inteligência artificial local (**Summit AI**) capaz de responder perguntas operacionais com base nos dados reais do banco.

> **Cenário de Demonstração:** A massa de dados inicial (`seed.sql`) modela uma operação de **Impressão 3D**, contemplando filamentos (PLA/PETG), resina UV, insumos de acabamento, embalagens e produtos finais com suas respectivas receitas.

---

## Principais Funcionalidades

* **Gestão de Insumos (`/api/materials`):** Cadastro e atualização de matérias-primas, unidades de medida (`g`, `ml`, `un`, `m`), saldo atual, estoque mínimo e filtro automático de **estoque crítico**.
* **Produtos e Fichas Técnicas (`/api/products`):** Cadastro de produtos finais vinculados a uma lista de insumos e quantidades necessárias por unidade (`product_materials`).
* **Simulação de Produção (`/api/production/simulate`):** Verifica previamente se o estoque atual comporta a fabricação de $N$ unidades de um produto, detalhando o saldo disponível, o consumo previsto e eventuais gargalos — sem alterar o banco.
* **Execução de Ordens de Produção (`/api/production`):** Valida a disponibilidade dos insumos e realiza, em uma única transação atômica, a baixa no estoque, o registro das saídas (`OUT`), a criação da ordem (`COMPLETED`) e o log de auditoria.
* **Movimentações de Estoque (`/api/stock-movements`):** Controle de entradas (`IN`), saídas automáticas por produção (`OUT`) e ajustes manuais (`ADJUSTMENT`) rastreados por usuário.
* **Histórico e Auditoria (`/api/history`):** Registro cronológico de todas as operações relevantes realizadas no sistema (`CREATE`, `UPDATE`, `DELETE`, `PRODUCTION`).
* **Controle de Acesso (`/api/auth` e `/api/users`):** Autenticação via HTTP Basic com senhas criptografadas em **BCrypt** e perfis de permissão (`ADM` e `USUARIO`).
* **Summit AI (`/api/ai`):** Assistente integrado à interface desktop conectado a uma LLM local via **Ollama** (`qwen2.5:7b`), permitindo consultas em linguagem natural sobre estoque baixo, capacidade produtiva e histórico recente.

---

## Arquitetura do Sistema

O projeto é dividido em dois repositórios principais e suporta tanto execução local (`localhost`) quanto implantação distribuída em rede local:

```text
┌───────────────────────────┐      HTTP / JSON       ┌───────────────────────────┐      JDBC (3306)      ┌───────────────────────────┐
│   little-summit-desktop   │ ─────────────────────► │   little-summit-backend   │ ────────────────────► │         MySQL 8.0         │
│   (JavaFX + HttpClient)   │      (Porta 8080)      │   (Spring Boot 4.2.0)     │                       │   (Schema little_summit)  │
└───────────────────────────┘                        └─────────────┬─────────────┘                       └───────────────────────────┘
                                                                   │ HTTP (11434)
                                                                   ▼
                                                     ┌───────────────────────────┐
                                                     │     Ollama (Local LLM)    │
                                                     │     Modelo: qwen2.5:7b    │
                                                     └───────────────────────────┘
```

---

## Tecnologias Utilizadas

### Backend (`little-summit-backend`)
* **Java 21** & **Spring Boot 4.2.0**
* **Spring Web MVC** (API RESTful)
* **Spring Data JPA / Hibernate** (Persistência e mapeamento objeto-relacional)
* **Spring Security** (Autenticação HTTP Basic, controle de roles e BCrypt)
* **Bean Validation** (Validação de payloads e regras de entrada)
* **Lombok** (Redução de boilerplate)
* **Maven** (Gerenciamento de dependências e build)

### Frontend Desktop (`little-summit-desktop`)
* **Java 21** & **JavaFX** (FXML + estilização CSS customizada)
* **Java `HttpClient`** (Comunicação assíncrona com a API REST)

### Banco de Dados & Inteligência Artificial
* **MySQL 8.0** (7 tabelas relacionais com constraints de integridade e índices)
* **Ollama** rodando localmente o modelo **`qwen2.5:7b`**

---

## Estrutura do Banco de Dados

O schema `little_summit` (`database/little_summit.sql`) é composto por 7 tabelas:

| Tabela | Descrição |
| :--- | :--- |
| `users` | Usuários do sistema, credenciais com hash BCrypt, status ativo e perfil (`ADM` ou `USUARIO`). |
| `materials` | Cadastro de insumos, unidade de medida, quantidade atual e quantidade mínima de alerta. |
| `products` | Catálogo de produtos finais disponíveis para produção. |
| `product_materials` | Tabela associativa ($N:N$) que define a receita (insumos e quantidade por unidade) de cada produto. |
| `production_orders` | Ordens de produção executadas (`COMPLETED` ou `CANCELED`), vinculadas ao produto e ao operador. |
| `stock_movements` | Histórico detalhado de movimentações de entrada (`IN`), saída (`OUT`) e ajuste (`ADJUSTMENT`). |
| `history` | Trilha de auditoria de ações executadas pelos usuários nas entidades do sistema. |

---

## Principais Endpoints da API

| Método | Rota | Descrição |
| :--- | :--- | :--- |
| `POST` | `/api/auth/login` | Valida credenciais e retorna os dados e o perfil do usuário autenticado. |
| `GET` | `/api/materials` | Lista todos os insumos cadastrados. |
| `GET` | `/api/materials/low-stock` | Retorna insumos com estoque atual abaixo ou igual ao mínimo. |
| `POST` | `/api/materials` | Cadastra um novo insumo. |
| `PUT` | `/api/materials/{id}` | Atualiza dados e estoque mínimo de um insumo. |
| `GET` | `/api/products` | Lista todos os produtos e suas composições. |
| `POST` | `/api/products` | Cadastra um novo produto e sua ficha técnica. |
| `POST` | `/api/production/simulate` | Simula a produção de um lote e informa a viabilidade por insumo. |
| `POST` | `/api/production` | Executa uma ordem de produção e realiza a baixa automática no estoque. |
| `GET` | `/api/production` | Lista as ordens de produção registradas. |
| `GET` | `/api/stock-movements` | Lista o histórico de movimentações de estoque. |
| `POST` | `/api/stock-movements` | Registra entrada (`IN`) ou ajuste manual (`ADJUSTMENT`) de estoque. |
| `GET` | `/api/history` | Consulta o log de auditoria do sistema. |
| `GET` | `/api/users` | Lista usuários cadastrados (acesso restrito a `ADM`). |
| `GET` | `/api/ai/status` | Verifica se o serviço Ollama e o modelo `qwen2.5:7b` estão online. |
| `POST` | `/api/ai/chat` | Envia perguntas para a **Summit AI** com contexto do banco de dados. |

---

## Como Executar o Projeto

### Pré-requisitos
* **JDK 21** instalado
* **Maven 3.9+** (ou uso do wrapper `./mvnw`)
* **MySQL Server 8.0**
* *(Opcional)* **Ollama** instalado para utilizar o chat da **Summit AI**

### 1. Configuração do Banco de Dados
1. No MySQL Workbench (ou terminal MySQL), execute o script `database/little_summit.sql` para criar o banco `little_summit` e suas tabelas.
2. Caso utilize em rede local, configure um usuário dedicado conforme documentado em `docs/configuracao_mysql_rede.md`.

### 2. Execução do Backend
Configure as variáveis de ambiente de conexão (ou ajuste conforme seu ambiente local) e inicie a API:

```bash
export SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/little_summit?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo"
export SPRING_DATASOURCE_USERNAME="root"
export SPRING_DATASOURCE_PASSWORD="sua_senha"

./mvnw spring-boot:run
```

> Na primeira inicialização, o `DataInitializer` cria automaticamente os usuários padrão. Em seguida, execute o script **`database/seed.sql`** no MySQL para carregar os insumos, produtos e receitas de demonstração.

### 3. Configuração da IA Local (Opcional)
Para habilitar a aba **Summit AI** no cliente desktop:

```bash
ollama pull qwen2.5:7b
ollama serve
```

### 4. Execução do Cliente Desktop
No repositório `little-summit-desktop`, execute a aplicação JavaFX apontando para o endereço da API:

```bash
mvn javafx:run -Dapi.url=http://localhost:8080
```

#### Credenciais Padrão de Acesso

| Perfil | Usuário | Senha | Permissões |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin` | `admin123` | Acesso total, incluindo gestão de usuários (`ADM`). |
| **Operador** | `operador` | `operador123` | Operação de insumos, produtos, simulações, produção e consulta. |

---
## Observações

* **Integridade Transacional:** Nenhuma ordem de produção é concluída parcialmente. Se qualquer insumo da receita não possuir saldo suficiente, a requisição retorna erro (`HTTP 400`) e o estoque permanece intacto.
* **Tolerância a Falhas na IA:** Caso o serviço do Ollama esteja desligado ou inacessível na máquina servidora, todas as funcionalidades principais de estoque e produção continuam operando normalmente, enquanto a tela **Summit AI** exibe um alerta informativo de status offline.
* **Segurança:** Senhas de banco de dados e endereços IP de ambiente não são versionados no repositório, sendo injetados via variáveis de ambiente e propriedades de execução (`-Dapi.url`).
