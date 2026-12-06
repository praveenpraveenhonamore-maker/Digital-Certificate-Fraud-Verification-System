package com.certverify.web;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.*;

/** Simple per-IP fixed-window limiter: 20 login POSTs and 60 verify requests per 15 minutes. */
@WebFilter(urlPatterns = { "/login", "/verify" })
public class RateLimitFilter implements Filter {
    private static final long WINDOW = 15 * 60 * 1000L;
    private final Map<String, long[]> hits = new HashMap<>();

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq; HttpServletResponse res = (HttpServletResponse) rs;
        boolean login = req.getServletPath().equals("/login");
        if (login && !"POST".equals(req.getMethod())) { chain.doFilter(rq, rs); return; }
        String key = req.getServletPath() + "|" + req.getRemoteAddr();
        long now = System.currentTimeMillis(); boolean blocked;
        synchronized (hits) {
            long[] h = hits.get(key);
            if (h == null || now - h[0] > WINDOW) { h = new long[] { now, 0 }; hits.put(key, h); }
            blocked = ++h[1] > (login ? 20 : 60);
        }
        if (blocked) { res.setStatus(429); res.setContentType("text/plain"); res.getWriter().write("Too many requests. Try again later."); return; }
        chain.doFilter(rq, rs);
    }
}
