package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.UtilisateurDAO;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.DAOFactory;
import com.ecole.scolarweb.util.PasswordUtil;
import com.ecole.scolarweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final String VUE_LOGIN = "/WEB-INF/views/login.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (WebUtil.getUtilisateurConnecte(req) != null) {
            resp.sendRedirect(req.getContextPath() + "/etudiants");
            return;
        }
        WebUtil.transfererFlash(req);
        req.getRequestDispatcher(VUE_LOGIN).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String login = req.getParameter("login") == null ? "" : req.getParameter("login").trim();
        String motDePasse = req.getParameter("motDePasse") == null ? "" : req.getParameter("motDePasse");

        Map<String, String> erreurs = new HashMap<>();
        if (login.isEmpty()) {
            erreurs.put("login", "L'identifiant est obligatoire.");
        }
        if (motDePasse.isEmpty()) {
            erreurs.put("motDePasse", "Le mot de passe est obligatoire.");
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.setAttribute("loginSaisi", login);
            req.getRequestDispatcher(VUE_LOGIN).forward(req, resp);
            return;
        }

        UtilisateurDAO utilisateurDAO = DAOFactory.getUtilisateurDAO();
        Optional<Utilisateur> optUser = utilisateurDAO.findByLogin(login);
        String hash = PasswordUtil.sha256(motDePasse);

        if (optUser.isEmpty() || !hash.equalsIgnoreCase(optUser.get().getMotDePasse())) {
            req.setAttribute("erreurGlobale", "Identifiant ou mot de passe incorrect.");
            req.setAttribute("loginSaisi", login);
            req.getRequestDispatcher(VUE_LOGIN).forward(req, resp);
            return;
        }

        HttpSession ancienneSession = req.getSession(false);
        String urlDemandee = null;
        if (ancienneSession != null) {
            urlDemandee = (String) ancienneSession.getAttribute("urlDemandee");
            ancienneSession.invalidate();
        }

        HttpSession nouvelleSession = req.getSession(true);
        nouvelleSession.setAttribute("utilisateur", optUser.get());

        if (urlDemandee != null && urlDemandee.startsWith(req.getContextPath() + "/")
                && !urlDemandee.endsWith("/login")) {
            resp.sendRedirect(urlDemandee);
        } else {
            resp.sendRedirect(req.getContextPath() + "/etudiants");
        }
    }
}
