
package com.spas.crss.service;

import com.spas.crss.dao.ScheduleDAO;
import com.spas.crss.model.Schedule;
import com.spas.crss.model.UserAccount;
import com.spas.crss.security.AccessControl;
import com.spas.crss.security.Permission;

import java.util.List;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

public class ScheduleService {

    private final ScheduleDAO scheduleDAO = new ScheduleDAO();

    public boolean addSchedule(UserAccount user, Schedule schedule) {
        checkPermission(user, Permission.MANAGE_SCHEDULES);
        validateSchedule(schedule);
        return scheduleDAO.addSchedule(schedule);
    }

    public List<Schedule> getAllSchedules(UserAccount user) {
        checkPermission(user, Permission.MANAGE_SCHEDULES);
        return scheduleDAO.getAllSchedules();
    }

    public Schedule getScheduleById(UserAccount user, int id) {
        checkPermission(user, Permission.MANAGE_SCHEDULES);
        return scheduleDAO.getScheduleById(id);
    }

    public List<Schedule> getStudentTimetable(UserAccount user) {
        checkPermission(user, Permission.VIEW_OWN_TIMETABLE);

        if (user.getStudentId() == null || user.getStudentId().isBlank()) {
            throw new IllegalArgumentException("Student ID is missing.");
        }

        return scheduleDAO.getSchedulesByStudent(user.getStudentId());
    }

    public List<Schedule> getLecturerTimetable(UserAccount user) {
        checkPermission(user, Permission.VIEW_TEACHING_TIMETABLE);

        if (user.getLecturerId() == null || user.getLecturerId().isBlank()) {
            throw new IllegalArgumentException("Lecturer ID is missing.");
        }

        return scheduleDAO.getSchedulesByLecturer(user.getLecturerId());
    }

    public boolean updateSchedule(UserAccount user, Schedule schedule) {
        checkPermission(user, Permission.MANAGE_SCHEDULES);
        validateSchedule(schedule);
        return scheduleDAO.updateSchedule(schedule);
    }

    public boolean deleteSchedule(UserAccount user, int id) {
        checkPermission(user, Permission.MANAGE_SCHEDULES);
        return scheduleDAO.deleteSchedule(id);
    }

    private void validateSchedule(Schedule schedule) {

        if (schedule == null) {
            throw new IllegalArgumentException("Schedule is required.");
        }

        if (schedule.getAssignmentId() <= 0 || schedule.getVenueId() <= 0) {
            throw new IllegalArgumentException(
                    "Valid assignment and venue IDs are required."
            );
        }

        if (schedule.getDayOfWeek() == null ||
                schedule.getDayOfWeek().isBlank()) {
            throw new IllegalArgumentException("Day of week is required.");
        }

        if (schedule.getStartTime() == null ||
                schedule.getEndTime() == null ||
                schedule.getStartTime().isBlank() ||
                schedule.getEndTime().isBlank()) {
            throw new IllegalArgumentException("Schedule times are required.");
        }

        try {
            LocalTime start = LocalTime.parse(schedule.getStartTime());
            LocalTime end = LocalTime.parse(schedule.getEndTime());

            if (!end.isAfter(start)) {
                throw new IllegalArgumentException(
                        "End time must be after start time."
                );
            }

        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(
                    "Invalid time format. Use HH:mm, for example 08:30."
            );
        }
    }

    private void checkPermission(UserAccount user, Permission permission) {

        if (user == null || !AccessControl.hasPermission(user, permission)) {
            throw new SecurityException(
                    "You are not authorized to perform this operation."
            );
        }
    }
}