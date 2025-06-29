package it.unimib.sd2025;

public class DBHandler {

    private String inputString;
    private Database database;

    /**
     * Constructs a new Handler with the specified input string and database.
     * @param inputString the input string to process
     * @param database the database to interact with
     */
    public DBHandler(String inputString, Database database) {
        this.inputString = inputString.trim();
        this.database = database;
    }

    /**
     * Sets the input string for processing.
     * @param inputString the input string to process
     */
    public void setInputString(String inputString) {
        this.inputString = inputString.trim();
    }

    /**
     * Processes the input string and returns the result.
     * The input string can be a command to get a value, set a value,
     * or retrieve all keys from the database.
     * @return the result of processing the input string
     */
    public String processInput() {
        // Split the input string into substrings based on whitespace
        String[] tokens = inputString.split("\\s+");
        String command = tokens[0];
        String key = tokens.length > 1 ? tokens[1].trim() : null;
        String value = tokens.length > 2 ? tokens[2].trim() : null;

        switch (command) {
            case "GET":
                if (tokens.length != 2) {
                    return "Invalid command. Usage: get <key>";
                }
                return database.getValue(key);
            case "POST":
                if (tokens.length != 3) {
                    return "Invalid command. Usage: post <key> <value>";
                }
                if (database.getValue(key) != null) {
                    return "Key already exists";
                }
                database.setValue(key, value);
                return "Value added successfully.";
            case "PUT":
                if (tokens.length != 3) {
                    return "Invalid command. Usage: put <key> <value>";
                }
                database.modifyValue(key, value);
                return "Value modified successfully.";
            case "DELETE":
                if (tokens.length != 2) {
                    return "Invalid command. Usage: delete <key>";
                }
                database.removeValue(key);
                return "Value deleted successfully.";
            case "NAME":
                return database.getName();
            case "KEYS":
                return database.getKeys();
            default:
                return "Unknown command: " + command;
        }
    }
}
