package service;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class TextFileStorage {

    // حفظ قائمة النصوص في ملف نصي معين
    public static void saveToFile(String filename, List<String> lines) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filename))) {
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // قراءة البيانات من ملف نصي وإرجاعها كقسطر
    public static List<String> readFromFile(String filename) {
        List<String> lines = new ArrayList<>();
        File file = new File(filename);
        if (!file.exists()) {
            return lines; // إذا لم يكن الملف موجوداً بعد، نرجع قائمة فارغة
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return lines;
    }
}