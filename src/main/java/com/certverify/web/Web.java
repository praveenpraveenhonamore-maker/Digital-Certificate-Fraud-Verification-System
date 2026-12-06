package com.certverify.web;

import com.certverify.util.Config;
import java.io.IOException;
import java.io.InputStream;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.Part;

final class Web {
    private Web() {}
    static String param(HttpServletRequest r, String n) { String v = r.getParameter(n); return v == null ? "" : v.trim(); }
    static void view(HttpServletRequest rq, HttpServletResponse rs, String jsp) throws ServletException, IOException {
        rq.getRequestDispatcher("/WEB-INF/views/" + jsp + ".jsp").forward(rq, rs);
    }
    static byte[] read(Part p) throws IOException { try (InputStream in = p.getInputStream()) { return in.readAllBytes(); } }
    static String baseUrl(HttpServletRequest r) {
        String cfg = Config.get("PUBLIC_BASE_URL", null);
        if (cfg != null) return cfg.replaceAll("/+$", "");
        int p = r.getServerPort();
        boolean dflt = (p == 80 && "http".equals(r.getScheme())) || (p == 443 && "https".equals(r.getScheme()));
        return r.getScheme() + "://" + r.getServerName() + (dflt ? "" : ":" + p) + r.getContextPath();
    }
}
