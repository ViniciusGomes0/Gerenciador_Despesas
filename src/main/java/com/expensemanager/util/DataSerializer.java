package com.expensemanager.util;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class DataSerializer<T extends Serializable> {
    private static final String DATA_DIR = System.getProperty("user.home") + File.separator + ".expensemanager";
    private final String fileName;

    public DataSerializer(String fileName, Class<T> type) {
        this.fileName = fileName;
        ensureDataDir();
    }

    private void ensureDataDir() {
        try {
            Files.createDirectories(Paths.get(DATA_DIR));
        } catch (IOException e) {
            System.err.println("Erro ao criar diretório de dados: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> loadAll() {
        Path filePath = Paths.get(DATA_DIR, fileName);
        if (!Files.exists(filePath)) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath.toFile()))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) {
            System.err.println("Erro ao carregar " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void saveAll(List<T> items) {
        Path filePath = Paths.get(DATA_DIR, fileName);
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath.toFile()))) {
            oos.writeObject(new ArrayList<>(items));
        } catch (IOException e) {
            System.err.println("Erro ao salvar " + fileName + ": " + e.getMessage());
        }
    }

    public static String getDataDir() {
        return DATA_DIR;
    }
}
