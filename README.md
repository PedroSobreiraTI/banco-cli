# 🏦 Banco CLI — Java 21

Sistema bancário de linha de comando desenvolvido em Java puro, sem frameworks ou dependências externas.

## ✨ Funcionalidades

- Abertura de **Conta Corrente** (com limite de cheque especial de R$ 500) e **Conta Poupança**
- **Depósito**, **Saque** e **Transferência** entre contas
- **Extrato** completo com histórico de transações e timestamps
- **Rendimento mensal** automático para contas poupança (0,5% a.m.)
- **Persistência em JSON** — dados mantidos entre sessões sem banco de dados externo

## 🗂 Estrutura do Projeto

```
src/
├── Main.java                          # Ponto de entrada e menu interativo
├── model/
│   ├── Conta.java                     # Classe abstrata base
│   ├── ContaCorrente.java             # Herda Conta + limite de crédito
│   ├── ContaPoupanca.java             # Herda Conta + rendimento
│   ├── Cliente.java                   # Dados do titular
│   └── Transacao.java                 # Registro de movimentações
├── service/
│   └── BancoService.java              # Regras de negócio
├── repository/
│   └── ContaRepository.java           # Leitura/escrita em JSON
└── exception/
    ├── SaldoInsuficienteException.java
    └── ContaNaoEncontradaException.java
```

## 🧠 Conceitos demonstrados

| Conceito OOP | Onde é usado |
|---|---|
| **Herança** | `ContaCorrente` e `ContaPoupanca` estendem `Conta` |
| **Polimorfismo** | `getSaldoDisponivel()` sobrescrito em `ContaCorrente` |
| **Encapsulamento** | Atributos privados com getters/setters |
| **Abstração** | `Conta` como classe abstrata com método `getTipo()` |
| **Exceções customizadas** | `SaldoInsuficienteException`, `ContaNaoEncontradaException` |
| **Stream API** | Busca e filtro de contas em `BancoService` |
| **Pattern Records** | Java 21 pattern matching em `instanceof` |

## 🚀 Como executar

### Pré-requisito
- Java 21+

### Compilar
```bash
cd src
javac -d ../out model/*.java exception/*.java repository/*.java service/*.java Main.java
```

### Executar
```bash
cd ../out
java Main
```

## 💡 Exemplo de uso

```
╔══════════════════════════════════════╗
║        BANCO CLI  •  Java 21         ║
╚══════════════════════════════════════╝

┌─────────────────────────────────────┐
│  1. Abrir conta                     │
│  2. Depositar                       │
│  3. Sacar                           │
│  4. Transferir                      │
│  5. Ver extrato                     │
│  6. Listar contas                   │
│  7. Aplicar rendimento (Poupança)   │
│  0. Sair                            │
└─────────────────────────────────────┘
```

## 📄 Licença

MIT
