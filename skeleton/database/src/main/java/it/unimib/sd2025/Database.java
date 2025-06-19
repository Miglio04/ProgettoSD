package it.unimib.sd2025;

import java.util.concurrent.ConcurrentHashMap;

/**
 * Represents a simple database that stores key-value pairs.
 * The database is thread-safe and allows concurrent access.
 * It provides methods to get and set values, validate keys and values,
 * and manage the database name.
 */
public final class Database {

    /**
     * The name of the database.
     * It must be a non-null and non-empty string.
     */
    private String name;

    /**
     * Thread-safe storage for key-value pairs.
     * Uses ConcurrentHashMap to allow concurrent access.
     */
    private ConcurrentHashMap<String, String> data;

    /**
     * Constructs a new Database with the specified name.
     * Checks the validity of the name.
     * Initializes the data storage as a ConcurrentHashMap.
     * @param name the name of the database
     */
    public Database(String name) {
        setName(name);
        this.data = new ConcurrentHashMap<>();
    }

    /**
     * Returns the name of the database.
     */
    public String getName() {
        return this.name;
    }

    /**
     * Sets the name of the database.
     * Checks the validity of the name.
     * @param name the new name of the database
     */
    public void setName(String name) {
        validateName(name);
        this.name = name;
    }

    /**
     * Returns all the keys in the database.
     */
    public String getKeys() {
        return "[" + String.join(",", this.data.keySet()) + "]";
    }

    /**
     *  Returns the value associated with the key.
     *  Checks the validity of the key.
     *  @param key the key whose value is to be retrieved
     */
    public String getValue(String key) {
        validateKey(key);
        if (!this.data.containsKey(key)) {
            throw new IllegalArgumentException("Key does not exist in the database");
        }
        return this.data.get(key);
    }

    /**
     * Sets the value for the specified key.
     * Checks the validity of the key and value.
     * @param key the key for which the value is to be set
     * @param value the value to be set for the key
     */
    public void setValue(String key, String value) {
        validateKey(key);
        validateValue(value);
        if (this.data.containsKey(key)) {
            throw new IllegalArgumentException("Key already exists in the database");
        }
        this.data.put(key, value);
    }

    /**
     * Modifies the value associated with the specified key.
     * Checks the validity of the key and value.
     * @param key the key whose value is to be modified
     * @param value the new value to be set for the key
     */
    public void modifyValue(String key, String value) {
        validateKey(key);
        validateValue(value);
        if (!this.data.containsKey(key)) {
            throw new IllegalArgumentException("Key does not exist in the database");
        }
        this.data.put(key, value);
    }

    /**
     * Removes the value associated with the specified key.
     * Checks the validity of the key.
     * @param key the key whose value is to be removed
     */
    public void removeValue(String key) {
        validateKey(key);
        this.data.remove(key);
    }

    /**
     * Removes all the data from the database and replaces it with the provided data.
     * Checks the validity of the provided data.
     * @param data the key to be removed
     */
    public void setAllData(ConcurrentHashMap<String, String> data) {
        if(data == null) {
            throw new IllegalArgumentException("Data cannot be null");
        }
        for (String key : data.keySet()) {
            validateKey(key);
            validateValue(data.get(key));
        }
        this.data.clear();
        this.data.putAll(data);
    }

    /**
     * Validates the provided key.
     * @param key
     * @throws IllegalArgumentException if the key is null, empty, or does not exist in the database
     */
    public void validateKey(String key) {
        if(key == null || key.isEmpty()) {
            throw new IllegalArgumentException("Key cannot be null");
        }
    }

    /**
     * Validates the provided value.
     * @param value
     * @throws IllegalArgumentException if the value is null or empty
     */
    public void validateValue(String value) {
        if(value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Value cannot be null");
        }
    }

    /**
     * Validates the provided name.
     * @param name
     * @throws IllegalArgumentException if the name is null or empty
     */
    public void validateName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
    }
}