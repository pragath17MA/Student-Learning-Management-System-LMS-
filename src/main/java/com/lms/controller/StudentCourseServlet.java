package com.lms.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lms.dao.CourseDAO;
import com.lms.model.Course;
import com.lms.model.User;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.util.List;

@WebServlet("/api/student/courses")
public class StudentCourseServlet extends HttpServlet {
    private CourseDAO courseDAO = new CourseDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        try {
            User user = (User) req.getSession().getAttribute("user");
            if (user == null) {
                resp.setStatus(401);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"Unauthorized: Please login\"}");
                return;
            }
            List<Course> courses = courseDAO.getStudentCourses(user.getId());
            resp.getWriter().print(gson.toJson(courses));
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        try {
            User user = (User) req.getSession().getAttribute("user");
            if (user == null) {
                resp.setStatus(401);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"Unauthorized: Please login\"}");
                return;
            }

            BufferedReader reader = req.getReader();
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            
            if (json == null || !json.has("courseId")) {
                resp.setStatus(400);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"courseId required\"}");
                return;
            }
            
            int courseId = json.get("courseId").getAsInt();
            if (courseDAO.enrollStudent(user.getId(), courseId)) {
                resp.getWriter().print("{\"status\":\"success\"}");
            } else {
                resp.setStatus(500);
                resp.getWriter().print("{\"status\":\"error\", \"message\":\"Enrollment failed. Already enrolled?\"}");
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\", \"message\":\"" + e.getMessage() + "\"}");
        }
    }

}
