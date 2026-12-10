package com.twomuchdrama.database;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class DatabaseConfig {
    public static final String FILE_NAME = "db.properties";

    private final String host;
    private final int port;
    private final String database;
    private final String user;
    private final String password;
    private final String source;
    private final Properties properties;

    private DatabaseConfig(Properties p, String source) {
        this.properties = p;
        this.host = p.getProperty("db.host", "localhost").trim();
        this.port = Integer.parseInt(p.getProperty("db.port", "3306").trim());
        this.database = p.getProperty("db.name", "twomuchdrama").trim();
        this.user = p.getProperty("db.user", "root").trim();
        this.password = p.getProperty("db.password", "");
        this.source = source;
    }

    public static DatabaseConfig load() {
        Properties props = new Properties();
        Path external = Path.of(FILE_NAME);
        if (Files.isRegularFile(external)) {
            try (Reader reader = Files.newBufferedReader(external, StandardCharsets.UTF_8)) {
                props.load(reader);
                return new DatabaseConfig(props, external.toAbsolutePath().toString());
            } catch (IOException e) {
                System.err.println("Could not read " + external.toAbsolutePath() + ": " + e.getMessage());
            }
        }
        try (InputStream in = DatabaseConfig.class.getResourceAsStream("/" + FILE_NAME)) {
            if (in != null) {
                props.load(in);
                return new DatabaseConfig(props, "classpath:/" + FILE_NAME);
            }
        } catch (IOException e) {
            System.err.println("Could not read bundled " + FILE_NAME + ": " + e.getMessage());
        }
        return new DatabaseConfig(props, "built-in defaults");
    }

    public String getJdbcUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?createDatabaseIfNotExist=true"
                + "&useUnicode=true&characterEncoding=UTF-8"
                + "&allowPublicKeyRetrieval=true&useSSL=false";
    }

    public String getHost() { return host; }
    public int getPort() { return port; }
    public String getDatabase() { return database; }
    public String getUser() { return user; }
    public String getPassword() { return password; }
    public String getSource() { return source; }

    public String getProperty(String key, String fallback) {
        String v = properties.getProperty(key);
        return v == null || v.isBlank() ? fallback : v.trim();
    }
}
