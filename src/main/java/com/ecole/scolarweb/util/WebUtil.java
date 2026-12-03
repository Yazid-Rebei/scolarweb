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
