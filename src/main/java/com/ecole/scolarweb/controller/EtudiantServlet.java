package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.DAOFactory;
import com.ecole.scolarweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@WebServlet("/etudiants")
public class EtudiantServlet extends HttpServlet {

    private static final String VUE_LISTE = "/WEB-INF/views/etudiants/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/views/etudiants/formulaire.jsp";
    private static final int PAR_PAGE = 10;
    private static final Pattern REGEX_MATRICULE = Pattern.compile("^ETU\\d{5}$");
    private static final Pattern REGEX_EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("liste");

        switch (action) {
            case "nouveau" -> {
                if (!WebUtil.verifierAdmin(req, resp)) {
                    return;
                }
                req.setAttribute("etudiant", new Etudiant());
                req.setAttribute("filieres", filiereDAO.findAll());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            case "modifier" -> {
                if (!WebUtil.verifierAdmin(req, resp)) {
                    return;
                }
                int id = WebUtil.lireInt(req.getParameter("id"), -1);
                Optional<Etudiant> opt = etudiantDAO.findById(id);
                if (opt.isEmpty()) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Étudiant introuvable.");
                    return;
                }
                req.setAttribute("etudiant", opt.get());
                req.setAttribute("dateNaissanceSaisie",
                        opt.get().getDateNaissance() != null ? opt.get().getDateNaissance().toString() : "");
                req.setAttribute("filieres", filiereDAO.findAll());
                req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            }
            default -> {
                WebUtil.transfererFlash(req);
                String q = req.getParameter("q") == null ? "" : req.getParameter("q").trim();
                int filiereParam = WebUtil.lireInt(req.getParameter("filiere"), 0);
                Integer filiereId = filiereParam > 0 ? filiereParam : null;

                long total = etudiantDAO.compter(q, filiereId);
                int totalPages = (int) Math.max(1, Math.ceil(total / (double) PAR_PAGE));
                int page = Math.max(1, Math.min(WebUtil.lireInt(req.getParameter("page"), 1), totalPages));
                int offset = (page - 1) * PAR_PAGE;

                List<Etudiant> etudiants = etudiantDAO.rechercher(q, filiereId, offset, PAR_PAGE);

                req.setAttribute("etudiants", etudiants);
                req.setAttribute("filieres", filiereDAO.findAll());
                req.setAttribute("q", q);
                req.setAttribute("filiereSelectionnee", filiereId);
                req.setAttribute("pageCourante", page);
                req.setAttribute("totalPages", totalPages);
                req.setAttribute("totalEtudiants", total);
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
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        String action = Optional.ofNullable(req.getParameter("action")).orElse("enregistrer");

        if ("supprimer".equals(action)) {
            if (!WebUtil.verifierConfirmationEtMotDePasseSuppression(req)) {
                resp.sendRedirect(req.getContextPath() + "/etudiants");
                return;
            }
            int id = WebUtil.lireInt(req.getParameter("id"), -1);
            if (etudiantDAO.delete(id)) {
                WebUtil.flashSucces(req, "L'étudiant a été supprimé avec succès.");
            } else {
                WebUtil.flashErreur(req, "Étudiant introuvable.");
            }
            resp.sendRedirect(req.getContextPath() + "/etudiants");
            return;
        }

        int id = WebUtil.lireInt(req.getParameter("id"), 0);
        String matricule = req.getParameter("matricule") == null ? "" : req.getParameter("matricule").trim().toUpperCase();
        String nom = req.getParameter("nom") == null ? "" : req.getParameter("nom").trim();
        String prenom = req.getParameter("prenom") == null ? "" : req.getParameter("prenom").trim();
        String email = req.getParameter("email") == null ? "" : req.getParameter("email").trim().toLowerCase();
        String dateStr = req.getParameter("dateNaissance") == null ? "" : req.getParameter("dateNaissance").trim();
        int filiereId = WebUtil.lireInt(req.getParameter("filiereId"), 0);

        Etudiant e = new Etudiant();
        e.setId(id);
        e.setMatricule(matricule);
        e.setNom(nom);
        e.setPrenom(prenom);
        e.setEmail(email);

        Map<String, String> erreurs = new HashMap<>();

        // RG1 : Matricule format ETU + 5 chiffres et unique
        if (matricule.isEmpty()) {
            erreurs.put("matricule", "Le matricule est obligatoire.");
        } else if (!REGEX_MATRICULE.matcher(matricule).matches()) {
            erreurs.put("matricule", "Format invalide : attendu ETU suivi de 5 chiffres (ex. ETU00042).");
        } else if (etudiantDAO.matriculeExiste(matricule, id)) {
            erreurs.put("matricule", "Ce matricule est déjà attribué à un autre étudiant.");
        }

        if (nom.isEmpty()) {
            erreurs.put("nom", "Le nom est obligatoire.");
        } else if (nom.length() > 50) {
            erreurs.put("nom", "Le nom ne doit pas dépasser 50 caractères.");
        }

        if (prenom.isEmpty()) {
            erreurs.put("prenom", "Le prénom est obligatoire.");
        } else if (prenom.length() > 50) {
            erreurs.put("prenom", "Le prénom ne doit pas dépasser 50 caractères.");
        }

        // RG1 : E-mail unique
        if (email.isEmpty()) {
            erreurs.put("email", "L'adresse e-mail est obligatoire.");
        } else if (email.length() > 100 || !REGEX_EMAIL.matcher(email).matches()) {
            erreurs.put("email", "Veuillez saisir une adresse e-mail valide (max 100 caractères).");
        } else if (etudiantDAO.emailExiste(email, id)) {
            erreurs.put("email", "Cette adresse e-mail est déjà utilisée.");
        }

        if (!dateStr.isEmpty()) {
            try {
                LocalDate dn = LocalDate.parse(dateStr);
                if (dn.isAfter(LocalDate.now())) {
                    erreurs.put("dateNaissance", "La date de naissance ne peut pas être dans le futur.");
                } else {
                    e.setDateNaissance(dn);
                }
            } catch (DateTimeParseException ex) {
                erreurs.put("dateNaissance", "Format de date invalide (attendu AAAA-MM-JJ).");
            }
        }

        // RG2 : Un étudiant appartient à une seule filière existante
        Optional<Filiere> optFiliere = filiereId > 0 ? filiereDAO.findById(filiereId) : Optional.empty();
        if (optFiliere.isEmpty()) {
            erreurs.put("filiereId", "Veuillez sélectionner une filière valide.");
            Filiere fTemp = new Filiere();
            fTemp.setId(filiereId);
            e.setFiliere(fTemp);
        } else {
            e.setFiliere(optFiliere.get());
        }

        if (!erreurs.isEmpty()) {
            req.setAttribute("etudiant", e);
            req.setAttribute("dateNaissanceSaisie", dateStr);
            req.setAttribute("filieres", filiereDAO.findAll());
            req.setAttribute("erreurs", erreurs);
            req.getRequestDispatcher(VUE_FORM).forward(req, resp);
            return;
        }

        boolean creation = (id == 0);
        etudiantDAO.save(e);
        WebUtil.flashSucces(req, creation
                ? "L'étudiant " + e.getMatricule() + " a été inscrit avec succès."
                : "La fiche de l'étudiant " + e.getMatricule() + " a été mise à jour.");
        resp.sendRedirect(req.getContextPath() + "/etudiants");
    }
}
