package org.example.demo.util;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class DBUtil {

    private static final EntityManagerFactory emf =
            createEntityManagerFactory();

    private static EntityManagerFactory createEntityManagerFactory() {
        String url = System.getenv("DB_URL");
        String username = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || username == null || password == null
                || url.isEmpty() || username.isEmpty()
                || password.isEmpty()) {
            throw new IllegalStateException(
                    "Missing DB_URL, DB_USER or DB_PASSWORD"
            );
        }

        Map<String, Object> properties = new HashMap<>();

        properties.put("javax.persistence.jdbc.url", url);
        properties.put("javax.persistence.jdbc.driver",
                "org.postgresql.Driver");
        properties.put("javax.persistence.jdbc.user", username);
        properties.put("javax.persistence.jdbc.password", password);

        return Persistence.createEntityManagerFactory(
                "emailListPU", properties
        );
    }

    public static EntityManagerFactory getEmFactory() {
        return emf;
    }
}