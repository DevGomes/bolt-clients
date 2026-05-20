# Bolt Clients

API REST para gerenciamento de clientes e suas unidades consumidoras.

## Tecnologias

- Java 17
- Spring Boot 3.4.5
- Spring Web
- Spring Data JPA
- Spring Security
- Spring Validation
- Spring Cloud OpenFeign
- Springdoc OpenAPI / Swagger UI
- H2 Database
- Lombok
- Maven Wrapper
- JUnit 5, Mockito e AssertJ

## Como rodar no IntelliJ IDEA

1. Abra o IntelliJ IDEA.
2. Selecione `File > Open` e escolha a pasta do projeto:

   ```text
   F:\Projetos\bolt-clients
   ```

3. Aguarde o IntelliJ importar o projeto Maven e baixar as dependencias.
4. Configure o SDK do projeto para Java 17 ou superior:
   - `File > Project Structure > Project`
   - Em `SDK`, selecione um JDK 17+.
   - Em `Language level`, selecione `17`.
5. Confira se o Maven do projeto esta sendo executado com o mesmo JDK:
   - `Settings > Build, Execution, Deployment > Build Tools > Maven > Runner`
   - Em `JRE`, selecione o JDK 17+.
6. Execute a classe principal:

   ```text
   src/main/java/com/brenogomes/boltclients/BoltClientsApplication.java
   ```

7. A aplicacao subira na porta `8082`, com context path `/api`.

URL base da API:

```text
http://localhost:8082/api
```

## Como rodar pelo terminal

No Windows, usando o Maven Wrapper do projeto:

```powershell
.\mvnw.cmd spring-boot:run
```

Se o Java padrao da maquina nao for 17+, defina o `JAVA_HOME` antes de rodar:

```powershell
$env:JAVA_HOME="C:\caminho\para\seu\jdk-17-ou-superior"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd spring-boot:run
```

## Acessos locais

Aplicacao:

```text
http://localhost:8082/api
```

Swagger UI:

```text
http://localhost:8082/api/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8082/api/v3/api-docs
```

Arquivo OpenAPI YAML usado pelo Swagger:

```text
http://localhost:8082/api/openapi-cliente.yaml
```

Console H2:

```text
http://localhost:8082/api/h2-console
```

Dados para login no H2:

```text
JDBC URL: jdbc:h2:mem:boltclientsdb
User Name: sa
Password: deixe em branco
```

Observacao: o banco H2 esta configurado em memoria com `ddl-auto=create-drop`, portanto os dados sao recriados a cada inicializacao da aplicacao.

## Como rodar os testes

```powershell
.\mvnw.cmd test
```

Para rodar apenas os testes do `ClienteService`:

```powershell
.\mvnw.cmd -Dtest=ClienteServiceTest test
```

## Justificativa das escolhas

O Spring Boot foi escolhido por acelerar a criacao de APIs Java com configuracao enxuta, servidor embarcado e integracao direta com os modulos do ecossistema Spring.

O Spring Web fornece a base para expor endpoints REST de forma simples e padronizada. O Spring Data JPA reduz codigo repetitivo no acesso a dados, permitindo trabalhar com entidades e repositories sem implementar manualmente consultas comuns.

O H2 foi utilizado por ser um banco leve em memoria, ideal para desenvolvimento local, testes rapidos e demonstracao da API sem depender de instalacao externa de banco de dados.

O Springdoc OpenAPI e o Swagger UI foram escolhidos para documentar e testar os endpoints diretamente pelo navegador. O contrato OpenAPI tambem ajuda a manter a API mais clara para consumidores e facilita a geracao de interfaces/modelos.

O OpenFeign foi incluido para simplificar chamadas HTTP para servicos externos, como a integracao com ViaCEP, mantendo a comunicacao declarativa e mais facil de testar.

O Lombok reduz codigo boilerplate em entidades e componentes, como getters, setters, construtores e builders, deixando as classes mais focadas na regra de negocio.

O Spring Validation centraliza validacoes de entrada com annotations, tornando as regras dos modelos mais explicitas e reutilizaveis.

O Spring Security foi adicionado para preparar a aplicacao para requisitos de protecao e controle de acesso, mesmo que em ambiente local algumas rotas possam estar liberadas para facilitar desenvolvimento.

JUnit 5, Mockito e AssertJ fazem parte do `spring-boot-starter-test` e foram usados por oferecerem uma base madura para testes unitarios: JUnit organiza os cenarios, Mockito isola dependencias externas e AssertJ deixa as assercoes mais legiveis.

O Maven Wrapper garante que o projeto seja executado com uma versao de Maven conhecida, sem depender da instalacao global da maquina do desenvolvedor.
