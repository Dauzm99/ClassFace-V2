package com.fratt.db;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class DatabaseManager {
    private final String url;
    private Connection conn;

    public DatabaseManager(String dbPath) throws SQLException {
        url = "jdbc:sqlite:" + dbPath;
        connect();
        createTables();
    }

    private void connect() throws SQLException {
        conn = DriverManager.getConnection(url);
    }

    private void createTables() throws SQLException {
        String s1 = "CREATE TABLE IF NOT EXISTS students (id INTEGER PRIMARY KEY AUTOINCREMENT, roll TEXT UNIQUE, name TEXT, email TEXT, notes TEXT);";
        String s2 = "CREATE TABLE IF NOT EXISTS attendance (id INTEGER PRIMARY KEY AUTOINCREMENT, student_id INTEGER, date TEXT, time TEXT, status TEXT, FOREIGN KEY(student_id) REFERENCES students(id));";
        try (Statement st = conn.createStatement()) {
            st.execute(s1);
            st.execute(s2);
        }
    }

    public int addStudent(String roll, String name, String email) throws SQLException {
        String sql = "INSERT OR IGNORE INTO students(roll,name,email) VALUES(?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, roll);
            ps.setString(2, name);
            ps.setString(3, email);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        // if already exists, fetch id
        String q = "SELECT id FROM students WHERE roll = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        return -1;
    }

    public void addAttendance(int studentId, LocalDate date, LocalTime time, String status) throws SQLException {
        String sql = "INSERT INTO attendance(student_id, date, time, status) VALUES(?,?,?,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setString(2, date.toString());
            ps.setString(3, time.toString());
            ps.setString(4, status);
            ps.executeUpdate();
        }
    }

    public List<String> getAttendanceForDate(LocalDate date) throws SQLException {
        String sql = "SELECT s.roll, s.name, a.time, a.status FROM attendance a JOIN students s ON a.student_id = s.id WHERE a.date = ?";
        List<String> out = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, date.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(String.format("%s - %s - %s - %s", rs.getString("roll"), rs.getString("name"), rs.getString("time"), rs.getString("status")));
                }
            }
        }
        return out;
    }

    public int getStudentIdByRoll(String roll) throws SQLException {
        String q = "SELECT id FROM students WHERE roll = ?";
        try (PreparedStatement ps = conn.prepareStatement(q)) {
            ps.setString(1, roll);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt("id");
            }
        }
        return -1;
    }
}