package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Representa o cliente/correntista do banco.
 * Um cliente pode ter várias contas (corrente e/ou poupança).
 *
 * Encapsulamento: todos os campos são privados; o acesso externo
 * é feito só através de métodos (getters e métodos de negócio).
 */
public class Client implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String cpf;
    private String name;
    private String password; // em produção isso seria um hash (bcrypt etc.)
    private final List<Account> accounts;

    public Client(String cpf, String name, String password) {
        this.cpf = cpf;
        this.name = name;
        this.password = password;
        this.accounts = new ArrayList<>();
    }

    public String getCpf() {
        return cpf;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    /**
     * Verifica a senha sem nunca expor o campo diretamente.
     */
    public boolean checkPassword(String attempt) {
        return this.password != null && this.password.equals(attempt);
    }

    public void changePassword(String newPassword) {
        this.password = newPassword;
    }

    public void addAccount(Account account) {
        accounts.add(account);
    }

    /**
     * Retorna uma cópia não modificável para não permitir que
     * código externo altere a lista interna diretamente.
     */
    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Client)) return false;
        Client client = (Client) o;
        return cpf.equals(client.cpf);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cpf);
    }

    @Override
    public String toString() {
        return String.format("%s (CPF: %s) - %d conta(s)", name, cpf, accounts.size());
    }
}
