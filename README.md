# Vulnerable Java Application

### Desserialização Insegura com Java 25 e Spring Boot 4

Este repositório contém uma aplicação Java construída **intencionalmente vulnerável** para fins educacionais, com foco na exploração de **Desserialização Insegura** em ambientes Java.

O objetivo é demonstrar como a exposição de objetos serializados, sem qualquer mecanismo de integridade ou verificação, pode comprometer completamente a segurança de um sistema.


## 📌 Visão Geral do Projeto

A aplicação é simples e simula um fluxo comum:

* Tela de **login**
* Usuário é autenticado
* Sistema redireciona com base na **role**

  * `USER` acessa área padrão
  * `ADMIN` acessa o painel administrativo

Dentro do painel administrativo existe um **CRUD de usuários**.


## A Vulnerabilidade

O mecanismo de autenticação utiliza um **token Base64** que contém um objeto Java serializado (`SessionUser`) com:

* username
* role

Fluxo vulnerável:

1. O backend serializa o objeto com `ObjectOutputStream`
2. Codifica em Base64
3. Envia ao cliente como token
4. As requisições seguintes usam esse token no header

### O problema crítico é:

### O token não possui assinatura, hash, criptografia ou verificação de integridade.

Isso permite que qualquer pessoa:

* decodifique o Base64
* manipule o objeto
* altere a role para `"ADMIN"`
* serializa novamente
* envie o token falsificado

O backend aceitará e concederá acesso administrativo.


## O que testar?

Este projeto permite explorar:

* Alteração manual do token Base64
* Manipulação direta de objetos serializados
* Escalada de privilégio através de desserialização insegura
* Comprometimento total do painel administrativo (CRUD completo)


## Tecnologias Utilizadas

* **Java 25**
* **Spring Boot 4**
* **MongoDB**
* Spring Web
* Lombok
* Validation
* HTML, CSS e JavaScript puro (Deixei bem simplista essa parte porque o foco é o erro no backend)

Não tive tempo de deixar com docker, mas pretendo adicionar no futuro, para facilitar a vida


## 📂 Estrutura da Aplicação (resumo)

```
/src
 ├─ controller/         (AuthController, UserController)
 ├─ dto/                (UserRequest, LoginResquest)
 ├─ model/              (User, SessionUser)
 ├─ repository/         (UserRepository)
 ├─ service/            (AuthService, UserService)
 └─ config/             (DataLoader) -> gera um user(senha: user) e um admin(senha: admin123)
```

Deixei bem semelhante à uma aplicação real mesmo, foi legal até para treinar meu backendzinho


## Como Executar

1. Instale o **JDK 25** e o **MongoDB** localmente e deixe rodando na porta padrão.
2. Configure o application.properties:

   ```
   spring.mongodb.database=system
   spring.mongodb.port=27017
   spring.mongodb.host=localhost
   ```
3. Compile e rode:

   ```
   mvn spring-boot:run
   ```
4. Pronto agora só é preciso abrir o sistema na porta padrão (8080). PS: A própria aplicação também vai gerar o usuário user e o usuário admin


## ⚠️ Aviso Importante

Este projeto **não deve ser usado em produção, NUNCA, JAMAIS**.
É propositalmente vulnerável e serve exclusivamente para estudo e demonstração de falhas de segurança.
