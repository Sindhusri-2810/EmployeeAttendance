package com.employee;

import java.io.*;
import java.sql.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

@WebServlet("/EmployeeServlet")
public class EmployeeServlet extends HttpServlet {

    Connection con;

    public void init() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/employeeDB",
                "root", // MySQL username
                "root"      // MySQL password
            );
            System.out.println("DB Connected Successfully");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    protected void service(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        res.setContentType("text/html");
        PrintWriter out = res.getWriter();

        String action = req.getParameter("action");

        try {
            if ("register".equals(action)) {
                String name = req.getParameter("name");
                String username = req.getParameter("username");
                String password = req.getParameter("password");

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO employee(name, username, password) VALUES (?,?,?)");

                ps.setString(1, name);
                ps.setString(2, username);
                ps.setString(3, password);

                ps.executeUpdate();

                out.println("<h3>Registration Successful</h3>");
                out.println("<a href='login.html'>Go to Login</a>");

            } else if ("login".equals(action)) {
                String username = req.getParameter("username");
                String password = req.getParameter("password");

                PreparedStatement ps = con.prepareStatement(
                        "SELECT * FROM employee WHERE username=? AND password=?");

                ps.setString(1, username);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    out.println("<h3>Login Successful</h3>");
                } else {
                    out.println("<h3>Invalid Username or Password</h3>");
                }

                out.println("<a href='login.html'>Back to Login</a>");
            } else {
                out.println("Action not recognized");
            }
        } catch (Exception e) {
            e.printStackTrace();
            out.println("Error occurred");
        }
    }

    public void destroy() {
        try {
            if (con != null) con.close();
            System.out.println("DB Closed");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}