package com.ecole.scolarweb.util;

import com.ecole.scolarweb.model.Utilisateur;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public final class WebUtil {

    private WebUtil() {
    }

    public static Utilisateur getUtilisateurConnecte(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        return session == null ? null : (Utilisateur) session.getAttribute("utilisateur");
    }

    public static boolean verifierAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        Utilisateur u = getUtilisateurConnecte(req);
        if (u == null || !u.isAdmin()) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Accès réservé à l'administrateur.");
            return false;
        }
        return true;
    }

    /**
     * Vérifie avant toute suppression par l'administrateur :
     * 1) la confirmation explicite (case "confirmerSuppression" == "oui"),
     * 2) l'exactitude du mot de passe administrateur (comparé en SHA-256 à la base).
     */
    public static boolean verifierConfirmationEtMotDePasseSuppression(HttpServletRequest req) {
        Utilisateur sessionAdmin = getUtilisateurConnecte(req);
        if (sessionAdmin == null || !sessionAdmin.isAdmin()) {
            flashErreur(req, "Suppression refusée : droits administrateur requis.");
            return false;
        }
        if (!"oui".equals(req.getParameter("confirmerSuppression"))) {
            flashErreur(req, "Suppression annulée : vous devez cocher la confirmation de suppression.");
            return false;
        }
        String motDePasse = req.getParameter("motDePasseAdmin");
        if (motDePasse == null || motDePasse.isEmpty()) {
            flashErreur(req, "Suppression refusée : veuillez saisir votre mot de passe administrateur.");
            return false;
        }
        Utilisateur baseAdmin = DAOFactory.getUtilisateurDAO()
                .findById(sessionAdmin.getId())
                .orElse(sessionAdmin);
        if (!PasswordUtil.sha256(motDePasse).equalsIgnoreCase(baseAdmin.getMotDePasse())) {
            flashErreur(req, "Suppression refusée : mot de passe administrateur incorrect.");
            return false;
        }
        return true;
    }

    public static int lireInt(String valeur, int defaut) {
        if (valeur == null || valeur.isBlank()) {
            return defaut;
        }
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException e) {
            return defaut;
        }
    }

    public static void flashSucces(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashSucces", message);
    }

    public static void flashErreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }

    public static void transfererFlash(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return;
        }
        Object succes = session.getAttribute("flashSucces");
        if (succes != null) {
            req.setAttribute("flashSucces", succes);
            session.removeAttribute("flashSucces");
        }
        Object erreur = session.getAttribute("flashErreur");
        if (erreur != null) {
            req.setAttribute("flashErreur", erreur);
            session.removeAttribute("flashErreur");
        }
    }
}
