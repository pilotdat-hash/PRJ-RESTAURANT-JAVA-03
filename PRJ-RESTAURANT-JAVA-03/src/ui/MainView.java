package ui;

import dao.*;
import model.User;
import java.util.Scanner;

public class MainView {
    private static final Scanner sc = new Scanner(System.in);
    private static final UserDao userDao = new UserDao();
    private static final MenuDao menuDao = new MenuDao();
    private static final TableDao tableDao = new TableDao();
    private static final OrderDao orderDao = new OrderDao();
    private static User currentUser = null;

    public static void main(String[] args) {
        while (true) {
            try {
                if (currentUser == null) {
                    System.out.println("\n========= NHÀ HÀNG DAT PHAM =========");
                    System.out.println("1. Đăng nhập hệ thống");
                    System.out.println("2. Khách hàng mới đăng ký");
                    System.out.println("0. Thoát");
                    System.out.print("Chọn: ");
                    String choice = sc.nextLine();
                    if (choice.equals("1")) login();
                    else if (choice.equals("2")) register();
                    else if (choice.equals("0")) break;
                } else {
                    String role = currentUser.getRole();
                    if (role.equals("MANAGER")) managerMenu();
                    else if (role.equals("CHEF")) chefMenu();
                    else customerMenu();
                }
            } catch (Exception e) { System.out.println(">>> Lỗi nhập liệu: " + e.getMessage()); }
        }
    }

    private static void login() {
        System.out.print("Tên đăng nhập: "); String u = sc.nextLine();
        System.out.print("Mật khẩu: "); String p = sc.nextLine();
        currentUser = userDao.login(u, p);
        if (currentUser != null) System.out.println(">>> Đăng nhập thành công! Vai trò: " + currentUser.getRole());
        else System.out.println(">>> Sai thông tin đăng nhập!");
    }

    private static void register() {
        System.out.print("Nhập Username: "); String u = sc.nextLine();
        System.out.print("Nhập Password: "); String p = sc.nextLine();
        if (userDao.register(u, p)) System.out.println(">>> Đăng ký tài khoản Khách hàng thành công!");
        else System.out.println(">>> Tài khoản đã tồn tại!");
    }

    // ==========================================
    // MENU CHO QUẢN LÝ (ADMIN)
    // ==========================================
    private static void managerMenu() {
        while (currentUser != null) {
            System.out.println("\n--- [QUẢN LÝ: " + currentUser.getUsername() + "] ---");
            System.out.println("1. Quản lý Thực đơn (Thêm/Sửa/Xóa)");
            System.out.println("2. Xem Sơ đồ bàn");
            System.out.println("3. Thanh toán hóa đơn");
            System.out.println("0. Đăng xuất");
            System.out.print("Chọn: ");
            String c = sc.nextLine();

            if (c.equals("1")) {
                manageMenuCRUD(); // Gọi Sub-menu
            } else if (c.equals("2")) {
                tableDao.listAllTables();
            } else if (c.equals("3")) {
                tableDao.listAllTables();
                System.out.print("Nhập ID Bàn cần thanh toán: ");
                int tId = Integer.parseInt(sc.nextLine());
                int oId = orderDao.getOpenOrderIdByTable(tId);
                if (oId != -1) orderDao.checkout(tId, oId);
                else System.out.println(">>> Bàn trống, không có hóa đơn!");
            } else if (c.equals("0")) currentUser = null;
        }
    }

    // SUB-MENU QUẢN LÝ THỰC ĐƠN
    private static void manageMenuCRUD() {
        while (true) {
            menuDao.listAllItems();
            System.out.println("\n1. Thêm món mới | 2. Sửa món | 3. Xóa món | 0. Trở lại");
            System.out.print("Chọn: ");
            String c = sc.nextLine();
            if (c.equals("1")) {
                menuDao.listCategories();
                System.out.print("Nhập ID Danh mục: "); int cid = Integer.parseInt(sc.nextLine());
                System.out.print("Tên món mới: "); String name = sc.nextLine();
                System.out.print("Giá bán: "); double price = Double.parseDouble(sc.nextLine());
                if(menuDao.addMenuItem(cid, name, price)) System.out.println(">>> Thêm thành công!");
            } else if (c.equals("2")) {
                System.out.print("Nhập ID món cần sửa: "); int id = Integer.parseInt(sc.nextLine());
                System.out.print("Tên mới: "); String name = sc.nextLine();
                System.out.print("Giá mới: "); double price = Double.parseDouble(sc.nextLine());
                if(menuDao.updateMenuItem(id, name, price)) System.out.println(">>> Cập nhật thành công!");
            } else if (c.equals("3")) {
                System.out.print("Nhập ID món cần xóa: "); int id = Integer.parseInt(sc.nextLine());
                if(menuDao.deleteMenuItem(id)) System.out.println(">>> Đã xóa!");
            } else if (c.equals("0")) break;
        }
    }

    // ==========================================
    // MENU CHO ĐẦU BẾP (CHEF)
    // ==========================================
    private static void chefMenu() {
        while (currentUser != null) {
            System.out.println("\n--- [KHU VỰC BẾP: " + currentUser.getUsername() + "] ---");
            System.out.println("1. Xem danh sách món đang chờ");
            System.out.println("2. Báo đang nấu món (COOKING)");
            System.out.println("3. Báo món đã xong (READY)");
            System.out.println("0. Đăng xuất");
            System.out.print("Chọn: ");
            String c = sc.nextLine();

            if (c.equals("1")) orderDao.listItemsForChef();
            else if (c.equals("2") || c.equals("3")) {
                System.out.print("Nhập ID OD (cột đầu tiên) để cập nhật: ");
                int id = Integer.parseInt(sc.nextLine());
                String status = c.equals("2") ? "COOKING" : "READY";
                if (orderDao.updateItemStatus(id, status)) System.out.println(">>> Đã cập nhật trạng thái!");
            } else if (c.equals("0")) currentUser = null;
        }
    }

    // ==========================================
    // MENU CHO KHÁCH HÀNG (CUSTOMER)
    // ==========================================
    private static void customerMenu() {
        while (currentUser != null) {
            System.out.println("\n--- [KHÁCH HÀNG: " + currentUser.getUsername() + "] ---");
            System.out.println("1. Chọn bàn trống");
            System.out.println("2. Xem thực đơn & Gọi món");
            System.out.println("0. Đăng xuất");
            System.out.print("Chọn: ");
            String c = sc.nextLine();

            if (c.equals("1")) {
                tableDao.listAllTables();
                System.out.print("ID bàn muốn ngồi: "); int tId = Integer.parseInt(sc.nextLine());
                if ("AVAILABLE".equals(tableDao.getTableStatus(tId))) {
                    if(orderDao.openTable(tId, currentUser.getId())) System.out.println(">>> Nhận bàn thành công!");
                } else System.out.println(">>> Bàn đã có khách!");
            } else if (c.equals("2")) {
                int oId = orderDao.getOpenOrderIdByCustomer(currentUser.getId());
                if (oId == -1) { System.out.println(">>> Vui lòng chọn bàn trước!"); continue; }
                menuDao.listAllItems();
                System.out.print("ID món: "); int mId = Integer.parseInt(sc.nextLine());
                System.out.print("Số lượng: "); int q = Integer.parseInt(sc.nextLine());
                if(orderDao.addOrderItem(oId, mId, q)) System.out.println(">>> Đã thêm món, vui lòng chờ bếp chuẩn bị!");
            } else if (c.equals("0")) currentUser = null;
        }
    }
}