# Cursos API

Uma API RESTful desenvolvida com **Spring Boot** para autenticação via **JWT** e gerenciamento de **usuários** com perfis `ADMIN`, `PROFESSOR` e `ALUNO`.

## 🚀 Tecnologias Utilizadas

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA
- JWT (JSON Web Token)
- Lombok
- H2 / PostgreSQL (dependendo da configuração)
- Maven

---

## 📦 Funcionalidades

- [x] Cadastro de usuários
- [x] Login com geração de token JWT
- [x] Autenticação e autorização com filtros
- [x] Acesso a perfil do usuário autenticado
- [x] Controle de acesso por papel (role)
- [x] Persistência com JPA

---

## 🔐 Endpoints de Autenticação

| Método | URL         | Acesso      | Descrição                             |
|--------|-------------|-------------|---------------------------------------|
| POST   | `/login`    | Público     | Realiza login e retorna um JWT token |
| POST   | `/api/usuarios` | Público | Cria um novo usuário                  |

### Corpo da Requisição `/login`:
```json
{
  "email": "usuario@email.com",
  "senha": "123456"
}
