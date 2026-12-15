package org.example.demo.dao;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManagerFactory;
import javax.persistence.Persistence;

public class DBUtil {

    private static final EntityManagerFactory emf =
            createEntityManagerFactory();

    private static EntityManagerFactory createEntityManagerFactory() {
        Map<String, Object> properties = new HashMap<>();

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isEmpty()) {
            throw new IllegalStateException(
                    "Chua cau hinh bien moi truong DB_PASSWORD"
            );
        }

        properties.put(
                "javax.persistence.jdbc.password",
                password
        );

        return Persistence.createEntityManagerFactory(
                "emailListPU",
                properties
        );
    }

    public static EntityManagerFactory getEmFactory() {
        return emf;
    }
}