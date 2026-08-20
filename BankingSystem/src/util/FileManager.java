package util;

import java.io.*;

/**
 * Responsável por toda a persistência em disco (File I/O).
 * Usa serialização de objetos: simples, robusta e evita ter que
 * escrever/parsear um formato de texto na mão.
 */
public class FileManager {

    private final String filePath;

    public FileManager(String filePath) {
        this.filePath = filePath;
    }

    public void save(BankData data) {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
        } catch (IOException e) {
            System.out.println("⚠ Erro ao salvar os dados: " + e.getMessage());
        }
    }

    /**
     * Carrega os dados do disco. Se o arquivo não existir ainda
     * (primeira execução do sistema), retorna uma base vazia.
     */
    public BankData load() {
        File file = new File(filePath);
        if (!file.exists()) {
            return new BankData();
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            return (BankData) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("⚠ Erro ao carregar os dados, iniciando base vazia: " + e.getMessage());
            return new BankData();
        }
    }
}
