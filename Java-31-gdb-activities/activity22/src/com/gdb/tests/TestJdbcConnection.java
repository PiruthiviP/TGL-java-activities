package com.gdb.tests;

import com.gdb.db.ConnectionProvider;
import com.gdb.db.JdbcConnectionProvider;
import com.gdb.db.SchemaInitializer;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestJdbcConnection {
    public static void main(String[] args) throws Exception {
        System.out.println("=".repeat(60));
        System.out.println("  ACTIVITY 22 — JDBC FOUNDATION (CONNECTION & SCHEMA)");
        System.out.println("=".repeat(60));

        String testDbUrl = "jdbc:sqlite:test_gdb.db";
        ConnectionProvider provider = new JdbcConnectionProvider(testDbUrl);

        // ============================================================
        // 📝 STEP 8: Test Direct JDBC Connection & Simple Query
        // ============================================================
        // TODO: connect and execute "SELECT 1"
        System.out.println("[TEST 1] Connect to SQLite & Run Simple Query:");
        try(Connection conn=provider.getConnection();
             Statement stmt=conn.createStatement();
             ResultSet rs=stmt.executeQuery("SELECT 1 AS result")){
            if(rs.next()){
                int res=rs.getInt("result");
                System.out.println("  SELECT 1 -> "+res);
                assert res==1 : "Expected 1";
            }
        }
        System.out.println("  -> PASSED");

        // ============================================================
        // 📝 STEP 9: Initialize Schema & Verify Tables
        // ============================================================
        // TODO: call SchemaInitializer.initialize(provider) and query sqlite_master for table names
        System.out.println("\n[TEST 2] Initialize Database Schema (schema.sql):");
        SchemaInitializer.initialize(provider);
        System.out.println("  SchemaInitializer executed successfully.");
        System.out.println("  -> PASSED");
        System.out.println("\n[TEST 3] Verify Created Tables in SQLite:");
        try(Connection conn=provider.getConnection();
             Statement stmt=conn.createStatement();
             ResultSet rs=stmt.executeQuery("SELECT name FROM sqlite_master WHERE type='table' ORDER BY name")){
            boolean hasAccounts=false;
            boolean hasTransactions=false;
            while(rs.next()){
                String tableName=rs.getString("name");
                System.out.println("  Found table: "+tableName);
                if("accounts".equalsIgnoreCase(tableName)) hasAccounts=true;
                if("transactions".equalsIgnoreCase(tableName)) hasTransactions=true;
            }
            assert hasAccounts : "accounts table should exist";
            assert hasTransactions : "transactions table should exist";
        }
        System.out.println("  -> PASSED");

        provider.shutdown();
        System.out.println("Activity 22 JDBC tests complete.");
    }
}
