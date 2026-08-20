import exception.*;
import model.*;
import service.BankService;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Ponto de entrada do sistema: menu de terminal que consome o
 * BankService. Toda a interação com o usuário (Scanner, prints)
 * fica concentrada aqui — o resto do código não sabe que existe
 * um terminal.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BankService bank = new BankService("data/banco.dat");
    private static Client loggedClient;

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Locale.setDefault(Locale.of("pt", "BR"));
        System.out.println("=== Bem-vindo ao Banco Digital ===");

        boolean running = true;
        while (running) {
            if (loggedClient == null) {
                running = showLoggedOutMenu();
            } else {
                showLoggedInMenu();
            }
        }

        bank.saveData();
        System.out.println("Dados salvos. Até logo!");
    }

    // ---------- Menu deslogado ----------

    private static boolean showLoggedOutMenu() {
        System.out.println("\n1 - Cadastrar cliente");
        System.out.println("2 - Fazer login");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");

        switch (readInt()) {
            case 1 -> registerClient();
            case 2 -> login();
            case 0 -> {
                return false;
            }
            default -> System.out.println("Opção inválida.");
        }
        return true;
    }

    private static void registerClient() {
        System.out.print("CPF (somente números): ");
        String cpf = scanner.nextLine().trim();
        System.out.print("Nome completo: ");
        String name = scanner.nextLine().trim();
        System.out.print("Senha: ");
        String password = scanner.nextLine().trim();

        try {
            bank.registerClient(cpf, name, password);
            System.out.println("Cliente cadastrado com sucesso! Faça login para continuar.");
        } catch (ClientAlreadyExistsException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void login() {
        System.out.print("CPF: ");
        String cpf = scanner.nextLine().trim();
        System.out.print("Senha: ");
        String password = scanner.nextLine().trim();

        try {
            loggedClient = bank.login(cpf, password);
            System.out.println("Login realizado. Bem-vindo(a), " + loggedClient.getName() + "!");
        } catch (InvalidCredentialsException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    // ---------- Menu logado ----------

    private static void showLoggedInMenu() {
        System.out.println("\n--- Olá, " + loggedClient.getName() + " ---");
        System.out.println("1 - Abrir conta corrente");
        System.out.println("2 - Abrir conta poupança");
        System.out.println("3 - Depositar");
        System.out.println("4 - Sacar");
        System.out.println("5 - Transferir");
        System.out.println("6 - Consultar saldo");
        System.out.println("7 - Ver histórico de transações");
        System.out.println("8 - Minhas contas");
        System.out.println("9 - Aplicar rendimento (admin/demo)");
        System.out.println("0 - Logout");
        System.out.print("Escolha uma opção: ");

        switch (readInt()) {
            case 1 -> openChecking();
            case 2 -> openSavings();
            case 3 -> deposit();
            case 4 -> withdraw();
            case 5 -> transfer();
            case 6 -> checkBalance();
            case 7 -> showHistory();
            case 8 -> listAccounts();
            case 9 -> bank.applyInterestToAllSavings();
            case 0 -> {
                loggedClient = null;
                System.out.println("Logout realizado.");
            }
            default -> System.out.println("Opção inválida.");
        }
    }

    private static void openChecking() {
        System.out.print("Depósito inicial: ");
        double initial = readDouble();
        System.out.print("Limite de cheque especial: ");
        double limit = readDouble();

        CheckingAccount account = bank.openCheckingAccount(loggedClient, initial, limit);
        System.out.println("Conta corrente criada! Número: " + account.getNumber());
    }

    private static void openSavings() {
        System.out.print("Depósito inicial: ");
        double initial = readDouble();
        System.out.print("Taxa de rendimento mensal (ex: 0.005 para 0.5%%): ");
        double rate = readDouble();

        SavingsAccount account = bank.openSavingsAccount(loggedClient, initial, rate);
        System.out.println("Conta poupança criada! Número: " + account.getNumber());
    }

    private static void deposit() {
        System.out.print("Número da conta: ");
        String number = scanner.nextLine().trim();
        System.out.print("Valor a depositar: ");
        double amount = readDouble();

        try {
            bank.deposit(number, amount);
            System.out.println("Depósito realizado com sucesso.");
        } catch (AccountNotFoundException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void withdraw() {
        System.out.print("Número da conta: ");
        String number = scanner.nextLine().trim();
        System.out.print("Valor a sacar: ");
        double amount = readDouble();

        try {
            bank.withdraw(number, amount);
            System.out.println("Saque realizado com sucesso.");
        } catch (AccountNotFoundException | InsufficientBalanceException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void transfer() {
        System.out.print("Conta de origem: ");
        String from = scanner.nextLine().trim();
        System.out.print("Conta de destino: ");
        String to = scanner.nextLine().trim();
        System.out.print("Valor a transferir: ");
        double amount = readDouble();

        try {
            bank.transfer(from, to, amount);
            System.out.println("Transferência realizada com sucesso.");
        } catch (AccountNotFoundException | InsufficientBalanceException | IllegalArgumentException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void checkBalance() {
        System.out.print("Número da conta: ");
        String number = scanner.nextLine().trim();
        try {
            double balance = bank.getBalance(number);
            System.out.printf("Saldo atual: R$ %.2f%n", balance);
        } catch (AccountNotFoundException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void showHistory() {
        System.out.print("Número da conta: ");
        String number = scanner.nextLine().trim();
        try {
            bank.printHistory(number);
        } catch (AccountNotFoundException e) {
            System.out.println("Erro: " + e.getMessage());
        }
    }

    private static void listAccounts() {
        List<Account> accounts = bank.getAccountsOf(loggedClient);
        if (accounts.isEmpty()) {
            System.out.println("Você ainda não tem contas. Abra uma primeiro.");
            return;
        }
        for (Account account : accounts) {
            System.out.println(account);
        }
    }

    // ---------- Utilitários de leitura ----------

    private static int readInt() {
        while (true) {
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.print("Digite um número válido: ");
            }
        }
    }

    private static double readDouble() {
        while (true) {
            String input = scanner.nextLine().trim().replace(",", ".");
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.print("Digite um valor numérico válido: ");
            }
        }
    }
}
