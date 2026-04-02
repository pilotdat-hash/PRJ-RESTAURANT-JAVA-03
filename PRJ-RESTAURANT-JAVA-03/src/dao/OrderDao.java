package dao;

import java.sql.*;

public class OrderDao extends BaseDao {

    public boolean openTable(int tableId, int customerId) {
        String sqlOrder = "INSERT INTO orders (customer_id, table_id, status) VALUES (?, ?, 'OPEN')";
        String sqlTable = "UPDATE dining_tables SET status = 'OCCUPIED' WHERE id = ?";
        try (Connection conn = getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlOrder); PreparedStatement ps2 = conn.prepareStatement(sqlTable)) {
                ps1.setInt(1, customerId); ps1.setInt(2, tableId); ps1.executeUpdate();
                ps2.setInt(1, tableId); ps2.executeUpdate();
                conn.commit(); return true;
            } catch (SQLException e) { conn.rollback(); return false; }
        } catch (SQLException e) { return false; }
    }

    public boolean addOrderItem(int orderId, int menuItemId, int quantity) {
        String sql = "INSERT INTO order_details (order_id, menu_item_id, quantity, price_at_order, item_status) " +
                "VALUES (?, ?, ?, (SELECT price FROM menu_items WHERE id = ?), 'PENDING')";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId); ps.setInt(2, menuItemId); ps.setInt(3, quantity); ps.setInt(4, menuItemId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public int getOpenOrderIdByTable(int tableId) {
        String sql = "SELECT id FROM orders WHERE table_id = ? AND status = 'OPEN'";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) { } return -1;
    }

    public int getOpenOrderIdByCustomer(int customerId) {
        String sql = "SELECT id FROM orders WHERE customer_id = ? AND status = 'OPEN' ORDER BY id DESC LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, customerId); ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) { } return -1;
    }

    public void listItemsForChef() {
        String sql = "SELECT od.id, m.name, od.quantity, t.table_name, od.item_status FROM order_details od " +
                "JOIN menu_items m ON od.menu_item_id = m.id JOIN orders o ON od.order_id = o.id " +
                "JOIN dining_tables t ON o.table_id = t.id WHERE od.item_status IN ('PENDING', 'COOKING') AND o.status = 'OPEN'";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.printf("\n%-5s | %-20s | %-5s | %-10s | %-10s\n", "ID OD", "Tên Món", "SL", "Bàn", "Trạng thái");
            while (rs.next()) System.out.printf("%-5d | %-20s | %-5d | %-10s | %-10s\n",
                    rs.getInt("id"), rs.getString("name"), rs.getInt("quantity"), rs.getString("table_name"), rs.getString("item_status"));
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean updateItemStatus(int odId, String status) {
        String sql = "UPDATE order_details SET item_status = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status); ps.setInt(2, odId); return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public void checkout(int tableId, int orderId) {
        String sqlDetails = "SELECT m.name, od.quantity, od.price_at_order, (od.quantity * od.price_at_order) as subtotal " +
                "FROM order_details od JOIN menu_items m ON od.menu_item_id = m.id WHERE od.order_id = ?";
        double total = 0;
        try (Connection conn = getConnection()) {
            System.out.println("\n=============================================");
            System.out.println("        HÓA ĐƠN CHI TIẾT - BÀN " + tableId);
            System.out.println("---------------------------------------------");
            try (PreparedStatement ps = conn.prepareStatement(sqlDetails)) {
                ps.setInt(1, orderId); ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    double sub = rs.getDouble("subtotal"); total += sub;
                    System.out.printf("%-20s | x%-3d | %-10.0f\n", rs.getString("name"), rs.getInt("quantity"), sub);
                }
            }
            conn.setAutoCommit(false);
            String upOrder = "UPDATE orders SET total_amount = ?, status = 'COMPLETED' WHERE id = ?";
            String upTable = "UPDATE dining_tables SET status = 'AVAILABLE' WHERE id = ?";
            try (PreparedStatement ps1 = conn.prepareStatement(upOrder); PreparedStatement ps2 = conn.prepareStatement(upTable)) {
                ps1.setDouble(1, total); ps1.setInt(2, orderId); ps1.executeUpdate();
                ps2.setInt(1, tableId); ps2.executeUpdate();
                conn.commit();
                System.out.println("---------------------------------------------");
                System.out.println("TỔNG TIỀN: " + String.format("%,.0f", total) + " VNĐ");
                System.out.println(">>> ĐÃ THANH TOÁN. TRẢ BÀN THÀNH CÔNG.");
            } catch (SQLException e) { conn.rollback(); }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}