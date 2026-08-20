# 💰 Sistema de Banco Digital — Java Puro

Sistema bancário de terminal feito em Java puro (sem frameworks), para demonstrar
domínio dos fundamentos de POO antes de partir para Spring Boot.

## Funcionalidades

- Cadastro de clientes (CPF, nome, senha)
- Login com validação de senha
- Abertura de conta corrente (com limite de cheque especial) e conta poupança (com rendimento)
- Depósito, saque e transferência entre contas
- Consulta de saldo
- Histórico de transações (extrato)
- Tratamento de erros com exceptions próprias (saldo insuficiente, conta não encontrada, etc.)
- Persistência dos dados em arquivo (`data/banco.dat`), carregado automaticamente ao abrir o sistema
- Menu interativo pelo terminal

## Estrutura do projeto

```
BankingSystem/
├── src/
│   ├── Main.java                 # menu de terminal
│   ├── model/
│   │   ├── Client.java
│   │   ├── Account.java          # classe abstrata
│   │   ├── CheckingAccount.java  # herança de Account
│   │   ├── SavingsAccount.java   # herança de Account + interface Rendavel
│   │   ├── Rendavel.java         # interface
│   │   ├── Transaction.java
│   │   └── TransactionType.java  # enum
│   ├── service/
│   │   └── BankService.java      # regras de negócio
│   ├── exception/
│   │   ├── InsufficientBalanceException.java
│   │   ├── AccountNotFoundException.java
│   │   ├── InvalidCredentialsException.java
│   │   └── ClientAlreadyExistsException.java
│   └── util/
│       ├── FileManager.java      # File I/O (serialização)
│       └── BankData.java         # "envelope" salvo em disco
├── data/                         # criado automaticamente na 1ª execução
└── README.md
```

## Conceitos de POO aplicados

| Conceito | Onde aparece |
|---|---|
| Classes e objetos | `Client`, `Account`, `Transaction` |
| Encapsulamento | Campos `private`, acesso via getters e métodos de negócio (`checkPassword`, `deposit`) |
| Herança | `CheckingAccount` e `SavingsAccount` estendem `Account` |
| Polimorfismo | `withdraw()` se comporta diferente em cada subclasse; `applyInterestToAllSavings()` trata qualquer `Rendavel` genericamente |
| Interfaces | `Rendavel`, implementada só por `SavingsAccount` |
| Exceptions | 4 exceptions customizadas (checked), tratadas no `Main` |
| ArrayList | Lista de contas do cliente, histórico de transações |
| HashMap | Clientes por CPF e contas por número, dentro de `BankData` |
| Iterator | `printHistory()` percorre o extrato explicitamente com `Iterator<Transaction>` |
| File I/O | `FileManager` salva/carrega tudo via `ObjectOutputStream`/`ObjectInputStream` |

## Como compilar e rodar

Pré-requisito: JDK 17+ instalado (`java -version` / `javac -version`).

```bash
cd BankingSystem

# compilar
find src -name "*.java" > sources.txt
javac -d bin -encoding UTF-8 @sources.txt

# executar
java -Dfile.encoding=UTF-8 -cp bin Main
```

No Windows (cmd/PowerShell), rode antes `chcp 65001` para os acentos aparecerem certos.

Os dados ficam salvos em `data/banco.dat` e são recarregados automaticamente
na próxima execução — não precisa recadastrar tudo toda vez que testar.

## Fluxo de uso sugerido

1. Cadastre um cliente (opção 1)
2. Faça login (opção 2)
3. Abra uma conta corrente e/ou poupança (opções 1/2 do menu logado)
4. Deposite, saque, transfira e consulte o extrato usando o **número da conta** gerado
5. Saia (0/0) para persistir tudo em disco

## Possíveis evoluções

- Trocar a serialização por um formato de texto (CSV/JSON) para praticar parsing manual
- Adicionar hashing de senha (ex: SHA-256) em vez de texto puro
- Migrar para Spring Boot + banco relacional (PostgreSQL/H2) como segunda versão do projeto
- Testes unitários com JUnit para `BankService` e as regras de saque de cada tipo de conta
