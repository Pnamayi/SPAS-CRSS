package com.spas.crss.controller;

import com.fasterxml.jackson.databind.ObjectMapper;

import com.spas.crss.dao.StudentDAO;
import com.spas.crss.dao.LecturerDAO;
import com.spas.crss.dao.CourseDAO;
import com.spas.crss.dao.AcademicSemesterDAO;

import com.spas.crss.model.UserAccount;
import com.spas.crss.model.Student;
import com.spas.crss.model.Lecturer;
import com.spas.crss.model.Course;
import com.spas.crss.model.AcademicSemester;

import com.spas.crss.security.AccessControl;
import com.spas.crss.security.Permission;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.ServletException;

import java.io.IOException;
import java.util.Map;

public class CodController extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();

    private final StudentDAO studentDAO = new StudentDAO();
    private final LecturerDAO lecturerDAO = new LecturerDAO();
    private final CourseDAO courseDAO = new CourseDAO();
    private final AcademicSemesterDAO semesterDAO =
            new AcademicSemesterDAO();

    // GET REQUESTS
    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        processRequest(request, response, "GET");
    }

    // POST REQUESTS
    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        processRequest(request, response, "POST");
    }

    // PUT REQUESTS
    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        processRequest(request, response, "PUT");
    }

    // DELETE REQUESTS
    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        processRequest(request, response, "DELETE");
    }

    private void processRequest(
            HttpServletRequest request,
            HttpServletResponse response,
            String method
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        try {

            UserAccount user = getAuthenticatedUser(request);

            if (user == null) {
                sendError(response, 401, "Please log in first.");
                return;
            }

            String path = request.getPathInfo();

            if (path == null) {
                sendError(response, 404, "Endpoint not found.");
                return;
            }

            String[] parts = path.split("/");

            if (parts.length < 2) {
                sendError(response, 404, "Endpoint not found.");
                return;
            }

            String resource = parts[1];

            switch (resource) {

                case "students":
                    handleStudents(user, request, response, method, parts);
                    break;

                case "lecturers":
                    handleLecturers(user, request, response, method, parts);
                    break;

                case "courses":
                    handleCourses(user, request, response, method, parts);
                    break;

                case "semesters":
                    handleSemesters(user, request, response, method, parts);
                    break;

                default:
                    sendError(response, 404, "Unknown endpoint.");
            }

        } catch (SecurityException e) {

            sendError(response, 403, e.getMessage());

        } catch (IllegalArgumentException e) {

            sendError(response, 400, e.getMessage());

        } catch (Exception e) {

            e.printStackTrace();
            sendError(response, 500, "An internal server error occurred.");
        }
    }

    // STUDENT MANAGEMENT
    private void handleStudents(
            UserAccount user,
            HttpServletRequest request,
            HttpServletResponse response,
            String method,
            String[] parts
    ) throws Exception {

        requirePermission(user, Permission.MANAGE_STUDENTS);

        if (method.equals("GET")) {

            if (parts.length == 2) {
                mapper.writeValue(
                        response.getWriter(),
                        studentDAO.getAllStudents()
                );
            } else {
                mapper.writeValue(
                        response.getWriter(),
                        studentDAO.getStudentById(parts[2])
                );
            }

        } else if (method.equals("POST")) {

            Student student =
                    mapper.readValue(request.getInputStream(), Student.class);

            boolean success = studentDAO.addStudent(student);

            sendResult(response, success, "Student added.");

        } else if (method.equals("PUT")) {

            Student student =
                    mapper.readValue(request.getInputStream(), Student.class);

            boolean success = studentDAO.updateStudent(student);

            sendResult(response, success, "Student updated.");

        } else if (method.equals("DELETE")) {

            requireId(parts);

            boolean success = studentDAO.deleteStudent(parts[2]);

            sendResult(response, success, "Student deleted.");

        } else {

            sendError(response, 405, "Method not allowed.");
        }
    }

    // LECTURER MANAGEMENT
    private void handleLecturers(
            UserAccount user,
            HttpServletRequest request,
            HttpServletResponse response,
            String method,
            String[] parts
    ) throws Exception {

        requirePermission(user, Permission.MANAGE_LECTURERS);

        if (method.equals("GET")) {

            if (parts.length == 2) {
                mapper.writeValue(
                        response.getWriter(),
                        lecturerDAO.getAllLecturers()
                );
            } else {
                mapper.writeValue(
                        response.getWriter(),
                        lecturerDAO.getLecturerById(parts[2])
                );
            }

        } else if (method.equals("POST")) {

            Lecturer lecturer =
                    mapper.readValue(request.getInputStream(), Lecturer.class);

            boolean success = lecturerDAO.addLecturer(lecturer);

            sendResult(response, success, "Lecturer added.");

        } else if (method.equals("PUT")) {

            Lecturer lecturer =
                    mapper.readValue(request.getInputStream(), Lecturer.class);

            boolean success = lecturerDAO.updateLecturer(lecturer);

            sendResult(response, success, "Lecturer updated.");

        } else if (method.equals("DELETE")) {

            requireId(parts);

            boolean success = lecturerDAO.deleteLecturer(parts[2]);

            sendResult(response, success, "Lecturer deleted.");

        } else {

            sendError(response, 405, "Method not allowed.");
        }
    }

    // COURSE MANAGEMENT
    private void handleCourses(
            UserAccount user,
            HttpServletRequest request,
            HttpServletResponse response,
            String method,
            String[] parts
    ) throws Exception {

        requirePermission(user, Permission.MANAGE_COURSES);

        if (method.equals("GET")) {

            if (parts.length == 2) {
                mapper.writeValue(
                        response.getWriter(),
                        courseDAO.getAllCourses()
                );
            } else {
                mapper.writeValue(
                        response.getWriter(),
                        courseDAO.getCourseById(Integer.parseInt(parts[2]))
                );
            }

        } else if (method.equals("POST")) {

            Course course =
                    mapper.readValue(request.getInputStream(), Course.class);

            boolean success = courseDAO.addCourse(course);

            sendResult(response, success, "Course added.");

        } else if (method.equals("PUT")) {

            Course course =
                    mapper.readValue(request.getInputStream(), Course.class);

            boolean success = courseDAO.updateCourse(course);

            sendResult(response, success, "Course updated.");

        } else if (method.equals("DELETE")) {

            requireId(parts);

            boolean success =
                    courseDAO.deleteCourse(Integer.parseInt(parts[2]));

            sendResult(response, success, "Course deleted.");

        } else {

            sendError(response, 405, "Method not allowed.");
        }
    }

    // SEMESTER MANAGEMENT
    private void handleSemesters(
            UserAccount user,
            HttpServletRequest request,
            HttpServletResponse response,
            String method,
            String[] parts
    ) throws Exception {

        requirePermission(user, Permission.MANAGE_SEMESTERS);

        if (method.equals("GET")) {

            if (parts.length == 2) {
                mapper.writeValue(
                        response.getWriter(),
                        semesterDAO.getAllSemester()
                );
            } else if (parts[2].equals("active")) {
                mapper.writeValue(
                        response.getWriter(),
                        semesterDAO.getActiveSemester()
                );
            } else {
                sendError(response, 404, "Semester endpoint not found.");
            }

        } else if (method.equals("POST")) {

            AcademicSemester semester =
                    mapper.readValue(
                            request.getInputStream(),
                            AcademicSemester.class
                    );

            int semesterId = semesterDAO.addSemester(semester);

            sendResult(
                    response,
                    semesterId > 0,
                    "Semester creation processed."
            );

        } else if (method.equals("PUT")) {

            if (parts.length == 3 && parts[2].equals("activate")) {

                int semesterId = Integer.parseInt(
                        request.getParameter("semesterId")
                );

                boolean success =
                        semesterDAO.activateSemester(semesterId);

                sendResult(response, success, "Semester activation processed.");

            } else {

                AcademicSemester semester =
                        mapper.readValue(
                                request.getInputStream(),
                                AcademicSemester.class
                        );

                boolean success = semesterDAO.updateSemester(semester);

                sendResult(response, success, "Semester updated.");
            }

        } else if (method.equals("DELETE")) {

            requireId(parts);

            boolean success =
                    semesterDAO.deleteSemester(Integer.parseInt(parts[2]));

            sendResult(response, success, "Semester deleted.");

        } else {

            sendError(response, 405, "Method not allowed.");
        }
    }

    // AUTHENTICATION
    private UserAccount getAuthenticatedUser(
            HttpServletRequest request
    ) {

        HttpSession session = request.getSession(false);

        if (session == null) {
            return null;
        }

        Object account = session.getAttribute("authenticatedUser");

        if (!(account instanceof UserAccount)) {
            return null;
        }

        return (UserAccount) account;
    }

    // PERMISSION CHECK
    private void requirePermission(
            UserAccount user,
            Permission permission
    ) {

        if (!AccessControl.hasPermission(user, permission)) {

            throw new SecurityException(
                    "You are not authorized to perform this operation."
            );
        }
    }

    // VALIDATE RESOURCE ID
    private void requireId(String[] parts) {

        if (parts.length < 3 || parts[2].isBlank()) {
            throw new IllegalArgumentException("A resource ID is required.");
        }
    }

    // SUCCESS RESPONSE
    private void sendResult(
            HttpServletResponse response,
            boolean success,
            String message
    ) throws IOException {

        response.setStatus(success ? 200 : 400);

        mapper.writeValue(
                response.getWriter(),
                Map.of(
                        "success", success,
                        "message", message
                )
        );
    }

    // ERROR RESPONSE
    private void sendError(
            HttpServletResponse response,
            int status,
            String message
    ) throws IOException {

        response.setStatus(status);

        mapper.writeValue(
                response.getWriter(),
                Map.of(
                        "success", false,
                        "message", message
                )
        );
    }
}