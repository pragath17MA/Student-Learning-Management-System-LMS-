package com.lms.dao;

import com.lms.model.Assignment;
import com.lms.util.DBConnection;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import java.util.logging.Level;
import java.util.logging.Logger;

public class AssignmentDAO {
    private static final Logger LOGGER = Logger.getLogger(AssignmentDAO.class.getName());

    public List<Assignment> getAssignmentsByCourse(int courseId) {
        List<Assignment> list = new ArrayList<>();
        String sql = "SELECT * FROM assignments WHERE course_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, courseId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Assignment a = new Assignment();
                    a.setId(rs.getInt("id"));
                    a.setCourseId(rs.getInt("course_id"));
                    a.setTitle(rs.getString("title"));
                    a.setDescription(rs.getString("description"));
                    a.setDueDate(rs.getString("due_date"));
                    list.add(a);
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error retrieving assignments for course ID: " + courseId, e);
        }
        return list;
    }

    public boolean createAssignment(Assignment a) {
        String sql = "INSERT INTO assignments (course_id, title, description, due_date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, a.getCourseId());
            stmt.setString(2, a.getTitle());
            stmt.setString(3, a.getDescription());
            stmt.setString(4, a.getDueDate());
            return stmt.executeUpdate() > 0;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error creating assignment: " + (a != null ? a.getTitle() : "null"), e);
            return false;
        }
    }
}


