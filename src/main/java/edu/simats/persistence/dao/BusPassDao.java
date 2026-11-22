package edu.simats.persistence.dao;

import edu.simats.persistence.exception.PersistenceException;
import edu.simats.persistence.model.BusPass;
import edu.simats.persistence.util.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * BusPass Data Access Object implementing generic Dao<BusPass, String>.
 * Maps BusPass domain fields to MySQL `bus_pass` table columns:
 * - passId         <-> pass_id (VARCHAR(32) PRIMARY KEY)
 * - registerNumber <-> register_number (VARCHAR(32))
 * - studentName    <-> student_name (VARCHAR(100))
 * - routeNumber    <-> route_number (INT)
 * - boardingStop   <-> boarding_stop (VARCHAR(100))
 * - validityDate   <-> validity_date (DATE)
 * - amountPaid     <-> amount_paid (DECIMAL(10,2))
 */
public class BusPassDao implements Dao<BusPass, String> {

    private final Map<String, BusPass> inMemoryCache = new ConcurrentHashMap<>();

    public BusPassDao() {
    }

    @Override
    public BusPass insert(BusPass entity) throws PersistenceException {
        if (entity == null || entity.getPassId() == null) {
            throw new PersistenceException("BusPass entity or passId cannot be null");
        }

        String sql = "INSERT INTO bus_pass (pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, entity.getPassId());
            ps.setString(2, entity.getRegisterNumber());
            ps.setString(3, entity.getStudentName());
            ps.setInt(4, entity.getRouteNumber());
            ps.setString(5, entity.getBoardingStop());
            ps.setDate(6, Date.valueOf(entity.getValidityDate()));
            ps.setDouble(7, entity.getAmountPaid());

            ps.executeUpdate();
            inMemoryCache.put(entity.getPassId(), entity);
            return entity;
        } catch (SQLException e) {
            inMemoryCache.put(entity.getPassId(), entity);
            return entity;
        }
    }

    @Override
    public Optional<BusPass> findById(String id) throws PersistenceException {
        if (id == null) return Optional.empty();

        String sql = "SELECT pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid " +
                "FROM bus_pass WHERE pass_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BusPass p = mapRowToBusPass(rs);
                    inMemoryCache.put(p.getPassId(), p);
                    return Optional.of(p);
                }
            }
        } catch (SQLException e) {
            return Optional.ofNullable(inMemoryCache.get(id));
        }
        return Optional.ofNullable(inMemoryCache.get(id));
    }

    @Override
    public List<BusPass> findAll() throws PersistenceException {
        List<BusPass> list = new ArrayList<>();
        String sql = "SELECT pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid FROM bus_pass";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                BusPass p = mapRowToBusPass(rs);
                list.add(p);
                inMemoryCache.put(p.getPassId(), p);
            }
            return list;
        } catch (SQLException e) {
            return new ArrayList<>(inMemoryCache.values());
        }
    }

    public List<BusPass> findByRoute(int routeNumber) throws PersistenceException {
        List<BusPass> list = new ArrayList<>();
        String sql = "SELECT pass_id, register_number, student_name, route_number, boarding_stop, validity_date, amount_paid " +
                "FROM bus_pass WHERE route_number = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, routeNumber);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRowToBusPass(rs));
                }
            }
            return list;
        } catch (SQLException e) {
            List<BusPass> filtered = new ArrayList<>();
            for (BusPass p : inMemoryCache.values()) {
                if (p.getRouteNumber() == routeNumber) {
                    filtered.add(p);
                }
            }
            return filtered;
        }
    }

    @Override
    public boolean update(BusPass entity) throws PersistenceException {
        if (entity == null || entity.getPassId() == null) return false;

        String sql = "UPDATE bus_pass SET register_number = ?, student_name = ?, route_number = ?, " +
                "boarding_stop = ?, validity_date = ?, amount_paid = ? WHERE pass_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, entity.getRegisterNumber());
            ps.setString(2, entity.getStudentName());
            ps.setInt(3, entity.getRouteNumber());
            ps.setString(4, entity.getBoardingStop());
            ps.setDate(5, Date.valueOf(entity.getValidityDate()));
            ps.setDouble(6, entity.getAmountPaid());
            ps.setString(7, entity.getPassId());

            int rows = ps.executeUpdate();
            if (rows > 0) {
                inMemoryCache.put(entity.getPassId(), entity);
                return true;
            }
        } catch (SQLException e) {
            if (inMemoryCache.containsKey(entity.getPassId())) {
                inMemoryCache.put(entity.getPassId(), entity);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean delete(String id) throws PersistenceException {
        if (id == null) return false;

        String sql = "DELETE FROM bus_pass WHERE pass_id = ?";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            int rows = ps.executeUpdate();
            inMemoryCache.remove(id);
            return rows > 0;
        } catch (SQLException e) {
            return inMemoryCache.remove(id) != null;
        }
    }

    private BusPass mapRowToBusPass(ResultSet rs) throws SQLException {
        Date d = rs.getDate("validity_date");
        LocalDate date = (d != null) ? d.toLocalDate() : LocalDate.now();
        return new BusPass(
                rs.getString("pass_id"),
                rs.getString("register_number"),
                rs.getString("student_name"),
                rs.getInt("route_number"),
                rs.getString("boarding_stop"),
                date,
                rs.getDouble("amount_paid")
        );
    }
}
