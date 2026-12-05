package com.spas.crss.dao;

import com.spas.crss.config.DatabaseConnection;
import com.spas.crss.model.Schedule;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ScheduleDAO {

    // Check whether a venue or lecturer already has a class
    // scheduled at the same time.
    private boolean hasConflict(
            Connection connection,
            Schedule schedule,
            int excludedScheduleId
    ) throws SQLException {

        String sql = """
                SELECT COUNT(*)
                FROM schedule s
                JOIN course_assignment ca
                    ON s.assignment_id = ca.assignment_id
                WHERE s.day_of_week = ?
                AND s.schedule_id <> ?
                AND (
                    (
                        s.venue_id = ?
                        AND s.start_time < ?
                        AND s.end_time > ?
                    )
                    OR
                    (
                        ca.lecturer_id = (
                            SELECT lecturer_id
                            FROM course_assignment
                            WHERE assignment_id = ?
                        )
                        AND s.start_time < ?
                        AND s.end_time > ?
                    )
                )
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, schedule.getDayOfWeek());
            statement.setInt(2, excludedScheduleId);
            statement.setInt(3, schedule.getVenueId());
            statement.setString(4, schedule.getEndTime());
            statement.setString(5, schedule.getStartTime());
            statement.setInt(6, schedule.getAssignmentId());
            statement.setString(7, schedule.getEndTime());
            statement.setString(8, schedule.getStartTime());

            try (ResultSet result = statement.executeQuery()) {
                return result.next() && result.getInt(1) > 0;
            }
        }
    }

    // Create a schedule
    public boolean addSchedule(Schedule schedule) {

        String sql = """
                INSERT INTO schedule
                (assignment_id, venue_id, day_of_week,
                 start_time, end_time)
                VALUES (?, ?, ?, ?, ?)
                """;

        if (schedule.getStartTime().compareTo(
                schedule.getEndTime()) >= 0) {
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (hasConflict(connection, schedule, 0)) {
                System.out.println("Scheduling conflict detected.");
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, schedule.getAssignmentId());
                statement.setInt(2, schedule.getVenueId());
                statement.setString(3, schedule.getDayOfWeek());
                statement.setString(4, schedule.getStartTime());
                statement.setString(5, schedule.getEndTime());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error creating schedule: " + e.getMessage());
            return false;
        }
    }

    // Retrieve all schedules
    public List<Schedule> getAllSchedules() {

        List<Schedule> schedules = new ArrayList<>();

        String sql = "SELECT * FROM schedule ORDER BY day_of_week, start_time";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                schedules.add(extractSchedule(result));
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving schedules: " + e.getMessage());
        }

        return schedules;
    }

    // Retrieve a schedule by ID
    public Schedule getScheduleById(int scheduleId) {

        String sql = """
                SELECT * FROM schedule
                WHERE schedule_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, scheduleId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return extractSchedule(result);
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving schedule: " + e.getMessage());
        }

        return null;
    }

    // Retrieve schedules assigned to a lecturer
    public List<Schedule> getSchedulesByLecturer(String lecturerId) {

        List<Schedule> schedules = new ArrayList<>();

        String sql = """
                SELECT s.*
                FROM schedule s
                JOIN course_assignment ca
                    ON s.assignment_id = ca.assignment_id
                WHERE ca.lecturer_id = ?
                ORDER BY s.day_of_week, s.start_time
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, lecturerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    schedules.add(extractSchedule(result));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving lecturer timetable: "
                    + e.getMessage());
        }

        return schedules;
    }

    // Retrieve schedules for courses actively registered by a student
    public List<Schedule> getSchedulesByStudent(String studentId) {

        List<Schedule> schedules = new ArrayList<>();

        String sql = """
                SELECT DISTINCT s.*
                FROM schedule s
                JOIN course_assignment ca
                    ON s.assignment_id = ca.assignment_id
                JOIN registration r
                    ON r.course_id = ca.course_id
                    AND r.semester_id = ca.semester_id
                WHERE r.student_id = ?
                AND r.registration_status = 'ACTIVE'
                ORDER BY s.day_of_week, s.start_time
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, studentId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    schedules.add(extractSchedule(result));
                }
            }

        } catch (SQLException e) {
            System.out.println("Error retrieving student timetable: "
                    + e.getMessage());
        }

        return schedules;
    }

    // Update a schedule
    public boolean updateSchedule(Schedule schedule) {

        String sql = """
                UPDATE schedule
                SET assignment_id = ?,
                    venue_id = ?,
                    day_of_week = ?,
                    start_time = ?,
                    end_time = ?
                WHERE schedule_id = ?
                """;

        if (schedule.getStartTime().compareTo(
                schedule.getEndTime()) >= 0) {
            return false;
        }

        try (Connection connection = DatabaseConnection.getConnection()) {

            if (hasConflict(
                    connection,
                    schedule,
                    schedule.getScheduleId())) {
                System.out.println("Scheduling conflict detected.");
                return false;
            }

            try (PreparedStatement statement =
                         connection.prepareStatement(sql)) {

                statement.setInt(1, schedule.getAssignmentId());
                statement.setInt(2, schedule.getVenueId());
                statement.setString(3, schedule.getDayOfWeek());
                statement.setString(4, schedule.getStartTime());
                statement.setString(5, schedule.getEndTime());
                statement.setInt(6, schedule.getScheduleId());

                return statement.executeUpdate() > 0;
            }

        } catch (SQLException e) {
            System.out.println("Error updating schedule: " + e.getMessage());
            return false;
        }
    }

    // Delete a schedule
    public boolean deleteSchedule(int scheduleId) {

        String sql = """
                DELETE FROM schedule
                WHERE schedule_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, scheduleId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting schedule: " + e.getMessage());
            return false;
        }
    }

    // Convert database result into Schedule object
    private Schedule extractSchedule(ResultSet result)
            throws SQLException {

        Schedule schedule = new Schedule();

        schedule.setScheduleId(result.getInt("schedule_id"));
        schedule.setAssignmentId(result.getInt("assignment_id"));
        schedule.setVenueId(result.getInt("venue_id"));
        schedule.setDayOfWeek(result.getString("day_of_week"));
        schedule.setStartTime(result.getString("start_time"));
        schedule.setEndTime(result.getString("end_time"));

        return schedule;
    }
}