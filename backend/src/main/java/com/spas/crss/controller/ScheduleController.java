package com.spas.crss.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.spas.crss.model.Schedule;
import com.spas.crss.model.UserAccount;
import com.spas.crss.service.ScheduleService;

import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

public class ScheduleController extends HttpServlet {

    private final ObjectMapper mapper = new ObjectMapper();
    private final ScheduleService scheduleService = new ScheduleService();

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        UserAccount user = getAuthenticatedUser(request);

        if (user == null) {
            sendResponse(response, 401, false, "Please log in first.");
            return;
        }

        try {
            String path = request.getPathInfo();

            if (path == null || path.equals("/")) {
                mapper.writeValue(
                        response.getWriter(),
                        scheduleService.getAllSchedules(user)
                );

            } else if (path.equals("/student")) {
                mapper.writeValue(
                        response.getWriter(),
                        scheduleService.getStudentTimetable(user)
                );

            } else if (path.equals("/lecturer")) {
                mapper.writeValue(
                        response.getWriter(),
                        scheduleService.getLecturerTimetable(user)
                );

            } else {
                int id = Integer.parseInt(path.substring(1));

                mapper.writeValue(
                        response.getWriter(),
                        scheduleService.getScheduleById(user, id)
                );
            }

        } catch (Exception e) {
            sendResponse(response, 400, false, e.getMessage());
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        UserAccount user = getAuthenticatedUser(request);

        if (user == null) {
            sendResponse(response, 401, false, "Please log in first.");
            return;
        }

        try {
            Schedule schedule = mapper.readValue(
                    request.getInputStream(),
                    Schedule.class
            );

            boolean success = scheduleService.addSchedule(user, schedule);

            sendResponse(
                    response,
                    success ? 201 : 400,
                    success,
                    "Schedule creation processed."
            );

        } catch (Exception e) {
            sendResponse(response, 400, false, e.getMessage());
        }
    }

    @Override
    protected void doPut(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        UserAccount user = getAuthenticatedUser(request);

        if (user == null) {
            sendResponse(response, 401, false, "Please log in first.");
            return;
        }

        try {
            Schedule schedule = mapper.readValue(
                    request.getInputStream(),
                    Schedule.class
            );

            boolean success = scheduleService.updateSchedule(user, schedule);

            sendResponse(
                    response,
                    success ? 200 : 400,
                    success,
                    "Schedule update processed."
            );

        } catch (Exception e) {
            sendResponse(response, 400, false, e.getMessage());
        }
    }

    @Override
    protected void doDelete(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws IOException {

        UserAccount user = getAuthenticatedUser(request);

        if (user == null) {
            sendResponse(response, 401, false, "Please log in first.");
            return;
        }

        try {
            String path = request.getPathInfo();

            if (path == null || path.equals("/")) {
                sendResponse(response, 400, false, "Schedule ID is required.");
                return;
            }

            int id = Integer.parseInt(path.substring(1));

            boolean success = scheduleService.deleteSchedule(user, id);

            sendResponse(
                    response,
                    success ? 200 : 400,
                    success,
                    "Schedule deletion processed."
            );

        } catch (Exception e) {
            sendResponse(response, 400, false, e.getMessage());
        }
    }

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

    private void sendResponse(
            HttpServletResponse response,
            int status,
            boolean success,
            String message
    ) throws IOException {

        response.setStatus(status);

        mapper.writeValue(
                response.getWriter(),
                Map.of(
                        "success", success,
                        "message", message
                )
        );
    }
}