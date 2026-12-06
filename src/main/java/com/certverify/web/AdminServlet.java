package com.certverify.web;

import com.certverify.dao.Repo;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res) throws ServletException, IOException {
        req.setAttribute("institutions", Repo.listInstitutions());
        req.setAttribute("logs", Repo.recentLogs());
        req.setAttribute("stats", Repo.stats(null));
        Web.view(req, res, "admin");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
        try { Repo.approve(Integer.parseInt(Web.param(req, "id"))); } catch (NumberFormatException ignored) { }
        res.sendRedirect(req.getContextPath() + "/admin");
    }
}
