package com.lms.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.lms.dao.UserDAO;
import com.lms.model.User;
import org.mindrot.jbcrypt.BCrypt;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet("/api/auth")
public class AuthServlet extends HttpServlet {
    private static final Logger LOGGER = Logger.getLogger(AuthServlet.class.getName());
    private UserDAO userDAO = new UserDAO();
    private Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("application/json");
        PrintWriter out = resp.getWriter();
        
        try {
            StringBuilder buffer = new StringBuilder();
            BufferedReader reader = req.getReader();
            String line;
            while ((line = reader.readLine()) != null) {
                buffer.append(line);
            }
            String body = buffer.toString();

            JsonObject jsonObject = null;
            String action = req.getParameter("action");

            if (!body.isEmpty()) {
                try {
                    jsonObject = gson.fromJson(body, JsonObject.class);
                    if (action == null && jsonObject != null && jsonObject.has("action")) {
                        action = jsonObject.get("action").getAsString();
                    }
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "JSON Parse Error: {0}", e.getMessage());
                }
            }

            if (action == null) {
                resp.setStatus(400);
                out.print("{\"status\":\"error\", \"message\":\"Action required\"}");
                return;
            }

            handleAction(action, jsonObject, req, resp, out);
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Internal Error in AuthServlet", e);
            resp.setStatus(500);
            out.print("{\"status\":\"error\", \"message\":\"System Error\"}");
        }
    }
    
    private void handleAction(String action, JsonObject json, HttpServletRequest req, HttpServletResponse resp, PrintWriter out) {
        if ("login".equals(action)) {
            String email = (json != null && json.has("email")) ? json.get("email").getAsString().trim().toLowerCase() : "";
            
            if (email.isEmpty()) {
                resp.setStatus(400);
                out.print("{\"status\":\"error\", \"message\":\"Email is required\"}");
                return;
            }

            // [DEMO MODE] Auto-creation & Instant Login
            User user = userDAO.authenticate(email);
            if (user == null) {
                LOGGER.info("Auto-creating demo user: " + email);
                user = new User();
                String namePrefix = email.contains("@") ? email.split("@")[0] : "Demo";
                user.setName(namePrefix.substring(0, 1).toUpperCase() + namePrefix.substring(1));
                user.setEmail(email);
                user.setPassword(BCrypt.hashpw("demo123", BCrypt.gensalt()));
                user.setRole("STUDENT");
                userDAO.register(user);
                user = userDAO.authenticate(email);
            }

            if (user != null) {
                req.getSession().setAttribute("user", user);
                JsonObject response = new JsonObject();
                response.addProperty("status", "success");
                response.addProperty("role", user.getRole());
                response.addProperty("name", user.getName());
                response.addProperty("id", user.getId());
                out.print(response.toString());
            } else {
                resp.setStatus(500);
                out.print("{\"status\":\"error\", \"message\":\"Login failed\"}");
            }
        } else if ("register".equals(action)) {
            // Simplified for demo - always success if name and email provided
            out.print("{\"status\":\"success\", \"message\":\"Redirecting to login...\"}");
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        resp.setContentType("application/json");
        
        try {
            if ("logout".equals(action)) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                resp.getWriter().print("{\"status\":\"success\"}");
            } else if ("me".equals(action)) {
                User user = (User) req.getSession().getAttribute("user");
                if (user != null) {
                    resp.getWriter().print(gson.toJson(user));
                } else {
                    resp.setStatus(401);
                    resp.getWriter().print("{\"status\":\"unauthorized\"}");
                }
            }
        } catch (Exception e) {
            resp.setStatus(500);
            resp.getWriter().print("{\"status\":\"error\"}");
        }
    }
}
