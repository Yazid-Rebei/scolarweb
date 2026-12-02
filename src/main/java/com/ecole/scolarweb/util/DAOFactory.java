package com.ecole.scolarweb.util;

import com.ecole.scolarweb.dao.*;
import com.ecole.scolarweb.dao.jdbc.*;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public class DAOFactory implements ServletContextListener {

    private static String impl = "jdbc";

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        String valeur = sce.getServletContext().getInitParameter("dao.impl");
        if (valeur != null) {
            impl = valeur.trim();
        }
        System.out.println("[ScolarWeb] Couche DAO utilisée : " + impl);
    }

    public static EtudiantDAO getEtudiantDAO() {
        return switch (impl) {
            case "jdbc" -> new EtudiantDAOJdbc();
            // case "hibernate" -> new EtudiantDAOHibernate(); à décommenter en partie B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static FiliereDAO getFiliereDAO() {
        return switch (impl) {
            case "jdbc" -> new FiliereDAOJdbc();
            // case "hibernate" -> new FiliereDAOHibernate(); à décommenter en partie B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static ModuleDAO getModuleDAO() {
        return switch (impl) {
            case "jdbc" -> new ModuleDAOJdbc();
            // case "hibernate" -> new ModuleDAOHibernate(); à décommenter en partie B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static NoteDAO getNoteDAO() {
        return switch (impl) {
            case "jdbc" -> new NoteDAOJdbc();
            // case "hibernate" -> new NoteDAOHibernate(); à décommenter en partie B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }

    public static UtilisateurDAO getUtilisateurDAO() {
        return switch (impl) {
            case "jdbc" -> new UtilisateurDAOJdbc();
            // case "hibernate" -> new UtilisateurDAOHibernate(); à décommenter en partie B
            default -> throw new IllegalStateException("dao.impl inconnu : " + impl);
        };
    }
}
