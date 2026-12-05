package com.spas.crss.config;

import com.spas.crss.model.UserAccount;
import com.spas.crss.security.AccessControl;
import com.spas.crss.security.Permission;

public class AccessControlTestRunner {

    public static void main(String[] args) {

        System.out.println("======================================");
        System.out.println("SPAS CRSS ACCESS CONTROL TEST");
        System.out.println("======================================");

        // Create test accounts without using the database
        UserAccount student = new UserAccount(
                "teststudent", "", "STUDENT",
                "ACTIVE", "ST001", null, null
        );

        UserAccount lecturer = new UserAccount(
                "testlecturer", "", "LECTURER",
                "ACTIVE", null, "LEC001", null
        );

        UserAccount cod = new UserAccount(
                "testcod", "", "COD",
                "ACTIVE", null, null, "COD001"
        );

        UserAccount inactiveStudent = new UserAccount(
                "inactiveStudent", "", "STUDENT",
                "INACTIVE", "ST002", null, null
        );

        UserAccount invalidRole = new UserAccount(
                "invalidUser", "", "ADMIN",
                "ACTIVE", null, null, null
        );

        // STUDENT TESTS
        System.out.println("\n---------- STUDENT TESTS ----------");

        testPermission(student,
                Permission.VIEW_AVAILABLE_COURSES,
                true, "Student views available courses");

        testPermission(student,
                Permission.REGISTER_COURSE,
                true, "Student registers for courses");

        testPermission(student,
                Permission.WITHDRAW_COURSE,
                true, "Student withdraws from courses");

        testPermission(student,
                Permission.VIEW_OWN_TIMETABLE,
                true, "Student views own timetable");

        testPermission(student,
                Permission.MANAGE_LECTURERS,
                false, "Student cannot manage lecturers");

        testPermission(student,
                Permission.MANAGE_COURSES,
                false, "Student cannot manage courses");

        // LECTURER TESTS
        System.out.println("\n---------- LECTURER TESTS ----------");

        testPermission(lecturer,
                Permission.VIEW_ASSIGNED_COURSES,
                true, "Lecturer views assigned courses");

        testPermission(lecturer,
                Permission.VIEW_ENROLLED_STUDENTS,
                true, "Lecturer views enrolled students");

        testPermission(lecturer,
                Permission.VIEW_TEACHING_TIMETABLE,
                true, "Lecturer views teaching timetable");

        testPermission(lecturer,
                Permission.MANAGE_STUDENTS,
                false, "Lecturer cannot manage students");

        testPermission(lecturer,
                Permission.REGISTER_COURSE,
                false, "Lecturer cannot register as student");

        // COD TESTS
        System.out.println("\n---------- COD TESTS ----------");

        testPermission(cod,
                Permission.MANAGE_STUDENTS,
                true, "CoD manages students");

        testPermission(cod,
                Permission.MANAGE_LECTURERS,
                true, "CoD manages lecturers");

        testPermission(cod,
                Permission.MANAGE_COURSES,
                true, "CoD manages courses");

        testPermission(cod,
                Permission.MANAGE_SEMESTERS,
                true, "CoD manages semesters");

        testPermission(cod,
                Permission.MANAGE_PREREQUISITES,
                true, "CoD manages prerequisites");

        testPermission(cod,
                Permission.VIEW_ALL_REGISTRATIONS,
                true, "CoD views all registrations");

        testPermission(cod,
                Permission.REGISTER_COURSE,
                false, "CoD cannot use student registration permission");

        testPermission(cod,
                Permission.VIEW_TEACHING_TIMETABLE,
                false, "CoD cannot use lecturer timetable permission");

        // ACCOUNT STATUS AND ROLE TESTS
        System.out.println("\n---------- ACCOUNT SECURITY TESTS ----------");

        testPermission(inactiveStudent,
                Permission.VIEW_AVAILABLE_COURSES,
                false, "Inactive account is denied access");

        testPermission(invalidRole,
                Permission.MANAGE_STUDENTS,
                false, "Invalid role is denied access");

        testPermission(null,
                Permission.MANAGE_STUDENTS,
                false, "Null account is denied access");

        testPermission(student,
                null,
                false, "Null permission is denied access");

        System.out.println("\n======================================");
        System.out.println("ACCESS CONTROL TESTS COMPLETED");
        System.out.println("======================================");
    }

    private static void testPermission(
            UserAccount user,
            Permission permission,
            boolean expected,
            String description) {

        boolean actual = AccessControl.hasPermission(
                user,
                permission
        );

        if (actual == expected) {
            System.out.println("[PASSED] " + description);
        } else {
            System.out.println("[FAILED] " + description);
            System.out.println("Expected: " + expected);
            System.out.println("Actual: " + actual);
        }
    }
}