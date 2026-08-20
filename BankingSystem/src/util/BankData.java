package util;

import model.Account;
import model.Client;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;

/**
 * Objeto "envelope" que agrupa tudo que precisa ser salvo em disco.
 * Serializar um único objeto BankData é mais simples do que
 * gerenciar dois arquivos separados.
 */
public class BankData implements Serializable {

    private static final long serialVersionUID = 1L;

    private Map<String, Client> clientsByCpf = new HashMap<>();
    private Map<String, Account> accountsByNumber = new HashMap<>();
    private int accountSequence = 1;

    public Map<String, Client> getClientsByCpf() {
        return clientsByCpf;
    }

    public Map<String, Account> getAccountsByNumber() {
        return accountsByNumber;
    }

    public int getAccountSequence() {
        return accountSequence;
    }

    public void setAccountSequence(int accountSequence) {
        this.accountSequence = accountSequence;
    }
}
