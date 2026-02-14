package com.parkinglot.dao;

import com.parkinglot.model.ParkingSpot;
import com.parkinglot.model.SpotType;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ParkingSpotDAO {

    public List<ParkingSpot> getAllSpots() {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots ORDER BY floor_number, row_number, spot_number";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                spots.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spots;
    }

    public List<ParkingSpot> getSpotsByFloor(int floorNumber) {
        List<ParkingSpot> spots = new ArrayList<>();
        String sql = "SELECT * FROM parking_spots WHERE floor_number = ? ORDER BY row_number, spot_number";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, floorNumber);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                spots.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spots;
    }

    public List<ParkingSpot> getAvailableSpotsByTypes(List<SpotType> types) {
        List<ParkingSpot> spots = new ArrayList<>();
        if (types.isEmpty()) return spots;

        String placeholders = String.join(",", types.stream().map(t -> "?").toArray(String[]::new));
        String sql = "SELECT * FROM parking_spots WHERE is_occupied = 0 AND spot_type IN (" + placeholders +
                ") ORDER BY floor_number, row_number, spot_number";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < types.size(); i++) {
                ps.setString(i + 1, types.get(i).name());
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                spots.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return spots;
    }

    public ParkingSpot getSpotById(String spotId) {
        String sql = "SELECT * FROM parking_spots WHERE spot_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, spotId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void markOccupied(String spotId, String plate) {
        String sql = "UPDATE parking_spots SET is_occupied = 1, current_plate = ? WHERE spot_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, plate);
            ps.setString(2, spotId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void markAvailable(String spotId) {
        String sql = "UPDATE parking_spots SET is_occupied = 0, current_plate = NULL WHERE spot_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, spotId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public int[] getOccupancyByFloor(int floorNumber) {
        String sql = "SELECT COUNT(*) as total, SUM(CASE WHEN is_occupied = 1 THEN 1 ELSE 0 END) as occupied FROM parking_spots WHERE floor_number = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, floorNumber);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new int[]{rs.getInt("occupied"), rs.getInt("total")};
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return new int[]{0, 0};
    }

    private ParkingSpot mapRow(ResultSet rs) throws SQLException {
        ParkingSpot spot = new ParkingSpot();
        spot.setSpotId(rs.getString("spot_id"));
        spot.setFloorNumber(rs.getInt("floor_number"));
        spot.setRowNumber(rs.getInt("row_number"));
        spot.setSpotNumber(rs.getInt("spot_number"));
        spot.setSpotType(SpotType.valueOf(rs.getString("spot_type")));
        spot.setOccupied(rs.getInt("is_occupied") == 1);
        spot.setCurrentPlate(rs.getString("current_plate"));
        return spot;
    }
}
