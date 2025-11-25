package com.CrudOperations;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class JdbcCrudExample {

    static final String URL = "jdbc:mysql://localhost:3306/WeIntern";
    static final String USER = "root";
    static final String PASSWORD = "root";

    public static void main(String[] args) {

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Connected Successfully!\n");

            // CREATE
            insertUser(conn, "John", "nag@gmail.com");
            insertUser(conn, "Kiran", "kiran@gmail.com");
            insertUser(conn, "Mahesh", "mahesh@gmail.com");

            // READ (★ UPDATED → TABLE FORMAT)
            readUsers(conn);

            // UPDATE
            updateUser(conn, 3, "Nag Updated");

            // ★ UPDATED → READ AFTER UPDATE
            System.out.println("Remaining Users After Update:");
            readUsers(conn);

            // DELETE
            deleteUser(conn, 5);

            // ★ UPDATED → READ AFTER DELETE
            System.out.println("Remaining Users After Delete:");
            readUsers(conn);

            conn.close();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // CREATE
    static void insertUser(Connection conn, String name, String email) throws Exception {
        String sql = "INSERT INTO users(name, email) VALUES(?, ?)";
        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, name);
        ps.setString(2, email);

        int rows = ps.executeUpdate();
        if (rows > 0) System.out.println("User Inserted Successfully: " + name);
    }

    // READ  ★ ENTIRE METHOD UPDATED FOR TABLE FORMAT
    static void readUsers(Connection conn) throws Exception {
        String sql = "SELECT * FROM users";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        // -------- TABLE HEADER (UPDATED) --------
        System.out.println("---------------------------------------------------------------");
        System.out.println("| ID  |        NAME        |          EMAIL                   |");
        System.out.println("---------------------------------------------------------------");

        // -------- TABLE ROWS (UPDATED) --------
        while (rs.next()) {
            System.out.printf("| %-3d | %-18s | %-30s |\n",
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("email")
            );
        }

        System.out.println("---------------------------------------------------------------\n");
    }

    // UPDATE (shows before & after)
    static void updateUser(Connection conn, int id, String newName) throws Exception {

        // ★ UPDATED → FETCH OLD NAME
        String oldQuery = "SELECT name FROM users WHERE id=?";
        PreparedStatement oldPs = conn.prepareStatement(oldQuery);
        oldPs.setInt(1, id);
        ResultSet oldRs = oldPs.executeQuery();

        if (!oldRs.next()) {
            System.out.println("Update Failed! User ID Not Found: " + id);
            return;
        }

        String oldName = oldRs.getString("name");

        // UPDATE
        String updateSql = "UPDATE users SET name=? WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(updateSql);
        ps.setString(1, newName);
        ps.setInt(2, id);

        int rows = ps.executeUpdate();

        // ★ UPDATED → SHOW BEFORE & AFTER
        if (rows > 0) {
            System.out.println("User Updated Successfully!");
            System.out.println("Before Update: " + oldName);
            System.out.println("After Update:  " + newName + "\n");
        }
    }

    // DELETE (shows what was deleted)
    static void deleteUser(Connection conn, int id) throws Exception {

        // ★ UPDATED → FETCH OLD USER BEFORE DELETE
        String selectSql = "SELECT name, email FROM users WHERE id=?";
        PreparedStatement selectPs = conn.prepareStatement(selectSql);
        selectPs.setInt(1, id);
        ResultSet rs = selectPs.executeQuery();

        if (!rs.next()) {
            System.out.println("Delete Failed! User Not Found: " + id);
            return;
        }

        String oldName = rs.getString("name");
        String oldEmail = rs.getString("email");

        // DELETE
        String deleteSql = "DELETE FROM users WHERE id=?";
        PreparedStatement ps = conn.prepareStatement(deleteSql);
        ps.setInt(1, id);

        int rows = ps.executeUpdate();

        // ★ UPDATED → SHOW DELETED USER
        if (rows > 0) {
            System.out.println("User Deleted Successfully!");
            System.out.println("Deleted User:");
            System.out.println("Name : " + oldName);
            System.out.println("Email: " + oldEmail + "\n");
        }
    }
}
