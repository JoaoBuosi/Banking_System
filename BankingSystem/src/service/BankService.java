package service;

import exception.AccountNotFoundException;
import exception.ClientAlreadyExistsException;
import exception.InsufficientBalanceException;
import exception.InvalidCredentialsException;
import model.*;
import util.BankData;
import util.FileManager;

import java.util.Iterator;
import java.util.List;

/**
 * Camada de serviço: concentra as regras de negócio do banco.
 * Main.java (a interface com o usuário) nunca mexe direto nas
 * coleções de clientes/contas — só chama métodos daqui.
 */
public class BankService {

    private final BankData data;
    private final FileManager fileManager;

    public BankService(String filePath) {
        this.fileManager = new FileManager(filePath);
        this.data = fileManager.load();
    }

    // ---------- Cadastro e login ----------

    public Client registerClient(String cpf, String name, String password)
            throws ClientAlreadyExistsException {
        if (data.getClientsByCpf().containsKey(cpf)) {
            throw new ClientAlreadyExistsException("Já existe um cliente cadastrado com o CPF " + cpf);
        }
        Client client = new Client(cpf, name, password);
        data.getClientsByCpf().put(cpf, client);
        return client;
    }

    public Client login(String cpf, String password) throws InvalidCredentialsException {
        Client client = data.getClientsByCpf().get(cpf);
        if (client == null || !client.checkPassword(password)) {
            throw new InvalidCredentialsException("CPF ou senha inválidos.");
        }
        return client;
    }

    // ---------- Abertura de contas ----------

    public CheckingAccount openCheckingAccount(Client owner, double initialBalance, double overdraftLimit) {
        String number = generateAccountNumber();
        CheckingAccount account = new CheckingAccount(number, owner, initialBalance, overdraftLimit);
        registerAccount(owner, account);
        return account;
    }

    public SavingsAccount openSavingsAccount(Client owner, double initialBalance, double interestRate) {
        String number = generateAccountNumber();
        SavingsAccount account = new SavingsAccount(number, owner, initialBalance, interestRate);
        registerAccount(owner, account);
        return account;
    }

    private void registerAccount(Client owner, Account account) {
        data.getAccountsByNumber().put(account.getNumber(), account);
        owner.addAccount(account);
    }

    private String generateAccountNumber() {
        int seq = data.getAccountSequence();
        String number = String.format("%06d", seq);
        data.setAccountSequence(seq + 1);
        return number;
    }

    // ---------- Operações ----------

    public Account findAccount(String number) throws AccountNotFoundException {
        Account account = data.getAccountsByNumber().get(number);
        if (account == null) {
            throw new AccountNotFoundException("Conta não encontrada: " + number);
        }
        return account;
    }

    public void deposit(String accountNumber, double amount) throws AccountNotFoundException {
        Account account = findAccount(accountNumber);
        account.deposit(amount);
    }

    public void withdraw(String accountNumber, double amount)
            throws AccountNotFoundException, InsufficientBalanceException {
        Account account = findAccount(accountNumber);
        account.withdraw(amount);
    }

    /**
     * Transferência entre contas: saca da origem e deposita no destino.
     * Se o saque falhar (saldo insuficiente), o depósito nunca acontece —
     * nenhum dinheiro é "criado" nem "perdido".
     */
    public void transfer(String fromNumber, String toNumber, double amount)
            throws AccountNotFoundException, InsufficientBalanceException {
        Account from = findAccount(fromNumber);
        Account to = findAccount(toNumber);

        from.withdraw(amount);
        from.registerTransaction(TransactionType.TRANSFERENCIA_ENVIADA, amount,
                "Transferência para conta " + toNumber);

        to.deposit(amount);
        to.registerTransaction(TransactionType.TRANSFERENCIA_RECEBIDA, amount,
                "Transferência recebida da conta " + fromNumber);
    }

    public double getBalance(String accountNumber) throws AccountNotFoundException {
        return findAccount(accountNumber).getBalance();
    }

    /**
     * Percorre o histórico usando explicitamente um Iterator,
     * para deixar claro o uso da interface Iterable/Iterator.
     */
    public void printHistory(String accountNumber) throws AccountNotFoundException {
        Account account = findAccount(accountNumber);
        List<Transaction> history = account.getHistory();

        if (history.isEmpty()) {
            System.out.println("Nenhuma transação registrada ainda.");
            return;
        }

        Iterator<Transaction> it = history.iterator();
        while (it.hasNext()) {
            System.out.println(it.next());
        }
    }

    /**
     * Aplica rendimento em todas as contas poupança do sistema.
     * Demonstra polimorfismo: só as contas que implementam
     * Rendavel entram no "if", sem precisar de um switch por tipo.
     */
    public void applyInterestToAllSavings() {
        for (Account account : data.getAccountsByNumber().values()) {
            if (account instanceof Rendavel) {
                double juros = ((Rendavel) account).aplicarRendimento();
                System.out.printf("Conta %s (%s): rendimento de R$ %.2f aplicado.%n",
                        account.getNumber(), account.getOwner().getName(), juros);
            }
        }
    }

    public List<Account> getAccountsOf(Client client) {
        return client.getAccounts();
    }

    // ---------- Persistência ----------

    public void saveData() {
        fileManager.save(data);
    }
}
