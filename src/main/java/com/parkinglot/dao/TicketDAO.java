package com.parkinglot.dao;

import com.parkinglot.model.ParkingTicket;
import com.parkinglot.model.VehicleType;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TicketDAO {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_LOCAL_DATE_TIME;

    public void insert(ParkingTicket ticket) {
        String sql = "INSERT INTO parking_tickets (ticket_id, license_plate, vehicle_type, spot_id, entry_time, is_active, has_handicapped_card) VALUES (?, ?, ?, ?, ?, 1, ?)";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticket.getTicketId());
            ps.setString(2, ticket.getLicensePlate());
            ps.setString(3, ticket.getVehicleType().name());
            ps.setString(4, ticket.getSpotId());
            ps.setString(5, ticket.getEntryTime().format(FMT));
            ps.setInt(6, ticket.isHasHandicappedCard() ? 1 : 0);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ParkingTicket findActiveByPlate(String licensePlate) {
        String sql = "SELECT * FROM parking_tickets WHERE license_plate = ? AND is_active = 1";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, licensePlate.toUpperCase());
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return mapRow(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void updateExit(ParkingTicket ticket) {
        String sql = "UPDATE parking_tickets SET exit_time = ?, duration_hours = ?, is_active = 0 WHERE ticket_id = ?";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ticket.getExitTime().format(FMT));
            ps.setInt(2, ticket.getDurationHours());
            ps.setString(3, ticket.getTicketId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<ParkingTicket> findAllActive() {
        List<ParkingTicket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM parking_tickets WHERE is_active = 1 ORDER BY entry_time DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tickets.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tickets;
    }

    public List<ParkingTicket> findAll() {
        List<ParkingTicket> tickets = new ArrayList<>();
        String sql = "SELECT * FROM parking_tickets ORDER BY entry_time DESC";
        try (Connection conn = DatabaseManager.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                tickets.add(mapRow(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return tickets;
    }

    private ParkingTicket mapRow(ResultSet rs) throws SQLException {
        ParkingTicket ticket = new ParkingTicket();
        ticket.setTicketId(rs.getString("ticket_id"));
        ticket.setLicensePlate(rs.getString("license_plate"));
        ticket.setVehicleType(VehicleType.valueOf(rs.getString("vehicle_type")));
        ticket.setSpotId(rs.getString("spot_id"));
        ticket.setEntryTime(LocalDateTime.parse(rs.getString("entry_time"), FMT));
        String exitTime = rs.getString("exit_time");
        if (exitTime != null) {
            ticket.setExitTime(LocalDateTime.parse(exitTime, FMT));
        }
        ticket.setDurationHours(rs.getInt("duration_hours"));
        ticket.setActive(rs.getInt("is_active") == 1);
        ticket.setHasHandicappedCard(rs.getInt("has_handicapped_card") == 1);
        return ticket;
    }
}
