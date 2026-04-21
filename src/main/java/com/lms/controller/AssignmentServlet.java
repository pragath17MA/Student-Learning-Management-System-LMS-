package com.lms.controller;

import com.google.gson.Gson;
import com.lms.dao.AssignmentDAO;
import com.lms.model.Assignment;
import com.lms.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/assignments")
public class AssignmentServlet extends HttpServlet {
    private AssignmentDAO assignmentDAO = new AssignmentDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        try {
            String courseIdStr = req.getParameter("courseId");
            if (courseIdStr != null) {
                int courseId = Integer.parseInt(courseIdStr);
                List<Assignment> list = assignmentDAO.getAssignmentsByCourse(courseId);
                resp.getWriter().print(gson.toJson(list));
            } else {
                resp.setStatus(400);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"courseId required\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        User user = (User) req.getSession().getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            resp.getWriter().print("{\"status\":\"error\", \"message\":\"Unauthorized: Admin only\"}");
            return;
        }

        try {
            Assignment a = gson.fromJson(req.getReader(), Assignment.class);
            if (a == null || a.getTitle() == null) {
                resp.setStatus(400);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"Invalid assignment data\"}");
                return;
            }

            if (assignmentDAO.createAssignment(a)) {
                resp.getWriter().print("{\"status\":\"success\"}");
            } else {
                resp.setStatus(500);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"Failed to save assignment\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }

}
