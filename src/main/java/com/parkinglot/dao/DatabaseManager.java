package com.parkinglot.dao;

import com.parkinglot.model.SpotType;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.*;
import java.util.stream.Collectors;

public class DatabaseManager {
    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:parking.db";

    private DatabaseManager() {
        initializeDatabase();
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    private void initializeDatabase() {
        try (Connection conn = getConnection()) {
            // Execute schema.sql
            InputStream is = getClass().getClassLoader().getResourceAsStream("schema.sql");
            if (is != null) {
                String schema = new BufferedReader(new InputStreamReader(is))
                        .lines().collect(Collectors.joining("\n"));
                String[] statements = schema.split(";");
                Statement stmt = conn.createStatement();
                for (String sql : statements) {
                    sql = sql.trim();
                    if (!sql.isEmpty()) {
                        stmt.execute(sql);
                    }
                }
                stmt.close();
            }

            // Seed parking spots if empty
            ResultSet rs = conn.createStatement().executeQuery("SELECT COUNT(*) FROM parking_spots");
            if (rs.next() && rs.getInt(1) == 0) {
                seedParkingSpots(conn);
            }
            rs.close();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private void seedParkingSpots(Connection conn) throws SQLException {
        // 5 floors, 4 rows per floor, 5 spots per row = 100 spots
        // Row type assignments per floor:
        // Floor 1-2: Row1=COMPACT, Row2=REGULAR, Row3=HANDICAPPED, Row4=RESERVED
        // Floor 3:   Row1=COMPACT, Row2=REGULAR, Row3=REGULAR, Row4=RESERVED
        // Floor 4-5: Row1=COMPACT, Row2=REGULAR, Row3=REGULAR, Row4=COMPACT

        String sql = "INSERT INTO parking_spots (spot_id, floor_number, row_number, spot_number, spot_type, is_occupied) VALUES (?, ?, ?, ?, ?, 0)";
        PreparedStatement ps = conn.prepareStatement(sql);

        for (int floor = 1; floor <= 5; floor++) {
            for (int row = 1; row <= 4; row++) {
                SpotType type = getSpotTypeForFloorRow(floor, row);
                for (int spot = 1; spot <= 5; spot++) {
                    String spotId = String.format("F%d-R%d-S%d", floor, row, spot);
                    ps.setString(1, spotId);
                    ps.setInt(2, floor);
                    ps.setInt(3, row);
                    ps.setInt(4, spot);
                    ps.setString(5, type.name());
                    ps.addBatch();
                }
            }
        }
        ps.executeBatch();
        ps.close();
    }

    private SpotType getSpotTypeForFloorRow(int floor, int row) {
        if (floor <= 2) {
            switch (row) {
                case 1: return SpotType.COMPACT;
                case 2: return SpotType.REGULAR;
                case 3: return SpotType.HANDICAPPED;
                case 4: return SpotType.RESERVED;
            }
        } else if (floor == 3) {
            switch (row) {
                case 1: return SpotType.COMPACT;
                case 2: return SpotType.REGULAR;
                case 3: return SpotType.REGULAR;
                case 4: return SpotType.RESERVED;
            }
        } else {
            switch (row) {
                case 1: return SpotType.COMPACT;
                case 2: return SpotType.REGULAR;
                case 3: return SpotType.REGULAR;
                case 4: return SpotType.COMPACT;
            }
        }
        return SpotType.REGULAR;
    }
}
