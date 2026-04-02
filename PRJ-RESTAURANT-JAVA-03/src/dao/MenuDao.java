package dao;

import java.sql.*;

public class MenuDao extends BaseDao {

    public void listAllItems() {
        String sql = "SELECT m.id, m.name, m.price, c.name AS category_name FROM menu_items m JOIN categories c ON m.category_id = c.id ORDER BY m.id ASC";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n--- THỰC ĐƠN NHÀ HÀNG ---");
            System.out.printf("%-5s | %-20s | %-15s | %-10s\n", "ID", "Tên món", "Danh mục", "Giá (VNĐ)");
            while (rs.next()) {
                System.out.printf("%-5d | %-20s | %-15s | %-10.0f\n",
                        rs.getInt("id"), rs.getString("name"), rs.getString("category_name"), rs.getDouble("price"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void listCategories() {
        String sql = "SELECT * FROM categories";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            System.out.print("Danh mục có sẵn: ");
            while (rs.next()) System.out.print("[" + rs.getInt("id") + " - " + rs.getString("name") + "] ");
            System.out.println();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public boolean addMenuItem(int categoryId, String name, double price) {
        String sql = "INSERT INTO menu_items (category_id, name, price) VALUES (?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId); ps.setString(2, name); ps.setDouble(3, price);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean updateMenuItem(int id, String name, double price) {
        String sql = "UPDATE menu_items SET name = ?, price = ? WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name); ps.setDouble(2, price); ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }

    public boolean deleteMenuItem(int id) {
        String sql = "DELETE FROM menu_items WHERE id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.out.println(">>> Không thể xóa món ăn này vì đã có trong hóa đơn cũ!");
            return false;
        }
    }
}