import java.sql.*;
import java.util.Scanner;

public class ProductCRUD {
    // Database credentials
    static final String URL = "jdbc:mysql://localhost:3306/testdb"; // change 'testdb' to your DB name
    static final String USER = "root";  // your MySQL username
    static final String PASS = "root";  // your MySQL password

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        Connection con = null;

        try {
            // Load JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish connection
            con = DriverManager.getConnection(URL, USER, PASS);
            con.setAutoCommit(false); // transaction handling

            int choice;
            do {
                System.out.println("\n===== PRODUCT MANAGEMENT SYSTEM =====");
                System.out.println("1. Add Product");
                System.out.println("2. View All Products");
                System.out.println("3. Update Product");
                System.out.println("4. Delete Product");
                System.out.println("5. Exit");
                System.out.print("Enter your choice: ");
                choice = sc.nextInt();

                switch (choice) {
                    case 1:
                        addProduct(con, sc);
                        break;
                    case 2:
                        viewProducts(con);
                        break;
                    case 3:
                        updateProduct(con, sc);
                        break;
                    case 4:
                        deleteProduct(con, sc);
                        break;
                    case 5:
                        System.out.println("Exiting... Thank you!");
                        break;
                    default:
                        System.out.println("Invalid choice! Please try again.");
                }
            } while (choice != 5);

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            try {
                if (con != null) con.rollback();
                System.out.println("Transaction rolled back.");
            } catch (SQLException ex) {
                System.out.println("Rollback failed: " + ex.getMessage());
            }
        } finally {
            try {
                if (con != null) con.close();
            } catch (SQLException e) {
                System.out.println("Connection close error: " + e.getMessage());
            }
            sc.close();
        }
    }

    // CREATE
    private static void addProduct(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Product ID: ");
        int id = sc.nextInt();
        sc.nextLine();
        System.out.print("Enter Product Name: ");
        String name = sc.nextLine();
        System.out.print("Enter Product Price: ");
        double price = sc.nextDouble();

        String query = "INSERT INTO product (id, name, price) VALUES (?, ?, ?)";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, id);
        ps.setString(2, name);
        ps.setDouble(3, price);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("Product added successfully!");
            con.commit();
        }
        ps.close();
    }

    // READ
    private static void viewProducts(Connection con) throws SQLException {
        String query = "SELECT * FROM product";
        Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);

        System.out.println("\nID\tName\t\tPrice");
        System.out.println("---------------------------------");
        while (rs.next()) {
            System.out.printf("%d\t%s\t\t%.2f\n",
                    rs.getInt("id"), rs.getString("name"), rs.getDouble("price"));
        }
        rs.close();
        st.close();
    }

    // UPDATE
    private static void updateProduct(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Product ID to update: ");
        int id = sc.nextInt();
        System.out.print("Enter new price: ");
        double price = sc.nextDouble();

        String query = "UPDATE product SET price=? WHERE id=?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setDouble(1, price);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("Product updated successfully!");
            con.commit();
        } else {
            System.out.println("Product not found!");
        }
        ps.close();
    }

    // DELETE
    private static void deleteProduct(Connection con, Scanner sc) throws SQLException {
        System.out.print("Enter Product ID to delete: ");
        int id = sc.nextInt();

        String query = "DELETE FROM product WHERE id=?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();
        if (rows > 0) {
            System.out.println("Product deleted successfully!");
            con.commit();
        } else {
            System.out.println("Product not found!");
        }
        ps.close();
    }
}
