# Mission Control - DR3 AT

Aluno: Arimar Silva Soares Junior

Este é o projeto Mission Control da disciplina. Foram criados testes para o serviço de avaliação de missão e para o controller, sem alterar o código de produção.

## Exercício: 1

`AvaliacaoMissaoServiceTest` testa, com JUnit 5 e Mockito, a missão aprovada e a reprovação por status, falta de tripulante ou ano anterior. Também testa a missão inexistente, os IDs nulo, zero e negativo e quantas vezes a busca é chamada.

## Exercício: 2

`AvaliacaoMissaoControllerTest` testa o `GET /avaliacoes/missoes/{id}` com `@WebMvcTest`, MockMvc e `@MockitoBean`. Os testes verificam as respostas 200 com `true` e `false`, os erros 400 e 404, o campo `message` e o ID repassado ao service.

## Como rodar

É necessário ter Java 25 ou superior.

Para executar os testes:

```powershell
.\mvnw.cmd test "-Dtest=AvaliacaoMissaoServiceTest,AvaliacaoMissaoControllerTest"
```

Para iniciar a aplicação:

```powershell
.\mvnw.cmd spring-boot:run
```

Com a aplicação em execução, acesse:

```http
GET http://localhost:8080/avaliacoes/missoes/1
```

## Prints

As capturas ou `prints` estão no arquivo word. 
