package com.ecole.scolarweb.controller;

import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.util.DAOFactory;
import com.ecole.scolarweb.util.WebUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final String VUE_DASHBOARD = "/WEB-INF/views/dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!WebUtil.verifierAdmin(req, resp)) {
            return;
        }
        FiliereDAO filiereDAO = DAOFactory.getFiliereDAO();
        NoteDAO noteDAO = DAOFactory.getNoteDAO();
        EtudiantDAO etudiantDAO = DAOFactory.getEtudiantDAO();
        ModuleDAO moduleDAO = DAOFactory.getModuleDAO();

        req.setAttribute("totalEtudiants", etudiantDAO.compter(null, null));
        req.setAttribute("totalFilieres", filiereDAO.findAll().size());
        req.setAttribute("totalModules", moduleDAO.findAll().size());
        req.setAttribute("etudiantsParFiliere", filiereDAO.compterEtudiantsParFiliere());
        req.setAttribute("tauxParModule", noteDAO.calculerTauxReussiteParModule());
        req.setAttribute("meilleuresMoyennes", noteDAO.findMeilleuresMoyennes(5));

        req.getRequestDispatcher(VUE_DASHBOARD).forward(req, resp);
    }
}
