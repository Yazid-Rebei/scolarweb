package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.dao.UtilisateurDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Utilisateur;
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

@WebServlet("/modules")
public class ModuleServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/modules/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/modules/formulaire.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!WebUtil.verifierAdmin(req, resp)) {
            return;
        }
        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("liste");

        switch (action) {
            case "nouveau" -> {
                Module m = new Module();
                m.setCoefficient(1);
                preparerFormulaire(req, m, "1");
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            case "modifier" -> {
                int id = WebUtil.lireInt(req.getParameter("id"), -1);
                Optional<Module> opt = moduleDAO.findById(id);
                if (opt.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Module introuvable.");
                    return;
                }
                preparerFormulaire(req, opt.get(), String.valueOf(opt.get().getCoefficient()));
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            default -> {
                WebUtil.transfererFlash(req);
                req.setAttribute("modules", moduleDAO.findAll());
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
        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        UtilisateurDAO utilisateurDAO = DAOFactory.getUtilisateurDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("enregistrer");

        if ("supprimer".equals(action)) {
            if (!WebUtil.verifierConfirmationEtMotDePasseSuppression(req)) {
                resp.sendRedirect(req.getContextPath() + "/modules");
                return;
            }
            int id = WebUtil.lireInt(req.getParameter("id"), -1);
            NoteDAO noteDAO = DAOFactory.getNoteDAO();
            long nbNotes = noteDAO.compterParModule(id);
            // RG9 : Interdiction de supprimer un module qui possède des notes
            if (nbNotes > 0) {
                WebUtil.flashErreur(req, "Suppression impossible : ce module possède déjà "
                        + nbNotes + " note(s) enregistrée(s).");
            } else if (moduleDAO.delete(id)) {
                WebUtil.flashSucces(req, "Le module a été supprimé avec succès.");
            } else {
                WebUtil.flashErreur(req, "Module introuvable.");
            }
            resp.sendRedirect(req.getContextPath() + "/modules");
            return;
        }

        int id = WebUtil.lireInt(req.getParameter("id"), 0);
        String code = req.getParameter("code") == null ? "" : req.getParameter("code").trim().toUpperCase();
        String intitule = req.getParameter("intitule") == null ? "" : req.getParameter("intitule").trim();
        String coefStr = req.getParameter("coefficient") == null ? "" : req.getParameter("coefficient").trim();
        int filiereId = WebUtil.lireInt(req.getParameter("filiereId"), 0);
        int enseignantId = WebUtil.lireInt(req.getParameter("enseignantId"), 0);

        Module m = new Module();
        m.setId(id);
        m.setCode(code);
        m.setIntitule(intitule);

        Map<String, String> erreurs = new HashMap<>();

        if (code.isEmpty()) {
            erreurs.put("code", "Le code du module est obligatoire.");
        } else if (code.length() > 10) {
            erreurs.put("code", "Le code ne doit pas dépasser 10 caractères.");
        } else if (moduleDAO.codeExiste(code, id)) {
            erreurs.put("code", "Ce code de module est déjà utilisé.");
        }

        if (intitule.isEmpty()) {
            erreurs.put("intitule", "L'intitulé du module est obligatoire.");
        } else if (intitule.length() > 100) {
            erreurs.put("intitule", "L'intitulé ne doit pas dépasser 100 caractères.");
        }

        // RG5 : Le coefficient d'un module est un entier entre 1 et 6
        if (coefStr.isEmpty()) {
            erreurs.put("coefficient", "Le coefficient est obligatoire.");
        } else {
            try {
                int coef = Integer.parseInt(coefStr);
                if (coef < 1 || coef > 6) {
                    erreurs.put("coefficient", "Le coefficient doit être un entier compris entre 1 et 6.");
                } else {
                    m.setCoefficient(coef);
                }
            } catch (NumberFormatException ex) {
                erreurs.put("coefficient", "Veuillez saisir un nombre entier valide (1 à 6).");
            }
        }

        // RG2 : Un module appartient à une seule filière
        Optional<Filiere> optFiliere = filiereId > 0 ? filiereDAO.findById(filiereId) : Optional.empty();
        if (optFiliere.isEmpty()) {
            erreurs.put("filiereId", "Veuillez sélectionner une filière valide.");
            Filiere fTemp = new Filiere();
            fTemp.setId(filiereId);
            m.setFiliere(fTemp);
        } else {
            m.setFiliere(optFiliere.get());
        }

        if (enseignantId > 0) {
            Optional<Utilisateur> optEns = utilisateurDAO.findById(enseignantId);
            if (optEns.isEmpty() || !optEns.get().isEnseignant()) {
                erreurs.put("enseignantId", "L'enseignant sélectionné est invalide.");
            } else {
                m.setEnseignant(optEns.get());
            }
        } else {
            erreurs.put("enseignantId", "Veuillez sélectionner un enseignant responsable.");
        }

        if (!erreurs.isEmpty()) {
            preparerFormulaire(req, m, coefStr);
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        boolean creation = (id == 0);
        moduleDAO.save(m);
        WebUtil.flashSucces(req, creation
                ? "Le module « " + m.getCode() + " » a été créé."
                : "Le module « " + m.getCode() + " » a été mis à jour.");
        resp.sendRedirect(req.getContextPath() + "/modules");
    }

    private void preparerFormulaire(HttpServletRequest req, Module m, String coefSaisi) {
        req.setAttribute("module", m);
        req.setAttribute("coefficientSaisi", coefSaisi);
        req.setAttribute("filieres", DAOFactory.getFiliereDAO().findAll());
        req.setAttribute("enseignants", DAOFactory.getUtilisateurDAO().findByRole("ENSEIGNANT"));
    }
}
