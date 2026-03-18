package server.persistence;

import java.io.*;

public class FileStore {
    public static synchronized <T> void save(String path, T obj) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path))) {
            out.writeObject(obj);
        } catch (Exception e) {
            throw new RuntimeException("Error guardando archivo: " + path + " -> " + e.getMessage(), e);
        }
    }

    @SuppressWarnings("unchecked")
    public static synchronized <T> T load(String path, T defaultObj) {
        File f = new File(path);
        if (!f.exists()) return defaultObj;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path))) {
            return (T) in.readObject();
        } catch (Exception e) {
            return defaultObj;
        }
    }
}
