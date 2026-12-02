package com.ecole.scolarweb.util;

import javax.naming.InitialContext;
import javax.naming.NamingException;
import javax.sql.DataSource;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConnectionFactory {

    private static final DataSource DS;
    private static final String URL;
    private static final String USER;
    private static final String PASSWORD;

    static {
        DataSource ds = null;
        try {
            ds = (DataSource) new InitialContext().lookup("java:comp/env/jdbc/scolarweb");
        } catch (NamingException ignored) {
            // Repli sur db.properties si le pool JNDI Tomcat n'est pas configuré
        }
        DS = ds;

        Properties props = new Properties();
        try (InputStream in = ConnectionFactory.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (in != null) {
                props.load(in);
                Class.forName("com.mysql.cj.jdbc.Driver");
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError(e);
        }
        URL = props.getProperty("db.url");
        USER = props.getProperty("db.user");
        PASSWORD = props.getProperty("db.password");
    }

    private ConnectionFactory() {
    }

    public static Connection getConnection() throws SQLException {
        if (DS != null) {
            try {
                return DS.getConnection();
            } catch (SQLException e) {
                if (URL == null) {
                    throw e;
                }
            }
        }
        if (URL == null) {
            throw new SQLException("Aucune source de connexion disponible (ni JNDI ni db.properties)");
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
