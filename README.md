# Haktoo

O quiz da sala de aula: o professor monta dez perguntas, e cada aluno tem dez minutos para responder.

- **Professor no controle.** Só a conta do professor muda as perguntas, vê o resultado de todos e limpa a lista.
- **Relógio de verdade.** Quando o tempo acaba, o quiz é enviado com o que já foi respondido.
- **Nada se perde.** Se o banco cair na hora de enviar, o resultado continua na tela para tentar de novo.
- **Conta protegida.** Senhas guardadas com PBKDF2 e recuperação por um código enviado por e-mail.
- **Abre no navegador.** O Docker sobe o programa, o banco e o e-mail, sem instalar o Java.

![A tela de entrada e uma pergunta do quiz](docs/screen.jpg)

O Haktoo nasceu como projeto integrador do Instituto Mauá de Tecnologia, feito por Guilherme Ruiz, Leonardo Cazotto, Lucas Pennone e Rafael Rúbio.

## Arquitetura

As regras do quiz não conhecem o banco, o e-mail nem as telas. As dependências apontam para o domínio, e um teste falha quando isso é quebrado.

```mermaid
flowchart LR
    Pessoa([Aluno ou professor]) --> UI
    subgraph Haktoo
        UI[ui: telas em Swing] --> Accounts
        UI --> Classroom
        Accounts[Accounts: cadastro, login e senha] --> Domain
        Classroom[Classroom: quiz, perguntas e resultados] --> Domain[domain: Quiz, Question, User e Result]
        Accounts --> Ports{{Portas}}
        Classroom --> Ports
        Infra[infrastructure] -. implementa .-> Ports
    end
    Infra --> MySQL[(MySQL)]
    Infra --> Mail[Servidor de e-mail]
```

O caminho de um quiz:

```mermaid
sequenceDiagram
    actor Aluno
    participant Tela
    participant Classroom
    participant Quiz
    participant MySQL
    Aluno->>Tela: nome e curso
    Tela->>Classroom: start
    Classroom->>MySQL: busca as dez perguntas
    Classroom-->>Tela: Quiz com o prazo marcado
    loop até a última pergunta ou o fim do tempo
        Aluno->>Tela: escolhe a alternativa
        Tela->>Quiz: answer
    end
    Tela->>Classroom: finish
    Classroom->>MySQL: guarda o resultado
    Classroom-->>Tela: pontuação
```

| Pasta | Conteúdo |
|---|---|
| `domain` | Regras do quiz, das perguntas e das contas |
| `application` | O que cada pessoa pode fazer, e as portas para o mundo externo |
| `infrastructure` | MySQL, e-mail, senhas e configurações |
| `ui` | Telas, menu e cores |
| `src/main/resources/db/migration` | Tabelas e as dez primeiras perguntas |
| `docker` | Tela virtual que mostra o programa no navegador |

## Tecnologias

| Tecnologia | Uso |
|---|---|
| Java 25 | Linguagem |
| Swing e FlatLaf | Telas |
| MySQL 8.4, HikariCP e Flyway | Banco, conexões e criação das tabelas |
| Angus Mail e Mailpit | Envio de e-mail e a caixa de entrada local |
| JUnit, Testcontainers e ArchUnit | Testes, com MySQL e e-mail reais |
| Docker e noVNC | Programa no navegador |
| GitHub Actions | Testes a cada envio |

## Rodar

Precisa apenas do Docker.

```bash
docker compose up --build --wait
```

| Endereço | O que abre |
|---|---|
| http://localhost:6080 | O Haktoo |
| http://localhost:8025 | Os e-mails enviados |

Entre como professor com o usuário `professor` e a senha `professor`, ou crie uma conta de aluno. Essa senha só serve para a sua máquina, e as variáveis para trocá-la estão em [.env.example](.env.example).

Para abrir em uma janela do computador, com Java 25:

```bash
docker compose up --wait database mail
./mvnw -DskipTests package
java -jar target/haktoo.jar
```

## Testes

Com Java 25 e o Docker aberto:

```bash
./mvnw verify
```

São 63 testes, e o build falha abaixo de 100% de cobertura. Só a classe que abre a janela fica de fora.

## Limites conhecidos

- Há um quiz só, sempre com dez perguntas.
- O aluno pode repetir o quiz, e cada tentativa aparece na lista.
- O programa conversa direto com o banco, como é comum em aplicações de mesa para uma rede interna. Em outro cenário, as regras deveriam ficar em um servidor.
