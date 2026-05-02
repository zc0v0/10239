package com.reconciliation.util;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DBInitializer {
    
    public static void initialize() {
        try (Connection conn = DBUtil.getConnection();
             Statement stmt = conn.createStatement()) {
            
            InputStream is = DBInitializer.class.getClassLoader().getResourceAsStream("schema.sql");
            if (is == null) {
                System.out.println("Warning: schema.sql not found");
                return;
            }
            
            String sql = new BufferedReader(new InputStreamReader(is))
                    .lines().collect(Collectors.joining("\n"));
            
            String[] statements = sql.split(";");
            for (String statement : statements) {
                statement = statement.trim();
                if (!statement.isEmpty()) {
                    stmt.execute(statement);
                }
            }
            
            System.out.println("Database initialized successfully");
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
