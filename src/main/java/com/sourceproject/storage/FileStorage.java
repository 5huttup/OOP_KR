package com.sourceproject.storage;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileStorage {

    public static void saveList(List<?> list, String filename) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filename))) {
            oos.writeObject(list);
        } catch (IOException e) {
            System.out.println("Ошибка сохранения в файл " + filename + ": " + e.getMessage());
        }
    }

    public static List<?> loadListRaw(String filename) {
        File file = new File(filename);
        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filename))) {
            return (List<?>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Ошибка загрузки из файла " + filename + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }
}


