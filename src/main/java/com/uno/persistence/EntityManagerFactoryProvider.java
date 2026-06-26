package com.uno.persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public final class EntityManagerFactoryProvider {

    public static final String RUNTIME_UNIT = "uno-pu";
    public static final String TEST_UNIT = "uno-test-pu";

    static {
        java.util.logging.Logger.getLogger("org.hibernate").setLevel(Level.WARNING);
        java.util.logging.Logger.getLogger("org.jboss").setLevel(Level.WARNING);
    }

    private static volatile EntityManagerFactory runtimeFactory;

    private EntityManagerFactoryProvider() {
    }

    public static synchronized EntityManagerFactory getRuntimeFactory() {
        if (runtimeFactory == null) {
            runtimeFactory = Persistence.createEntityManagerFactory(RUNTIME_UNIT, runtimeOverrides());
        }
        return runtimeFactory;
    }

    public static EntityManagerFactory createTestFactory() {
        return Persistence.createEntityManagerFactory(TEST_UNIT);
    }

    private static Map<String, String> runtimeOverrides() {
        Map<String, String> overrides = new HashMap<>();
        String dbPath = System.getProperty("uno.db.path", System.getenv("UNO_DB_PATH"));
        if (dbPath != null && !dbPath.isBlank()) {
            overrides.put("jakarta.persistence.jdbc.url", "jdbc:h2:file:" + dbPath + ";AUTO_SERVER=FALSE");
        }
        String user = System.getProperty("uno.db.user", System.getenv("UNO_DB_USER"));
        if (user != null && !user.isBlank()) {
            overrides.put("jakarta.persistence.jdbc.user", user);
        }
        String password = System.getProperty("uno.db.password", System.getenv("UNO_DB_PASSWORD"));
        if (password != null) {
            overrides.put("jakarta.persistence.jdbc.password", password);
        }
        return overrides;
    }
}
