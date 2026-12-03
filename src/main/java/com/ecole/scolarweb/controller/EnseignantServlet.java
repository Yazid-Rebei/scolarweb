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

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@WebServlet("/enseignants")
public class EnseignantServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/enseignants/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/enseignants/formulaire.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!WebUtil.verifierAdmin(req, resp)) {
            return;
        }
        UtilisateurDAO utilisateurDAO = DAOFactory.getUtilisateurDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("liste");

        switch (action) {
            case "nouveau" -> {
                req.setAttribute("enseignant", new Utilisateur());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            case "modifier" -> {
                int id = WebUtil.lireInt(req.getParameter("id"), -1);
                Optional<Utilisateur> opt = utilisateurDAO.findById(id);
                if (opt.isEmpty() || !opt.get().isEnseignant()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte enseignant introuvable.");
                    return;
                }
                req.setAttribute("enseignant", opt.get());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            default -> {
                WebUtil.transfererFlash(req);
                req.setAttribute("enseignants", utilisateurDAO.findByRole("ENSEIGNANT"));
                req.getRequestDispatcher(VUE_LISTE).forward(req, resp);
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!WebUtil.verifierAdmin(req, resp)) {
            return;
        }
        UtilisateurDAO utilisateurDAO = DAOFactory.getUtilisateurDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("enregistrer");

        if ("supprimer".equals(action)) {
            if (!WebUtil.verifierConfirmationEtMotDePasseSuppression(req)) {
                resp.sendRedirect(req.getContextPath() + "/enseignants");
                return;
            }
            int id = WebUtil.lireInt(req.getParameter("id"), -1);
            Optional<Utilisateur> opt = utilisateurDAO.findById(id);
            if (opt.isPresent() && opt.get().isEnseignant() && utilisateurDAO.delete(id)) {
                WebUtil.flashSucces(req, "Le compte enseignant a été supprimé.");
            } else {
                WebUtil.flashErreur(req, "Suppression impossible : compte enseignant introuvable.");
            }
            resp.sendRedirect(req.getContextPath() + "/enseignants");
            return;
        }

        int id = WebUtil.lireInt(req.getParameter("id"), 0);
        String login = req.getParameter("login") == null ? "" : req.getParameter("login").trim();
        String nomComplet = req.getParameter("nomComplet") == null ? "" : req.getParameter("nomComplet").trim();
        String motDePasse = req.getParameter("motDePasse") == null ? "" : req.getParameter("motDePasse");

        Utilisateur u = new Utilisateur(id, login, nomComplet, "ENSEIGNANT");
        Map<String, String> erreurs = new HashMap<>();

        if (login.isEmpty()) {
            erreurs.put("login", "L'identifiant est obligatoire.");
        } else if (login.length() > 50) {
            erreurs.put("login", "L'identifiant ne doit pas dépasser 50 caractères.");
        } else if (utilisateurDAO.loginExiste(login, id)) {
            erreurs.put("login", "Cet identifiant est déjà utilisé.");
        }

        if (nomComplet.isEmpty()) {
            erreurs.put("nomComplet", "Le nom complet est obligatoire.");
        } else if (nomComplet.length() > 100) {
            erreurs.put("nomComplet", "Le nom complet ne doit pas dépasser 100 caractères.");
        }

        if (id == 0) {
            if (motDePasse.length() < 6) {
                erreurs.put("motDePasse", "Le mot de passe initial doit contenir au moins 6 caractères.");
            } else {
                u.setMotDePasse(PasswordUtil.sha256(motDePasse));
            }
        } else {
            Optional<Utilisateur> existant = utilisateurDAO.findById(id);
            if (existant.isEmpty() || !existant.get().isEnseignant()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Compte enseignant introuvable.");
                return;
            }
            if (!motDePasse.isEmpty()) {
                if (motDePasse.length() < 6) {
                    erreurs.put("motDePasse", "Le nouveau mot de passe doit contenir au moins 6 caractères.");
                } else {
                    u.setMotDePasse(PasswordUtil.sha256(motDePasse));
                }
            } else {
                u.setMotDePasse(existant.get().getMotDePasse());
            }
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("enseignant", u);
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        boolean creation = (id == 0);
        utilisateurDAO.save(u);
        WebUtil.flashSucces(req, creation
                ? "Le compte enseignant « " + u.getNomComplet() + " » a été créé."
                : "Le compte enseignant « " + u.getNomComplet() + " » a été modifié.");
        resp.sendRedirect(req.getContextPath() + "/enseignants");
    }
}
