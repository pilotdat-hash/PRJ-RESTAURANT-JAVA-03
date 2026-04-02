package dao;

import java.sql.*;

public class TableDao extends BaseDao {
    public void listAllTables() {
        checkAndInitTables();
        String sql = "SELECT * FROM dining_tables ORDER BY id ASC LIMIT 10";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- DANH SÁCH 10 BÀN ĂN ---");
            boolean coBan = false;
            while (rs.next()) {
                coBan = true;
                int id = rs.getInt("id");
                String status = rs.getString("status");
                String note = status.equals("OCCUPIED") ? "[ ĐÃ CÓ NGƯỜI ]" : "[ Trống ]";
                System.out.println("Bàn số " + id + ": " + rs.getString("table_name") + " -> " + note);
            }
            if (!coBan) System.out.println("(!) Không tìm thấy bàn nào trong Database.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void checkAndInitTables() {
        String countSql = "SELECT COUNT(*) FROM dining_tables";
        try (Connection conn = getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(countSql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                String initSql = "INSERT INTO dining_tables (table_name, capacity, status) VALUES " +
                        "('Bàn 1',4,'AVAILABLE'), ('Bàn 2',4,'AVAILABLE'), ('Bàn 3',4,'AVAILABLE'), " +
                        "('Bàn 4',4,'AVAILABLE'), ('Bàn 5',4,'AVAILABLE'), ('Bàn 6',4,'AVAILABLE'), " +
                        "('Bàn 7',4,'AVAILABLE'), ('Bàn 8',4,'AVAILABLE'), ('Bàn 9',4,'AVAILABLE'), " +
                        "('Bàn 10',4,'AVAILABLE')";
                st.executeUpdate(initSql);
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public String getTableStatus(int tableId) {
        String sql = "SELECT status FROM dining_tables WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("status");
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}