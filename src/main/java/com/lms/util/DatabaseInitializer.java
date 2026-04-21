package com.lms.util;

import com.lms.model.User;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DatabaseInitializer {
    private static final Logger LOGGER = Logger.getLogger(DatabaseInitializer.class.getName());

    public static void initialize() {
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            
            LOGGER.info("Starting database initialization...");
            
            // Execute schema script
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
            LOGGER.info("Schema execution completed.");

            // Seed default data
            ensureDefaultAdmin(conn);
            seedSampleCourses(conn);
            
            LOGGER.info("Database initialization finished successfully.");
            
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "CRITICAL: Error initializing database", e);
        }
    }

    private static void ensureDefaultAdmin(Connection conn) {
        String checkSql = "SELECT ID FROM USERS WHERE EMAIL = ?";
        String insertSql = "INSERT INTO USERS (NAME, EMAIL, PASSWORD, ROLE) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
            checkStmt.setString(1, "admin@lms.com");
            ResultSet rs = checkStmt.executeQuery();
            
            if (!rs.next()) {
                LOGGER.info("Seeding default admin user...");
                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    insertStmt.setString(1, "Admin User");
                    insertStmt.setString(2, "admin@lms.com");
                    insertStmt.setString(3, BCrypt.hashpw("admin123", BCrypt.gensalt()));
                    insertStmt.setString(4, "ADMIN");
                    insertStmt.executeUpdate();
                }
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error ensuring default admin", e);
        }
    }

    private static void seedSampleCourses(Connection conn) {
        String checkSql = "SELECT COUNT(*) FROM COURSES";
        String insertSql = "INSERT INTO COURSES (TITLE, DESCRIPTION, DURATION, INSTRUCTOR_NAME, THUMBNAIL_URL) VALUES (?, ?, ?, ?, ?)";

        try (Statement checkStmt = conn.createStatement();
             ResultSet rs = checkStmt.executeQuery(checkSql)) {
            
            if (rs.next() && rs.getInt(1) == 0) {
                LOGGER.info("Courses table is empty. Starting automatic seeding...");
                
                String[][] courses = {
                    {"Java Programming", "Complete mastery from Core Java to Advanced concepts including Spring.", "45 Days", "James Gosling", "https://images.unsplash.com/photo-1517694712202-14dd9538aa97?w=500"},
                    {"Python for Beginners", "Learn the most versatile programming language for Data Science and AI.", "30 Days", "Guido van Rossum", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=500"},
                    {"Web Development", "Master HTML5, CSS3, and JavaScript to build modern responsive websites.", "60 Days", "Tim Berners-Lee", "https://images.unsplash.com/photo-1498050108023-c5249f4df085?w=500"},
                    {"Data Structures & Algorithms", "Master recursion, dynamic programming, and efficient data handling.", "40 Days", "Donald Knuth", "https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=500"},
                    {"Machine Learning Basics", "Introductory course to regression, classification, and neural networks.", "50 Days", "Andrew Ng", "https://images.unsplash.com/photo-1677442136019-21780ecad995?w=500"}
                };

                try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                    for (String[] course : courses) {
                        insertStmt.setString(1, course[0]);
                        insertStmt.setString(2, course[1]);
                        insertStmt.setString(3, course[2]);
                        insertStmt.setString(4, course[3]);
                        insertStmt.setString(5, course[4]);
                        insertStmt.addBatch();
                    }
                    insertStmt.executeBatch();
                    LOGGER.info("Successfully seeded 5 sample courses.");
                }
            } else {
                LOGGER.info("Courses already exist. Skipping seeding.");
            }
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error seeding sample courses", e);
        }
    }
}
