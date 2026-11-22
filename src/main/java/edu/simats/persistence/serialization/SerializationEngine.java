package edu.simats.persistence.serialization;

import java.io.*;

/**
 * Engine for serializing and deserializing the Hostel object graph.
 * Demonstrates graph persistence, transient field erasure, and schema evolution.
 */
public final class SerializationEngine {

    private SerializationEngine() {
    }

    /**
     * Serializes any Serializable object graph to the specified file.
     */
    public static void serializeToFile(Object obj, File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(
                new BufferedOutputStream(new FileOutputStream(file)))) {
            oos.writeObject(obj);
            oos.flush();
        }
    }

    /**
     * Deserializes an object graph from the specified file.
     */
    @SuppressWarnings("unchecked")
    public static <T> T deserializeFromFile(File file, Class<T> clazz) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(
                new BufferedInputStream(new FileInputStream(file)))) {
            Object obj = ois.readObject();
            return clazz.cast(obj);
        }
    }

    /**
     * Serializes an object to a byte array in memory.
     */
    public static byte[] serializeToBytes(Object obj) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(obj);
            oos.flush();
        }
        return baos.toByteArray();
    }

    /**
     * Deserializes an object from a byte array in memory.
     */
    @SuppressWarnings("unchecked")
    public static <T> T deserializeFromBytes(byte[] bytes, Class<T> clazz) throws IOException, ClassNotFoundException {
        try (ObjectInputStream ois = new ObjectInputStream(new ByteArrayInputStream(bytes))) {
            return clazz.cast(ois.readObject());
        }
    }
}
