# Sistema de Gestão de Clínica de Psicologia

Sistema completo desenvolvido em **Java Spring Boot** para gerenciamento de uma clínica de atendimentos psicológicos.

## 🚀 Tecnologias Utilizadas

- **Java 21**
- **Spring Boot 4.0.1**
- **Spring Data JPA** (ORM)
- **H2 Database** (banco em memória para desenvolvimento)
- **Thymeleaf** (templates HTML)
- **Bootstrap 5** (UI)
- **Lombok** (redução de boilerplate)
- **Maven** (gerenciamento de dependências)

## 📋 Funcionalidades

### ✅ Módulos Implementados

1. **Pacientes**
   - Cadastro, edição e exclusão
   - Busca por nome, CPF ou email
   - Validação de CPF único

2. **Psicólogos**
   - Cadastro, edição e exclusão
   - Ativação/Desativação
   - Busca por nome ou CRP
   - Validação de CRP único

3. **Agendamentos**
   - Criação e gerenciamento de agendamentos
   - Filtro por período
   - Status: Agendado, Confirmado, Em Andamento, Concluído, Cancelado, Faltou
   - Validação de conflito de horário

4. **Sessões**
   - Registro de sessões realizadas
   - Anamnese e plano terapêutico
   - Controle de pagamento
   - Filtro por período

## 🏗️ Estrutura do Projeto

```
clinica-psicologia/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/example/clinica_psicologia/
│   │   │       ├── model/          # Entidades JPA (Models)
│   │   │       ├── repository/      # Repositórios (Spring Data JPA)
│   │   │       ├── service/         # Lógica de negócio
│   │   │       ├── controller/      # Controllers MVC
│   │   │       └── ClinicaPsicologiaApplication.java
│   │   └── resources/
│   │       ├── templates/           # Templates Thymeleaf
│   │       ├── static/              # CSS, JS, imagens
│   │       └── application.properties
│   └── test/
└── pom.xml
```

## 🔧 Como Executar

### Pré-requisitos
- Java 21 instalado
- Maven instalado (ou use o Maven Wrapper incluído)

### Passos

1. **Navegue até a pasta do projeto:**
   ```bash
   cd C:\laragon\www\Java\clinica-psicologia
   ```

2. **Compile o projeto:**
   ```bash
   mvnw clean install
   ```
   ou
   ```bash
   mvn clean install
   ```

3. **Execute a aplicação:**
   ```bash
   mvnw spring-boot:run
   ```
   ou
   ```bash
   mvn spring-boot:run
   ```

4. **Acesse no navegador:**
   ```
   http://localhost:8080
   ```

5. **Acesse o console H2 (banco de dados):**
   ```
   http://localhost:8080/h2-console
   ```
   - JDBC URL: `jdbc:h2:mem:clinica_db`
   - Username: `sa`
   - Password: (vazio)

## 📚 Conceitos Java/Spring para quem vem do PHP/Laravel

### Comparação de Conceitos

| Laravel/PHP | Spring Boot/Java |
|------------|------------------|
| Model (Eloquent) | Entity (JPA) |
| Migration | JPA DDL Auto |
| Controller | Controller |
| Service | Service |
| Repository | Repository (Spring Data) |
| Blade | Thymeleaf |
| Artisan | Maven/Gradle |
| .env | application.properties |
| Route | @RequestMapping |

### Principais Diferenças

1. **Tipagem Forte**: Java é fortemente tipado, diferente do PHP
2. **Anotações**: Spring usa anotações (`@Entity`, `@Service`, `@Controller`) similar ao Laravel
3. **Dependency Injection**: Spring gerencia automaticamente as dependências
4. **ORM**: JPA/Hibernate vs Eloquent ORM

## 🗄️ Banco de Dados

### Usando H2 (Desenvolvimento)
O projeto está configurado para usar H2 Database em memória. Os dados são perdidos ao reiniciar a aplicação.

### Migrando para PostgreSQL

1. **Descomente no `pom.xml`:**
   ```xml
   <dependency>
       <groupId>org.postgresql</groupId>
       <artifactId>postgresql</artifactId>
       <scope>runtime</scope>
   </dependency>
   ```

2. **Comente o H2 no `pom.xml`**

3. **Atualize `application.properties`:**
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/clinica_db
   spring.datasource.username=postgres
   spring.datasource.password=sua_senha
   spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect
   ```

## 📝 Próximos Passos

- [ ] Adicionar autenticação e autorização (Spring Security), Ok
- [ ] Implementar relatórios, Ok
- [ ] Adicionar API REST para integração com frontend Vue.js
- [ ] Implementar testes unitários e de integração
- [ ] Adicionar validações mais robustas
- [ ] Implementar paginação nas listagens
- [ ] Adicionar exportação de dados (PDF, Excel)

## Security Checklist (producao)

### Fase 1 (essencial)
- [x] Login com Spring Security ativo
- [x] Autorizacao por perfil (ADMIN/USER) nas rotas administrativas
- [x] Senhas armazenadas com hash BCrypt (sem senha em texto puro)
- [x] Credenciais em variaveis de ambiente no deploy
- [x] Banco PostgreSQL em producao
- [ ] Nao exibir segredos em logs (senha, token, JDBC completo)
- [ ] Garantir HTTPS em todos os acessos de producao

### Fase 2 (hardening)
- [ ] CSRF habilitado e validado nos formularios
- [ ] Logout via POST
- [ ] Cookies de sessao com HttpOnly e Secure em producao
- [ ] Validacao de entrada em DTO/Form com Bean Validation
- [ ] Evitar th:utext; preferir th:text nas views Thymeleaf
- [ ] Headers de seguranca (X-Content-Type-Options, X-Frame-Options, Referrer-Policy)
- [ ] Politica de Content-Security-Policy (CSP)
- [ ] Controle de tentativas de login (rate limit / lock temporario)

### Fase 3 (operacao e governanca)
- [ ] Backups periodicos do PostgreSQL
- [ ] Teste de restore de backup (nao apenas backup)
- [ ] Rotacao de segredos (DB password, chaves)
- [ ] Dependencias monitoradas e atualizadas (alerts de vulnerabilidade)
- [ ] Auditoria minima de acoes criticas (login, alteracao de usuario/perfil)
- [ ] Definir politica de retencao e privacidade de dados (LGPD, se aplicavel)

## 🎓 Aprendizado

Este projeto demonstra:
- Estrutura MVC no Spring Boot
- Persistência com JPA/Hibernate
- Validação de dados
- Templates com Thymeleaf
- Relacionamentos entre entidades
- Queries customizadas
- Tratamento de erros

## 📞 Suporte

Para dúvidas sobre Spring Boot, consulte:
- [Documentação Oficial Spring Boot](https://spring.io/projects/spring-boot)
- [Spring Data JPA](https://spring.io/projects/spring-data-jpa)
- [Thymeleaf](https://www.thymeleaf.org/)

---

**Desenvolvido para aprendizado de Java/Spring Boot** 🚀
