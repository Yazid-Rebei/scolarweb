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

@WebServlet("/mot-de-passe")
public class MotDePasseServlet extends HttpServlet {

    private static final String VUE = "/WEB-INF/views/motdepasse.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        WebUtil.transfererFlash(req);
        req.getRequestDispatcher(VUE).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur sessionUser = WebUtil.getUtilisateurConnecte(req);
        String ancien = req.getParameter("ancienMotDePasse") == null ? "" : req.getParameter("ancienMotDePasse");
        String nouveau = req.getParameter("nouveauMotDePasse") == null ? "" : req.getParameter("nouveauMotDePasse");
        String confirmation = req.getParameter("confirmationMotDePasse") == null ? "" : req.getParameter("confirmationMotDePasse");

        Map<String, String> erreurs = new HashMap<>();
        UtilisateurDAO utilisateurDAO = DAOFactory.getUtilisateurDAO();
        Utilisateur baseUser = utilisateurDAO.findById(sessionUser.getId()).orElse(sessionUser);

        if (ancien.isEmpty()) {
            erreurs.put("ancienMotDePasse", "Veuillez saisir votre mot de passe actuel.");
        } else if (!PasswordUtil.sha256(ancien).equalsIgnoreCase(baseUser.getMotDePasse())) {
            erreurs.put("ancienMotDePasse", "Le mot de passe actuel est incorrect.");
        }

        if (nouveau.length() < 6) {
            erreurs.put("nouveauMotDePasse", "Le nouveau mot de passe doit contenir au moins 6 caractères.");
        }
        if (!nouveau.equals(confirmation)) {
            erreurs.put("confirmationMotDePasse", "La confirmation ne correspond pas au nouveau mot de passe.");
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE).forward(req, resp);
            return;
        }

        String nouveauHash = PasswordUtil.sha256(nouveau);
        utilisateurDAO.updateMotDePasse(sessionUser.getId(), nouveauHash);
        sessionUser.setMotDePasse(nouveauHash);
        WebUtil.flashSucces(req, "Votre mot de passe a été modifié avec succès.");
        resp.sendRedirect(req.getContextPath() + "/mot-de-passe");
    }
}
