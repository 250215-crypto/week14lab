package org.example;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.sql.*;

public class Main extends Application {

    //    TableView<Author> table = new TableView<>();
    TableView<AuthorBook> table = new TableView<>();

    @Override
    public void start(Stage stage) {

//        TableColumn<Author, Integer> col1 = new TableColumn<>("ID");
//        TableColumn<Author, String> col2 = new TableColumn<>("First Name");
//        TableColumn<Author, String> col3 = new TableColumn<>("Last Name");
//
//        col1.setCellValueFactory(cell ->
//                new javafx.beans.property.SimpleIntegerProperty(
//                        cell.getValue().getAuthorID()).asObject()
//        );
//        col2.setCellValueFactory(cell ->
//                new javafx.beans.property.SimpleStringProperty(
//                        cell.getValue().getFirstName())
//        );
//        col3.setCellValueFactory(cell ->
//                new javafx.beans.property.SimpleStringProperty(
//                        cell.getValue().getLastName())
//        );
//
//        table.getColumns().addAll(col1, col2, col3);
//        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
//        table.setPrefHeight(300);
//
//        TextField first = new TextField();
//        first.setPromptText("First Name");
//
//        TextField last = new TextField();
//        last.setPromptText("Last Name");
//
//        Button add = new Button("Add");
//        Button update = new Button("Update");
//        Button delete = new Button("Delete");
//
//        Runnable loadAuthors = () -> {
//            try (Connection c = DatabaseUtil.getConnection();
//                 Statement st = c.createStatement();
//                 ResultSet rs = st.executeQuery("SELECT * FROM Authors")) {
//
//                ArrayList<Author> list = new ArrayList<>();
//
//                while (rs.next()) {
//                    list.add(new Author(
//                            rs.getInt("AuthorID"),
//                            rs.getString("FirstName"),
//                            rs.getString("LastName")
//                    ));
//                    System.out.println(rs.getString("FirstName"));
//                }
//
//                table.getItems().clear();
//                table.getItems().addAll(list);
//
//            } catch (SQLException e) {
//                System.out.println(e.getMessage());
//            }
//        };
//
//        loadAuthors.run();
//
//        add.setOnAction(e -> {
//            String sql = "INSERT INTO Authors (FirstName, LastName) VALUES (?, ?)";
//
//            try (Connection c = DatabaseUtil.getConnection();
//                 PreparedStatement ps = c.prepareStatement(sql)) {
//
//                ps.setString(1, first.getText());
//                ps.setString(2, last.getText());
//                ps.executeUpdate();
//
//                first.clear();
//                last.clear();
//                loadAuthors.run();
//
//            } catch (SQLException ex) {
//                System.out.println(ex.getMessage());
//            }
//        });
//
//        update.setOnAction(e -> {
//            Author selected = table.getSelectionModel().getSelectedItem();
//            if (selected == null) return;
//
//            String sql = "UPDATE Authors SET FirstName=?, LastName=? WHERE AuthorID=?";
//
//            try (Connection c = DatabaseUtil.getConnection();
//                 PreparedStatement ps = c.prepareStatement(sql)) {
//
//                ps.setString(1, first.getText());
//                ps.setString(2, last.getText());
//                ps.setInt(3, selected.getAuthorID());
//                ps.executeUpdate();
//
//                loadAuthors.run();
//
//            } catch (SQLException ex) {
//                System.out.println(ex.getMessage());
//            }
//        });
//
//        delete.setOnAction(e -> {
//            Author selected = table.getSelectionModel().getSelectedItem();
//            if (selected == null) return;
//
//            String sql = "DELETE FROM Authors WHERE AuthorID=?";
//
//            try (Connection c = DatabaseUtil.getConnection();
//                 PreparedStatement ps = c.prepareStatement(sql)) {
//
//                ps.setInt(1, selected.getAuthorID());
//                ps.executeUpdate();
//
//                loadAuthors.run();
//
//            } catch (SQLException ex) {
//                System.out.println(ex.getMessage());
//            }
//        });
//
//        HBox controls = new HBox(10, first, last, add, update, delete);
//        VBox root = new VBox(10, table, controls);
//        root.setStyle("-fx-padding: 15;");
//
//        Scene scene = new Scene(root, 550, 400);
//        stage.setScene(scene);
//        stage.setTitle("Authors Manager");
//        stage.show();

        //problem 3
        TableColumn<AuthorBook, String> c1 = new TableColumn<>("First Name");
        c1.setCellValueFactory(new PropertyValueFactory<>("firstName"));

        TableColumn<AuthorBook, String> c2 = new TableColumn<>("Last Name");
        c2.setCellValueFactory(new PropertyValueFactory<>("lastName"));

        TableColumn<AuthorBook, String> c3 = new TableColumn<>("ISBN");
        c3.setCellValueFactory(new PropertyValueFactory<>("isbn"));

        TableColumn<AuthorBook, String> c4 = new TableColumn<>("Title");
        c4.setCellValueFactory(new PropertyValueFactory<>("title"));
        c4.setPrefWidth(230);

        table.getColumns().addAll(c1, c2, c3, c4);

        TextField search = new TextField();
        search.setPromptText("Last-name prefix");

        Button btn = new Button("Search");

        Runnable loadAll = () -> loadData("%");

        btn.setOnAction(e -> {
            String prefix = search.getText().trim();
            if (prefix.isEmpty()) loadData("%");
            else loadData(prefix + "%");
        });

        VBox root = new VBox(10, search, btn, table);
        root.setStyle("-fx-padding: 15;");

        loadAll.run();

        Scene scene = new Scene(root, 640, 400);
        stage.setScene(scene);
        stage.setTitle("Titles Browser");
        stage.show();
    }

    // actual DB logic
    void loadData(String pattern) {
        String sql = """
            SELECT a.FirstName, a.LastName, t.ISBN, t.Title
            FROM Authors a
            INNER JOIN AuthorISBN ai ON a.AuthorID = ai.AuthorID
            INNER JOIN Titles t ON ai.ISBN = t.ISBN
            WHERE a.LastName LIKE ?
            ORDER BY a.LastName, a.FirstName
        """;

        try (Connection c = DatabaseUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, pattern);

            ResultSet rs = ps.executeQuery();
            ArrayList<AuthorBook> list = new ArrayList<>();

            while (rs.next()) {
                list.add(new AuthorBook(
                        rs.getString("FirstName"),
                        rs.getString("LastName"),
                        rs.getString("ISBN"),
                        rs.getString("Title")
                ));
            }

            table.getItems().clear();
            table.getItems().addAll(list);

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void main(String[] args) {

        //problem 1
//        String sql = "SELECT * FROM Authors";
//
//        try (Connection c = DatabaseUtil.getConnection();
//             Statement st = c.createStatement();
//             ResultSet rs = st.executeQuery(sql)) {
//
//            System.out.println("All authors:");
//
//            while (rs.next()) {
//                System.out.println("ID: " + rs.getInt("AuthorID") + " | "
//                        + rs.getString("FirstName") + " "
//                        + rs.getString("LastName"));
//            }
//
//        } catch (SQLException e) {
//            System.out.println("Database error: " + e.getMessage());
//        }
//
//        Scanner sc = new Scanner(System.in);
//        System.out.print("\nEnter last-name prefix to search: ");
//        String prefix = sc.nextLine();
//
//        String searchSQL = "SELECT * FROM Authors WHERE LastName LIKE ?";
//
//        try (Connection c = DatabaseUtil.getConnection();
//             PreparedStatement ps = c.prepareStatement(searchSQL)) {
//
//            ps.setString(1, prefix + "%");
//
//            ResultSet rs = ps.executeQuery();
//            boolean found = false;
//
//            while (rs.next()) {
//                found = true;
//                System.out.println("ID: " + rs.getInt("AuthorID") + " | "
//                        + rs.getString("FirstName") + " "
//                        + rs.getString("LastName"));
//            }
//            if (!found) {
//                System.out.println("No results found.");
//            }
//        } catch (SQLException e) {
//            System.out.println("Database error: " + e.getMessage());
//        }

        launch();
    }
}

class AuthorBook {
    private String firstName, lastName, isbn, title;

    public AuthorBook(String fn, String ln, String i, String t) {
        firstName = fn;
        lastName = ln;
        isbn = i;
        title = t;
    }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getIsbn() { return isbn; }
    public String getTitle() { return title; }
}

class Author {
    private int authorID;
    private String firstName;
    private String lastName;

    public Author(int id, String fn, String ln) {
        authorID = id;
        firstName = fn;
        lastName = ln;
    }
    public int getAuthorID() { return authorID; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
}

