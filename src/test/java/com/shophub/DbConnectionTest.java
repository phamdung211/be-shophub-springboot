package com.shophub;

import com.shophub.config.DbConnection;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import static org.junit.jupiter.api.Assertions.*;

class DbConnectionTest {
    @Test
    void testGetConnection() throws Exception {
        try (Connection conn = DbConnection.getConnection()) {
            assertNotNull(conn);
            assertFalse(conn.isClosed());
            System.out.println("Connected to: " + conn.getCatalog());
        }
    }
}