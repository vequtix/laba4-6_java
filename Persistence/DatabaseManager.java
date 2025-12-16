package Persistence;

import java.io.*;
import java.util.*;

public class DatabaseManager<T> {
    private Map<Integer, T> objects = new HashMap<>();
    private String dbFilePath;
    private Map<Integer, T> objectMap;
    private IdManager idManager;
    private ObjectSerializer<T> serializer;

    public interface ObjectSerializer<T> {
        String serialize(T obj);
        T deserialize(String line);
    }

    private static class IdManager {
        private int currentId = 0;
        public int nextId() {
            currentId++;
            return currentId;
        }
        public void updateCurrentId(int id) {
            if (id > currentId) currentId = id;
        }
    }

    public DatabaseManager(String dbFilePath, ObjectSerializer<T> serializer) {
        this.dbFilePath = dbFilePath;
        this.serializer = serializer;
        this.objectMap = new HashMap<>();
        this.idManager = new IdManager();
    }

        // Загрузка из БД
    public void load() throws IOException {
        objectMap.clear();
        File file = new File(dbFilePath);
        if (!file.exists()) {
            return;
        }

        BufferedReader reader = new BufferedReader(new FileReader(file));
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) continue;
            String[] parts = line.split(";", 2);
            if (parts.length < 2) continue;

            try {
                int id = Integer.parseInt(parts[0]);
                T obj = serializer.deserialize(parts[1]);
                if (obj instanceof Identifiable) {
                    ((Identifiable) obj).setId(id);
                }
                objectMap.put(id, obj);
                idManager.updateCurrentId(id);
            } catch (Exception e) {
                System.err.println("Ошибка при чтении строки базы: " + line);
                e.printStackTrace();
            }
        }
        reader.close();
    }

    // Сохранение в БД
    public void save() throws IOException {
        BufferedWriter writer = new BufferedWriter(new FileWriter(dbFilePath));
        for (Map.Entry<Integer, T> entry : objectMap.entrySet()) {
            writer.write(entry.getKey() + ";" + serializer.serialize(entry.getValue()));
            writer.newLine();
        }
        writer.close();
    }

    // Добавление в БД
    public int add(T obj) {
        int newId = idManager.nextId();
        if (obj instanceof Identifiable) {
            ((Identifiable) obj).setId(newId);
        }
        objectMap.put(newId, obj);
        return newId;
    }

    // Обновление в БД
    public boolean update(int id, T obj) {
        if (!objectMap.containsKey(id)) return false;
        objectMap.put(id, obj);
        return true;
    }

    // Удаление в БД
    public boolean delete(int id) {
        return objectMap.remove(id) != null;
    }

    // Возвращает объект из БД
    public T get(int id) {
        return objectMap.get(id);
    }

    public Collection<T> getAll() {
        return objectMap.values();
    }
}

