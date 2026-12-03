package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Note;
import com.ecole.scolarweb.model.Releve;
import com.ecole.scolarweb.service.ReleveService;
import com.ecole.scolarweb.util.DAOFactory;
import com.ecole.scolarweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Optional;

@WebServlet("/releve")
public class ReleveServlet extends HttpServlet {

    private static final String VUE_RELEVE = "/WEB-INF/views/etudiants/releve.jsp";
    private final ReleveService releveService = new ReleveService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        int etudiantId = WebUtil.lireInt(req.getParameter("etudiant"), -1);
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        Optional<Etudiant> optEtudiant = etudiantDAO.findById(etudiantId);

        if (optEtudiant.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Étudiant introuvable.");
            return;
        }

        Etudiant etudiant = optEtudiant.get();
        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();
        NoteDAO noteDAO = DAOFactory.getNoteDAO();

        List<Module> modulesFiliere = moduleDAO.findByFiliere(etudiant.getFiliere().getId());
        List<Note> notes = noteDAO.findByEtudiant(etudiant.getId());
        Releve releve = releveService.calculer(etudiant, modulesFiliere, notes);

        if ("csv".equalsIgnoreCase(req.getParameter("format"))) {
            exporterCsvReleve(resp, releve);
            return;
        }

        req.setAttribute("releve", releve);
        req.getRequestDispatcher(VUE_RELEVE).forward(req, resp);
    }

    private void exporterCsvReleve(HttpServletResponse resp, Releve releve) throws IOException {
        Etudiant e = releve.getEtudiant();
        resp.setContentType("text/csv; charset=UTF-8");
        resp.setHeader("Content-Disposition",
                "attachment; filename=\"releve_" + e.getMatricule() + ".csv\"");

        PrintWriter out = resp.getWriter();
        out.write('\uFEFF');
        out.printf("Matricule;%s%n", echapperCsv(e.getMatricule()));
        out.printf("Étudiant;%s %s%n", echapperCsv(e.getNom()), echapperCsv(e.getPrenom()));
        out.printf("Filière;%s - %s%n",
                echapperCsv(e.getFiliere().getCode()), echapperCsv(e.getFiliere().getLibelle()));
        out.println();
        out.println("Code Module;Intitulé;Coefficient;Note /20");

        for (Module m : releve.getModulesFiliere()) {
            Note n = releve.getNotesParModule().get(m.getId());
            String noteStr = n != null && n.getValeur() != null ? n.getValeur().toPlainString() : "Non noté";
            out.printf("%s;%s;%d;%s%n",
                    echapperCsv(m.getCode()),
                    echapperCsv(m.getIntitule()),
                    m.getCoefficient(),
                    noteStr);
        }

        out.println();
        out.printf("Moyenne générale;%s%n",
                releve.getMoyenne() != null ? releve.getMoyenne().toPlainString() : "-");
        out.printf("Décision;%s%n", echapperCsv(releve.getDecision()));
        out.printf("Mention;%s%n", releve.getMention() != null ? echapperCsv(releve.getMention()) : "-");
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
