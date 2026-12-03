package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.DAOFactory;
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

@WebServlet("/filieres")
public class FiliereServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/filieres/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/filieres/formulaire.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!WebUtil.verifierAdmin(req, resp)) {
            return;
        }
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("liste");

        switch (action) {
            case "nouveau" -> {
                req.setAttribute("filiere", new Filiere());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            case "modifier" -> {
                int id = WebUtil.lireInt(req.getParameter("id"), -1);
                Optional<Filiere> opt = filiereDAO.findById(id);
                if (opt.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Filière introuvable.");
                    return;
                }
                req.setAttribute("filiere", opt.get());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            default -> {
                WebUtil.transfererFlash(req);
                req.setAttribute("filieres", filiereDAO.findAll());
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
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("enregistrer");

        if ("supprimer".equals(action)) {
            if (!WebUtil.verifierConfirmationEtMotDePasseSuppression(req)) {
                resp.sendRedirect(req.getContextPath() + "/filieres");
                return;
            }
            int id = WebUtil.lireInt(req.getParameter("id"), -1);
            EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
            ModuleDAO moduleDAO = DAOFactory.getModuleDAO();

            long nbEtudiants = etudiantDAO.compter(null, id);
            if (nbEtudiants > 0) {
                WebUtil.flashErreur(req, "Suppression impossible : cette filière contient encore "
                        + nbEtudiants + " étudiant(s) inscrit(s).");
            } else if (!moduleDAO.findByFiliere(id).isEmpty()) {
                WebUtil.flashErreur(req, "Suppression impossible : des modules sont encore rattachés à cette filière.");
            } else if (filiereDAO.delete(id)) {
                WebUtil.flashSucces(req, "La filière a été supprimée avec succès.");
            } else {
                WebUtil.flashErreur(req, "Filière introuvable.");
            }
            resp.sendRedirect(req.getContextPath() + "/filieres");
            return;
        }

        int id = WebUtil.lireInt(req.getParameter("id"), 0);
        String code = req.getParameter("code") == null ? "" : req.getParameter("code").trim().toUpperCase();
        String libelle = req.getParameter("libelle") == null ? "" : req.getParameter("libelle").trim();

        Filiere f = new Filiere(id, code, libelle);
        Map<String, String> erreurs = new HashMap<>();

        if (code.isEmpty()) {
            erreurs.put("code", "Le code de la filière est obligatoire.");
        } else if (code.length() > 10) {
            erreurs.put("code", "Le code ne doit pas dépasser 10 caractères.");
        } else if (filiereDAO.codeExiste(code, id)) {
            erreurs.put("code", "Ce code de filière est déjà utilisé.");
        }

        if (libelle.isEmpty()) {
            erreurs.put("libelle", "Le libellé de la filière est obligatoire.");
        } else if (libelle.length() > 100) {
            erreurs.put("libelle", "Le libellé ne doit pas dépasser 100 caractères.");
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("filiere", f);
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        boolean creation = (id == 0);
        filiereDAO.save(f);
        WebUtil.flashSucces(req, creation
                ? "La filière « " + f.getCode() + " » a été créée."
                : "La filière « " + f.getCode() + " » a été mise à jour.");
        resp.sendRedirect(req.getContextPath() + "/filieres");
    }
}
