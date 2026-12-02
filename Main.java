
import java.sql.*;
import java.util.Scanner;

public class Main {

    static final String URL = "jdbc:mysql://localhost:3306/library_db";
    static final String USER = "root";
    static final String PASSWORD = "your_password";

    static Scanner sc = new Scanner(System.in);

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void addBook() {
        String sql = "INSERT INTO books VALUES (?, ?, ?, ?, ?)";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Enter Book Name: ");
            String name = sc.nextLine();

            System.out.print("Enter Author Name: ");
            String author = sc.nextLine();

            System.out.print("Enter Category: ");
            String category = sc.nextLine();

            System.out.print("Enter Available Copies: ");
            int copies = Integer.parseInt(sc.nextLine());

            ps.setInt(1, id);
            ps.setString(2, name);
            ps.setString(3, author);
            ps.setString(4, category);
            ps.setInt(5, copies);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Book added successfully!");
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void displayBooks() {
        String sql = "SELECT * FROM books";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                printBook(rs);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void searchById() {
        String sql = "SELECT * FROM books WHERE book_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(sc.nextLine());

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    printBook(rs);
                } else {
                    System.out.println("Book not found!");
                }
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void searchByAuthor() {
        String sql = "SELECT * FROM books WHERE author LIKE ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Author Name: ");
            String author = sc.nextLine();

            ps.setString(1, "%" + author + "%");

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    printBook(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No books found!");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void searchByCategory() {
        String sql = "SELECT * FROM books WHERE category = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Category: ");
            String category = sc.nextLine();

            ps.setString(1, category);

            try (ResultSet rs = ps.executeQuery()) {
                boolean found = false;

                while (rs.next()) {
                    printBook(rs);
                    found = true;
                }

                if (!found) {
                    System.out.println("No books found!");
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void updateCopies() {
        String sql = "UPDATE books SET available_copies = ? WHERE book_id = ?";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            System.out.print("Enter Book ID: ");
            int id = Integer.parseInt(sc.nextLine());

            System.out.print("Enter New Available Copies: ");
            int copies = Integer.parseInt(sc.nextLine());

            ps.setInt(1, copies);
            ps.setInt(2, id);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Copies updated successfully!");
            } else {
                System.out.println("Book not found!");
            }

        } catch (SQLException | NumberFormatException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void displayZeroCopies() {
        String sql = "SELECT * FROM books WHERE available_copies = 0";

        try (Connection con = getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            boolean found = false;

            while (rs.next()) {
                printBook(rs);
                found = true;
            }

            if (!found) {
                System.out.println("No books are out of stock!");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void printBook(ResultSet rs) throws SQLException {
        System.out.println("-----------------------------");
        System.out.println("Book ID: " + rs.getInt("book_id"));
        System.out.println("Book Name: " + rs.getString("book_name"));
        System.out.println("Author: " + rs.getString("author"));
        System.out.println("Category: " + rs.getString("category"));
        System.out.println("Available Copies: " + rs.getInt("available_copies"));
        System.out.println("-----------------------------");
    }

    public static void main(String[] args) {

        while (true) {
            System.out.println("\n===== LIBRARY MANAGEMENT =====");
            System.out.println("1. Add New Book");
            System.out.println("2. Display All Books");
            System.out.println("3. Search Book By ID");
            System.out.println("4. Search Book By Author");
            System.out.println("5. Search Book By Category");
            System.out.println("6. Update Available Copies");
            System.out.println("7. Display Zero Available Copies");
            System.out.println("8. Exit");

            System.out.print("Enter Your Choice: ");

            try {
                int choice = Integer.parseInt(sc.nextLine());

                switch (choice) {
                    case 1:
                        addBook();
                        break;

                    case 2:
                        displayBooks();
                        break;

                    case 3:
                        searchById();
                        break;

                    case 4:
                        searchByAuthor();
                        break;

                    case 5:
                        searchByCategory();
                        break;

                    case 6:
                        updateCopies();
                        break;

                    case 7:
                        displayZeroCopies();
                        break;

                    case 8:
                        System.out.println("Thank You!");
                        sc.close();
                        return;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }
}
