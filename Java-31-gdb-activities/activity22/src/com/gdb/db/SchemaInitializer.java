package com.gdb.db;

import java.io.*;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Initializes the database schema idempotently by executing schema.sql DDL statements.
 */
public class SchemaInitializer {

    // ============================================================
    // 📝 STEP 5: Implement initialize(ConnectionProvider provider)
    //
    // INSTRUCTIONS:
    //   1. Obtain a Connection from provider.
    //   2. Read the contents of schema.sql from resource stream or file.
    //   3. Split SQL script into individual statements by semicolon ';'.
    //   4. Execute each non-empty statement using Statement.execute(sql).
    // ============================================================
    public static void initialize(ConnectionProvider provider) {
        // TODO: Step 5 - initialize database tables using schema.sql
        if(provider==null){
            return;
        }
        String sql=readSchemaSql();
        if(sql==null||sql.trim().isEmpty()){
            throw new RuntimeException("schema.sql is empty or not found");
        }
        try(Connection conn=provider.getConnection();
             Statement stmt=conn.createStatement()){
            String[] statements=sql.split(";");
            for(String s : statements){
                String trimmed=s.trim();
                if(!trimmed.isEmpty()){
                    stmt.execute(trimmed);
                }
            }
        }catch(SQLException e){
            throw new RuntimeException("Failed to initialize database schema: "+e.getMessage(),e);
        }
    }

    // ============================================================
    // 📝 STEP 6: Helper Method to Read SQL Script
    // ============================================================
    public static String readSchemaSql() {
        // TODO: Step 6 - read and return schema.sql content
        String[] candidatePaths={
            "schema.sql",
            "src/main/resources/schema.sql",
            "bin/schema.sql"
        };
        for(String p : candidatePaths){
            File f=new File(p);
            if(f.exists()){
                try(BufferedReader reader=new BufferedReader(new FileReader(f))){
                    StringBuilder sb=new StringBuilder();
                    String line;
                    while((line=reader.readLine())!=null){
                        sb.append(line).append("\n");
                    }
                    return sb.toString();
                }catch(IOException ignored){}
            }
        }
        try(InputStream in=SchemaInitializer.class.getResourceAsStream("/schema.sql")){
            if(in!=null){
                try(BufferedReader reader=new BufferedReader(new InputStreamReader(in))){
                    StringBuilder sb=new StringBuilder();
                    String line;
                    while((line=reader.readLine())!=null){
                        sb.append(line).append("\n");
                    }
                    return sb.toString();
                }
            }
        }catch(IOException ignored){}
        return "CREATE TABLE IF NOT EXISTS accounts (account_number INTEGER PRIMARY KEY, account_holder_name TEXT NOT NULL, age INTEGER NOT NULL, balance REAL NOT NULL, account_type TEXT NOT NULL, status TEXT NOT NULL, pin INTEGER, opening_date TEXT NOT NULL, overdraft_used REAL DEFAULT 0, interest_earned REAL DEFAULT 0);\n"+
               "CREATE TABLE IF NOT EXISTS transactions (transaction_id TEXT PRIMARY KEY, timestamp TEXT NOT NULL, account_number INTEGER NOT NULL, type TEXT NOT NULL, amount REAL NOT NULL, balance_after REAL NOT NULL, status TEXT NOT NULL, from_account INTEGER, to_account INTEGER, description TEXT);";
    }
}
