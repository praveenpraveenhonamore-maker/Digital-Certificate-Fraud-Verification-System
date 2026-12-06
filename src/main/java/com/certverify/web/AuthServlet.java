package com.certverify.web;

import com.certverify.dao.Repo;
import com.certverify.model.User;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet(urlPatterns = { "/login", "/register", "/logout" })
public class AuthServlet extends HttpServlet {
    private static final String EMAIL = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        switch (req.getServletPath()) {
            case "/logout":
                HttpSession s = req.getSession(false);
                if (s != null) s.invalidate();
                res.sendRedirect(req.getContextPath() + "/");
                break;
            case "/register": Web.view(req, res, "register"); break;
            default: Web.view(req, res, "login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        if (req.getServletPath().equals("/register")) register(req, res); else login(req, res);
    }

    private void login(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String email = Web.param(req, "email").toLowerCase(), pw = req.getParameter("password");
        User u = (email.isEmpty() || pw == null) ? null : Repo.findUserByEmail(email);
        if (u == null || !BCrypt.checkpw(pw, u.getPasswordHash())) { req.setAttribute("error", "Invalid email or password."); Web.view(req, res, "login"); return; }
        if (!u.isApproved()) { req.setAttribute("error", "Your institution has not been approved yet."); Web.view(req, res, "login"); return; }
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate(); // new session on login (prevents session fixation)
        u.setPasswordHash(null);
        req.getSession(true).setAttribute("user", u);
        res.sendRedirect(req.getContextPath() + ("ADMIN".equals(u.getRole()) ? "/admin" : "/institution/dashboard"));
    }

    private void register(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        String name = Web.param(req, "name"), email = Web.param(req, "email").toLowerCase(), pw = req.getParameter("password");
        String err = null;
        if (name.length() < 2 || name.length() > 100) err = "Name must be 2-100 characters.";
        else if (!email.matches(EMAIL) || email.length() > 190) err = "Enter a valid email.";
        else if (pw == null || pw.length() < 8 || pw.length() > 72) err = "Password must be 8-72 characters.";
        else if (Repo.findUserByEmail(email) != null) err = "Email already registered.";
        if (err != null) { req.setAttribute("error", err); Web.view(req, res, "register"); return; }
        // Public registration only creates an UNAPPROVED institution; admins come from the seed.
        Repo.createUser(name, email, BCrypt.hashpw(pw, BCrypt.gensalt(10)), "INSTITUTION", false);
        req.setAttribute("info", "Registered. An admin must approve your institution before you can log in.");
        Web.view(req, res, "login");
    }
}
