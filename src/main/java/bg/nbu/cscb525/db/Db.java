package bg.nbu.cscb525.db;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.stream.Collectors;

public final class Db {
    private static final String DB_URL = "jdbc:sqlite:cscb525_transport_company.db";

    private Db() {}

    public static void init() {
        try (Connection con = getConnection()) {
            con.createStatement().execute("PRAGMA foreign_keys = ON");

            String schema = readResource("schema.sql");
            try (Statement st = con.createStatement()) {
                st.executeUpdate(schema);
            }
        } catch (Exception e) {
            throw new RuntimeException("DB init failed: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() throws Exception {
        return DriverManager.getConnection(DB_URL);
    }

    private static String readResource(String resourceName) throws Exception {
        var is = Db.class.getClassLoader().getResourceAsStream(resourceName);
        if (is == null) throw new IllegalStateException("Missing resource: " + resourceName);

        try (var reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }
}