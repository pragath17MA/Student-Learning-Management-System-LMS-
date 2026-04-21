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
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/api/courses")
public class CourseServlet extends HttpServlet {
    private CourseDAO courseDAO = new CourseDAO();
    private Gson gson = new Gson();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        List<Course> courses = courseDAO.getAllCourses();
        resp.getWriter().print(gson.toJson(courses));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();
        User user = (User) req.getSession().getAttribute("user");
        
        if (user == null || !"ADMIN".equals(user.getRole())) {
            resp.setStatus(403);
            out.print("{\"status\":\"error\", \"message\":\"Unauthorized: Admin access required\"}");
            return;
        }

        try {
            BufferedReader reader = req.getReader();
            JsonObject json = gson.fromJson(reader, JsonObject.class);
            
            if (json == null) {
                resp.setStatus(400);
                out.print("{\"status\":\"error\", \"message\":\"Empty request body\"}");
                return;
            }

            String action = json.has("action") ? json.get("action").getAsString() : "create";
            
            if ("create".equals(action)) {
                if (!json.has("title") || !json.has("description") || !json.has("instructorName")) {
                    resp.setStatus(400);
                    out.print("{\"status\":\"error\", \"message\":\"Required fields missing\"}");
                    return;
                }

                Course c = new Course();
                c.setTitle(json.get("title").getAsString());
                c.setDescription(json.get("description").getAsString());
                c.setInstructorName(json.get("instructorName").getAsString());
                c.setThumbnailUrl(json.has("thumbnailUrl") ? json.get("thumbnailUrl").getAsString() : "");
                
                if (courseDAO.addCourse(c)) {
                    out.print("{\"status\":\"success\"}");
                } else {
                    resp.setStatus(500);
                    out.print("{\"status\":\"error\", \"message\":\"Database error during creation\"}");
                }
            } else if ("delete".equals(action)) {
                if (!json.has("id")) {
                    resp.setStatus(400);
                    out.print("{\"status\":\"error\", \"message\":\"Course ID required for deletion\"}");
                    return;
                }
                int id = json.get("id").getAsInt();
                if (courseDAO.deleteCourse(id)) {
                    out.print("{\"status\":\"success\"}");
                } else {
                    resp.setStatus(500);
                    out.print("{\"status\":\"error\", \"message\":\"Failed to delete course\"}");
                }
            }
        } catch (Exception e) {
            resp.setStatus(500);
            out.print("{\"status\":\"error\", \"message\":\"Server error: " + e.getMessage() + "\"}");
        }
    }

}
