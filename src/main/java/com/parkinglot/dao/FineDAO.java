package com.parkinglot.dao;

import com.parkinglot.model.Fine;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FineDAO {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public void insert(Fine fine) {
        String sql = "INSERT INTO fines (license_plate, ticket_id, fine_type, fine_amount, fine_scheme, is_paid, created_at) VALUES (?, ?, ?, ?, ?, 0, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fine.getLicensePlate());
            ps.setString(2, fine.getTicketId());
            ps.setString(3, fine.getFineType());
            ps.setDouble(4, fine.getFineAmount());
            ps.setString(5, fine.getFineScheme());
            ps.setString(6, fine.getCreatedAt().format(FMT));
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Fine> findUnpaidByPlate(String licensePlate) {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM fines WHERE license_plate = ? AND is_paid = 0 ORDER BY created_at";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, licensePlate.toUpperCase());
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fines.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    public void markPaid(int fineId) {
        String sql = "UPDATE fines SET is_paid = 1, paid_at = ? WHERE fine_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().format(FMT));
            ps.setInt(2, fineId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Fine> findAllUnpaid() {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM fines WHERE is_paid = 0 ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                fines.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    public List<Fine> findByTicketId(String ticketId) {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM fines WHERE ticket_id = ? ORDER BY created_at";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticketId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                fines.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    public List<Fine> findAll() {
        List<Fine> fines = new ArrayList<>();
        String sql = "SELECT * FROM fines ORDER BY created_at DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                fines.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return fines;
    }

    private Fine mapRow(ResultSet rs) throws SQLException {
        Fine fine = new Fine();
        fine.setFineId(rs.getInt("fine_id"));
        fine.setLicensePlate(rs.getString("license_plate"));
        fine.setTicketId(rs.getString("ticket_id"));
        fine.setFineType(rs.getString("fine_type"));
        fine.setFineAmount(rs.getDouble("fine_amount"));
        fine.setFineScheme(rs.getString("fine_scheme"));
        fine.setPaid(rs.getInt("is_paid") == 1);
        fine.setCreatedAt(LocalDateTime.parse(rs.getString("created_at"), FMT));
        String paidAt = rs.getString("paid_at");
        if (paidAt != null) {
            fine.setPaidAt(LocalDateTime.parse(paidAt, FMT));
        }
        return fine;
    }
}
