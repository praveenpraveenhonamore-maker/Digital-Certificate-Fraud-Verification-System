package com.certverify.web;

import com.certverify.model.User;
import java.io.IOException;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/** Role-based access: /institution/* needs INSTITUTION, /admin needs ADMIN. */
@WebFilter(urlPatterns = { "/institution/*", "/admin" })
public class AuthFilter implements Filter {
    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        HttpSession s = req.getSession(false);
        User u = s == null ? null : (User) s.getAttribute("user");
        if (u == null) { res.sendRedirect(req.getContextPath() + "/login"); return; }
        String need = req.getServletPath().equals("/admin") ? "ADMIN" : "INSTITUTION";
        if (!need.equals(u.getRole())) { res.sendError(403); return; }
        chain.doFilter(rq, rs);
    }
}
