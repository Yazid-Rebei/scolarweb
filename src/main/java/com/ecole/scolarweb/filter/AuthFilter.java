package com.ecole.scolarweb.filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Set;

public class AuthFilter implements Filter {

    private static final Set<String> CHEMINS_PUBLICS = Set.of("/login");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;

        String chemin = req.getServletPath();
        boolean ressourcePublique = CHEMINS_PUBLICS.contains(chemin)
                || chemin.startsWith("/css/")
                || "/favicon.ico".equals(chemin);

        HttpSession session = req.getSession(false);
        boolean connecte = session != null && session.getAttribute("utilisateur") != null;

        if (ressourcePublique || connecte) {
            chain.doFilter(request, response);
            return;
        }

        if ("GET".equalsIgnoreCase(req.getMethod()) && !"/logout".equals(chemin)) {
            String url = req.getRequestURI()
                    + (req.getQueryString() == null ? "" : "?" + req.getQueryString());
            req.getSession(true).setAttribute("urlDemandee", url);
        }
        resp.sendRedirect(req.getContextPath() + "/login");
    }
}
