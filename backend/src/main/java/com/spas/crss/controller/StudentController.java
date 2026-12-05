package com.spas.crss.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.spas.crss.dao.CourseDAO;
import com.spas.crss.model.UserAccount;
import com.spas.crss.security.AccessControl;
import com.spas.crss.security.Permission;
import com.spas.crss.service.RegistrationService;
import com.spas.crss.service.StudentCourseHistoryService;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.Map;

public class StudentController extends HttpServlet {

    private final RegistrationService registrationService =
            new RegistrationService();

    private final StudentCourseHistoryService historyService =
            new StudentCourseHistoryService();

    private final CourseDAO courseDAO = new CourseDAO();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        UserAccount user = getAuthenticatedUser(request, response);

        if (user == null) return;

        String path = request.getPathInfo();

        try {

            if ("/courses".equals(path)) {

                if (!AccessControl.hasPermission(
                        user, Permission.VIEW_AVAILABLE_COURSES)) {

                    sendResponse(response, 403, false,
                            "You are not authorized to view courses.");
                    return;
                }

                objectMapper.writeValue(
                        response.getWriter(),
                        courseDAO.getAllCourses()
                );

            } else if ("/registrations".equals(path)) {

                objectMapper.writeValue(
                        response.getWriter(),
                        registrationService.viewMyRegistrations(user)
                );

            } else if ("/history".equals(path)) {

                objectMapper.writeValue(
                        response.getWriter(),
                        historyService.viewMyHistory(user)
                );

            } else {

                sendResponse(response, 404, false,
                        "Student endpoint not found.");
            }

        } catch (SecurityException e) {

            sendResponse(response, 403, false, e.getMessage());

        } catch (Exception e) {

            sendResponse(response, 500, false,
                    "Unable to process student request.");
            e.printStackTrace();
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        UserAccount user = getAuthenticatedUser(request, response);

        if (user == null) return;

        if (!"/registrations".equals(request.getPathInfo())) {

            sendResponse(response, 404, false,
                    "Student endpoint not found.");
            return;
        }

        try {

            JsonNode body =
                    objectMapper.readTree(request.getInputStream());

            if (body == null || !body.hasNonNull("courseId")
                    || !body.get("courseId").canConvertToInt()) {

                sendResponse(response, 400, false,
                        "A valid courseId is required.");
                return;
            }

            int courseId = body.get("courseId").asInt();

            if (courseId <= 0) {

                sendResponse(response, 400, false,
                        "Invalid course ID.");
                return;
            }

            boolean registered =
                    registrationService.registerCourse(user, courseId);

            if (registered) {

                sendResponse(response, 200, true,
                        "Course registration successful.");

            } else {

                sendResponse(response, 400, false,
                        "Course registration failed. Check eligibility and registration dates.");
            }

        } catch (Exception e) {

            sendResponse(response, 500, false,
                    "Unable to register for course.");
            e.printStackTrace();
        }
    }

    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        UserAccount user = getAuthenticatedUser(request, response);

        if (user == null) return;

        String path = request.getPathInfo();

        if (path == null || !path.matches("/registrations/[0-9]+")) {

            sendResponse(response, 404, false,
                    "Invalid withdrawal endpoint.");
            return;
        }

        try {

            int registrationId =
                    Integer.parseInt(path.substring(
                            "/registrations/".length()));

            boolean withdrawn =
                    registrationService.withdrawCourse(
                            user, registrationId);

            if (withdrawn) {

                sendResponse(response, 200, true,
                        "Course withdrawal successful.");

            } else {

                sendResponse(response, 400, false,
                        "Course withdrawal failed.");
            }

        } catch (Exception e) {

            sendResponse(response, 500, false,
                    "Unable to withdraw from course.");
            e.printStackTrace();
        }
    }

    private UserAccount getAuthenticatedUser(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        HttpSession session = request.getSession(false);

        if (session == null) {

            sendResponse(response, 401, false,
                    "Please log in first.");
            return null;
        }

        Object account =
                session.getAttribute("authenticatedUser");

        if (!(account instanceof UserAccount)) {

            sendResponse(response, 401, false,
                    "Invalid or expired session.");
            return null;
        }

        return (UserAccount) account;
    }

    private void sendResponse(
            HttpServletResponse response,
            int status,
            boolean success,
            String message
    ) throws IOException {

        Map<String, Object> result = new LinkedHashMap<>();

        result.put("success", success);
        result.put("message", message);

        response.setStatus(status);

        objectMapper.writeValue(response.getWriter(), result);
    }
}
