package com.fratt.attendance;

import com.fratt.db.DatabaseManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AttendanceManager {
    private final DatabaseManager dbManager;

    public AttendanceManager(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }

    /**
     * Create attendance record for a student
     */
    public void createAttendanceRecord(int studentId, LocalDate date, LocalTime time, String status) throws SQLException {
        dbManager.addAttendance(studentId, date, time, status);
    }

    /**
     * Generate attendance list as text for a specific date
     */
    public String generateAttendanceListText(LocalDate date) throws SQLException {
        List<String> attendanceRecords = dbManager.getAttendanceForDate(date);
        StringBuilder sb = new StringBuilder();
        sb.append("Attendance Report for ").append(date).append("\n");
        sb.append("=".repeat(50)).append("\n\n");
        
        if (attendanceRecords.isEmpty()) {
            sb.append("No attendance records found for this date.\n");
        } else {
            sb.append("Roll\tName\t\tTime\t\tStatus\n");
            sb.append("-".repeat(50)).append("\n");
            
            for (String record : attendanceRecords) {
                String[] parts = record.split(" - ");
                if (parts.length >= 4) {
                    sb.append(String.format("%s\t%s\t\t%s\t\t%s\n", 
                        parts[0], parts[1], parts[2], parts[3]));
                }
            }
        }
        
        return sb.toString();
    }

    /**
     * Generate attendance list as CSV for a specific date
     */
    public String generateAttendanceListCSV(LocalDate date) throws SQLException {
        List<String> attendanceRecords = dbManager.getAttendanceForDate(date);
        StringBuilder sb = new StringBuilder();
        sb.append("Roll,Name,Time,Status\n");
        
        for (String record : attendanceRecords) {
            String[] parts = record.split(" - ");
            if (parts.length >= 4) {
                sb.append(String.format("%s,%s,%s,%s\n", 
                    parts[0], parts[1], parts[2], parts[3]));
            }
        }
        
        return sb.toString();
    }

    /**
     * Get attendance statistics for a date
     */
    public AttendanceStats getAttendanceStats(LocalDate date) throws SQLException {
        List<String> attendanceRecords = dbManager.getAttendanceForDate(date);
        int totalPresent = 0;
        int totalAbsent = 0;
        
        for (String record : attendanceRecords) {
            if (record.contains("PRESENT")) {
                totalPresent++;
            } else if (record.contains("ABSENT")) {
                totalAbsent++;
            }
        }
        
        int totalStudents = totalPresent + totalAbsent;
        double attendanceRate = totalStudents > 0 ? (double) totalPresent / totalStudents * 100 : 0;
        
        return new AttendanceStats(totalStudents, totalPresent, totalAbsent, attendanceRate);
    }

    /**
     * Inner class to hold attendance statistics
     */
    public static class AttendanceStats {
        private final int totalStudents;
        private final int present;
        private final int absent;
        private final double attendanceRate;

        public AttendanceStats(int totalStudents, int present, int absent, double attendanceRate) {
            this.totalStudents = totalStudents;
            this.present = present;
            this.absent = absent;
            this.attendanceRate = attendanceRate;
        }

        public int getTotalStudents() { return totalStudents; }
        public int getPresent() { return present; }
        public int getAbsent() { return absent; }
        public double getAttendanceRate() { return attendanceRate; }

        @Override
        public String toString() {
            return String.format("Total: %d, Present: %d, Absent: %d, Rate: %.1f%%", 
                totalStudents, present, absent, attendanceRate);
        }
    }
}
