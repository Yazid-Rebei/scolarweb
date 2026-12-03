package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Note;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.DAOFactory;
import com.ecole.scolarweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@WebServlet("/notes")
public class NoteServlet extends HttpServlet {

    private static final String VUE_SAISIE = "/WEB-INF/views/notes/saisie.jsp";
    private static final BigDecimal NOTE_MAX = BigDecimal.valueOf(20);

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur user = WebUtil.getUtilisateurConnecte(req);
        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();
        int moduleId = WebUtil.lireInt(req.getParameter("module"), 0);

        // Export CSV (F9 : accessible à tous les utilisateurs connectés)
        if (moduleId > 0 && "csv".equalsIgnoreCase(req.getParameter("format"))) {
            Optional<Module> optModule = moduleDAO.findById(moduleId);
            if (optModule.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Module introuvable.");
                return;
            }
            exporterCsvModule(resp, optModule.get());
            return;
        }

        // Sans paramètre module : si enseignant, afficher la liste de ses modules à noter
        if (moduleId <= 0) {
            if (!user.isEnseignant()) {
                resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "La saisie des notes est réservée aux enseignants responsables.");
                return;
            }
            WebUtil.transfererFlash(req);
            req.setAttribute("mesModules", moduleDAO.findByEnseignant(user.getId()));
            req.getRequestDispatcher(VUE_SAISIE).forward(req, resp);
            return;
        }

        Optional<Module> optModule = moduleDAO.findById(moduleId);
        if (optModule.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Module introuvable.");
            return;
        }
        Module module = optModule.get();

        // Contrôle RG4 côté serveur dans doGet : seul l'enseignant responsable a accès (sinon 403)
        if (!estEnseignantResponsable(user, module)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Vous n'êtes pas l'enseignant responsable de ce module.");
            return;
        }

        WebUtil.transfererFlash(req);
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        NoteDAO noteDAO = DAOFactory.getNoteDAO();

        List<Etudiant> etudiants = etudiantDAO.findByFiliere(module.getFiliere().getId());
        Map<Integer, Note> notes = noteDAO.mapParEtudiantPourModule(module.getId());

        req.setAttribute("mesModules", moduleDAO.findByEnseignant(user.getId()));
        req.setAttribute("module", module);
        req.setAttribute("etudiants", etudiants);
        req.setAttribute("notes", notes);
        req.getRequestDispatcher(VUE_SAISIE).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Utilisateur user = WebUtil.getUtilisateurConnecte(req);
        int moduleId = WebUtil.lireInt(req.getParameter("module"), 0);

        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();
        Optional<Module> optModule = moduleId > 0 ? moduleDAO.findById(moduleId) : Optional.empty();
        if (optModule.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Module introuvable.");
            return;
        }
        Module module = optModule.get();

        // Contrôle RG4 côté serveur dans doPost : seul l'enseignant responsable peut enregistrer (sinon 403)
        if (!estEnseignantResponsable(user, module)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Vous n'êtes pas autorisé à saisir les notes de ce module.");
            return;
        }

        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        NoteDAO noteDAO = DAOFactory.getNoteDAO();
        List<Etudiant> etudiants = etudiantDAO.findByFiliere(module.getFiliere().getId());

        Map<Integer, BigDecimal> notesAEnregistrer = new LinkedHashMap<>();
        Map<Integer, String> valeursSaisies = new HashMap<>();
        Map<Integer, String> erreurs = new HashMap<>();

        for (Etudiant e : etudiants) {
            String champ = req.getParameter("note_" + e.getId());
            String saisie = champ == null ? "" : champ.trim();
            valeursSaisies.put(e.getId(), saisie);

            // Champ laissé vide : ne crée rien et n'efface rien
            if (saisie.isEmpty()) {
                continue;
            }

            // A.6 Décimales : convertir une éventuelle virgule en point avant new BigDecimal(...)
            String normalisee = saisie.replace(',', '.');
            try {
                BigDecimal valeur = new BigDecimal(normalisee);
                if (valeur.compareTo(BigDecimal.ZERO) < 0 || valeur.compareTo(NOTE_MAX) > 0) {
                    erreurs.put(e.getId(), "La note doit être comprise entre 0 et 20.");
                } else if (valeur.stripTrailingZeros().scale() > 2) {
                    erreurs.put(e.getId(), "Au plus 2 décimales autorisées.");
                } else {
                    notesAEnregistrer.put(e.getId(), valeur.setScale(2, RoundingMode.HALF_UP));
                }
            } catch (NumberFormatException ex) {
                erreurs.put(e.getId(), "Nombre décimal invalide (ex. 14.50).");
            }
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("mesModules", moduleDAO.findByEnseignant(user.getId()));
            req.setAttribute("module", module);
            req.setAttribute("etudiants", etudiants);
            req.setAttribute("notes", noteDAO.mapParEtudiantPourModule(module.getId()));
            req.setAttribute("valeursSaisies", valeursSaisies);
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE_SAISIE).forward(req, resp);
            return;
        }

        noteDAO.enregistrerNotesModule(module.getId(), notesAEnregistrer);
        WebUtil.flashSucces(req, notesAEnregistrer.size()
                + " note(s) enregistrée(s) pour le module « " + module.getCode() + " ».");
        resp.sendRedirect(req.getContextPath() + "/notes?module=" + module.getId());
    }

    private static boolean estEnseignantResponsable(Utilisateur user, Module module) {
        return user != null
                && user.isEnseignant()
                && module.getEnseignant() != null
                && module.getEnseignant().getId() == user.getId();
    }

    private void exporterCsvModule(HttpServletResponse resp, Module module) throws IOException {
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        NoteDAO noteDAO = DAOFactory.getNoteDAO();
        List<Etudiant> etudiants = etudiantDAO.findByFiliere(module.getFiliere().getId());
        Map<Integer, Note> notes = noteDAO.mapParEtudiantPourModule(module.getId());

        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"notes_" + module.getCode() + ".csv\"");

        PrintWriter out = resp.getWriter();
        out.write('\uFEFF'); // BOM UTF-8 pour ouverture directe dans Excel / LibreOffice
        out.println("Module;Intitulé;Filière;Coefficient;Matricule;Nom;Prénom;Note /20");
        for (Etudiant e : etudiants) {
            Note n = notes.get(e.getId());
            String noteStr = n != null && n.getValeur() != null ? n.getValeur().toPlainString() : "";
            out.printf("%s;%s;%s;%d;%s;%s;%s;%s%n",
                    echapperCsv(module.getCode()),
                    echapperCsv(module.getIntitule()),
                    echapperCsv(module.getFiliere().getCode()),
                    module.getCoefficient(),
                    echapperCsv(e.getMatricule()),
                    echapperCsv(e.getNom()),
                    echapperCsv(e.getPrenom()),
                    noteStr);
        }
        out.flush();
    }

    private static String echapperCsv(String val) {
        if (val == null) {
            return "";
        }
        if (val.contains(";") || val.contains("\"") || val.contains("\n")) {
            return "\"" + val.replace("\"", "\"\"") + "\"";
        }
        return val;
    }
}
