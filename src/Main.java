import model.*;
import service.BancoService;
import exception.*;

import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static final BancoService banco = new BancoService();

    public static void main(String[] args) {
        exibirBanner();
        int opcao;

        do {
            exibirMenu();
            opcao = lerInt("Escolha uma opção");

            switch (opcao) {
                case 1 -> abrirConta();
                case 2 -> depositar();
                case 3 -> sacar();
                case 4 -> transferir();
                case 5 -> verExtrato();
                case 6 -> listarContas();
                case 7 -> aplicarRendimento();
                case 0 -> System.out.println("\n  Até logo! 👋\n");
                default -> System.out.println("\n  ⚠ Opção inválida.\n");
            }
        } while (opcao != 0);
    }

    private static void exibirBanner() {
        System.out.println("""
                
                ╔══════════════════════════════════════╗
                ║        BANCO CLI  •  Java 21         ║
                ╚══════════════════════════════════════╝
                """);
    }

    private static void exibirMenu() {
        System.out.println("""
                ┌─────────────────────────────────────┐
                │  1. Abrir conta                     │
                │  2. Depositar                       │
                │  3. Sacar                           │
                │  4. Transferir                      │
                │  5. Ver extrato                     │
                │  6. Listar contas                   │
                │  7. Aplicar rendimento (Poupança)   │
                │  0. Sair                            │
                └─────────────────────────────────────┘""");
    }

    private static void abrirConta() {
        System.out.println("\n  [ABRIR CONTA]");
        System.out.println("  1 - Conta Corrente  |  2 - Conta Poupança");
        int tipo = lerInt("Tipo");

        System.out.print("  Nome do titular: ");
        String nome = scanner.nextLine().trim();

        System.out.print("  CPF (somente números): ");
        String cpf = scanner.nextLine().trim();

        try {
            Conta conta;
            if (tipo == 1) {
                conta = banco.abrirContaCorrente(nome, cpf);
            } else if (tipo == 2) {
                conta = banco.abrirContaPoupanca(nome, cpf);
            } else {
                System.out.println("  ⚠ Tipo inválido.");
                return;
            }
            System.out.printf("%n  ✅ Conta criada com sucesso!%n  %s%n%n", conta);
        } catch (Exception e) {
            System.out.println("  ❌ Erro: " + e.getMessage());
        }
    }

    private static void depositar() {
        System.out.println("\n  [DEPÓSITO]");
        int numero = lerInt("Número da conta");
        double valor = lerDouble("Valor");

        try {
            banco.depositar(numero, valor);
            Conta conta = banco.buscar(numero);
            System.out.printf("  ✅ Depósito realizado. Saldo atual: R$ %.2f%n%n", conta.getSaldo());
        } catch (ContaNaoEncontradaException | SaldoInsuficienteException | IllegalArgumentException e) {
            System.out.println("  ❌ " + e.getMessage() + "\n");
        }
    }

    private static void sacar() {
        System.out.println("\n  [SAQUE]");
        int numero = lerInt("Número da conta");
        double valor = lerDouble("Valor");

        try {
            banco.sacar(numero, valor);
            Conta conta = banco.buscar(numero);
            System.out.printf("  ✅ Saque realizado. Saldo atual: R$ %.2f%n%n", conta.getSaldoDisponivel());
        } catch (ContaNaoEncontradaException | SaldoInsuficienteException | IllegalArgumentException e) {
            System.out.println("  ❌ " + e.getMessage() + "\n");
        }
    }

    private static void transferir() {
        System.out.println("\n  [TRANSFERÊNCIA]");
        int origem = lerInt("Conta de origem");
        int destino = lerInt("Conta de destino");
        double valor = lerDouble("Valor");

        try {
            banco.transferir(origem, destino, valor);
            System.out.println("  ✅ Transferência realizada com sucesso!\n");
        } catch (ContaNaoEncontradaException | SaldoInsuficienteException | IllegalArgumentException e) {
            System.out.println("  ❌ " + e.getMessage() + "\n");
        }
    }

    private static void verExtrato() {
        System.out.println("\n  [EXTRATO]");
        int numero = lerInt("Número da conta");

        try {
            Conta conta = banco.buscar(numero);
            System.out.println("\n" + "─".repeat(70));
            System.out.println("  " + conta);
            System.out.println("─".repeat(70));

            if (conta.getHistorico().isEmpty()) {
                System.out.println("  Nenhuma transação registrada.");
            } else {
                conta.getHistorico().forEach(System.out::println);
            }

            System.out.println("─".repeat(70) + "\n");
        } catch (ContaNaoEncontradaException e) {
            System.out.println("  ❌ " + e.getMessage() + "\n");
        }
    }

    private static void listarContas() {
        System.out.println("\n  [CONTAS CADASTRADAS]");
        List<Conta> contas = banco.listarTodas();

        if (contas.isEmpty()) {
            System.out.println("  Nenhuma conta cadastrada.\n");
            return;
        }

        System.out.println();
        contas.forEach(c -> System.out.println("  " + c));
        System.out.println();
    }

    private static void aplicarRendimento() {
        System.out.println("\n  [RENDIMENTO POUPANÇA]");
        banco.aplicarRendimentoPoupanca();
        System.out.println("  ✅ Rendimento aplicado em todas as poupanças.\n");
    }

    private static int lerInt(String campo) {
        while (true) {
            System.out.print("  " + campo + ": ");
            try {
                int valor = Integer.parseInt(scanner.nextLine().trim());
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Digite um número inteiro válido.");
            }
        }
    }

    private static double lerDouble(String campo) {
        while (true) {
            System.out.print("  " + campo + " (R$): ");
            try {
                double valor = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                return valor;
            } catch (NumberFormatException e) {
                System.out.println("  ⚠ Digite um valor numérico válido.");
            }
        }
    }
}
