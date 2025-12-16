package Persistence;

import java.io.*;
import java.util.*;

public class ConfigManager {
    private Properties props;
    private String filePath;
    private Map<String, User> users;
    private boolean debugMode;
    private boolean autoTests;

    public static class User {
        private String username;
        private String password;
        private String userGroup;

        public User(String username, String password, String userGroup) {
            this.username = username;
            this.password = password;
            this.userGroup = userGroup;
        }

        public String getUsername() { return username; }
        public String getPassword() { return password; }
        public String getUserGroup() { return userGroup; }
    }

    public ConfigManager(String configFilePath) throws IOException {
        props = new Properties();
        filePath = configFilePath;
        users = new HashMap<>();

        try (FileInputStream fis = new FileInputStream(configFilePath)) {
            props.load(fis);
        }
        loadConfig();
    }

    private void loadConfig() {
        int userIndex = 1;
        while (true) {
            String prefix = "user" + userIndex + ".";
            String username = props.getProperty(prefix + "username");

            if (username == null) break;

            String password = props.getProperty(prefix + "password", "");
            String userGroup = props.getProperty(prefix + "userGroup", "user");

            users.put(username, new User(username, password, userGroup));
            userIndex++;
        }

        debugMode = Boolean.parseBoolean(props.getProperty("debugMode", "false"));
        autoTests = Boolean.parseBoolean(props.getProperty("autoTests", "false"));
    }

    // Аутентификация
    public User authenticate(String username, String password) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    public boolean userExists(String username) {
        return users.containsKey(username);
    }

    public Collection<User> getAllUsers() {
        return users.values();
    }

    public boolean isDebugMode() { return debugMode; }
    public boolean isAutoTests() { return autoTests; }

    public void saveConfig() throws IOException {
        try (OutputStream output = new FileOutputStream(filePath)) {
            props.store(output, "Updated config file");
        }
    }
}
