package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.NoteDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Note;
import com.ecole.scolarweb.util.ConnectionFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NoteDAOJdbc implements NoteDAO {

    @Override
    public List<Note> findByEtudiant(int etudiantId) {
        String sql = "SELECT n.id, n.valeur, n.date_saisie, "
                   + "m.id AS m_id, m.code AS m_code, m.intitule AS m_intitule, m.coefficient AS m_coef "
                   + "FROM note n JOIN module m ON n.module_id = m.id "
                   + "WHERE n.etudiant_id = ? ORDER BY m.code";
        List<Note> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, etudiantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Note n = new Note();
                    n.setId(rs.getInt("id"));
                    n.setValeur(rs.getBigDecimal("valeur"));
                    Timestamp ts = rs.getTimestamp("date_saisie");
                    if (ts != null) {
                        n.setDateSaisie(ts.toLocalDateTime());
                    }
                    Module m = new Module();
                    m.setId(rs.getInt("m_id"));
                    m.setCode(rs.getString("m_code"));
                    m.setIntitule(rs.getString("m_intitule"));
                    m.setCoefficient(rs.getInt("m_coef"));
                    n.setModule(m);
                    liste.add(n);
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des notes de l'étudiant", ex);
        }
    }

    @Override
    public List<Note> findByModule(int moduleId) {
        String sql = "SELECT n.id, n.valeur, n.date_saisie, "
                   + "e.id AS e_id, e.matricule, e.nom, e.prenom, e.email, e.date_naissance "
                   + "FROM note n JOIN etudiant e ON n.etudiant_id = e.id "
                   + "WHERE n.module_id = ? ORDER BY e.nom, e.prenom";
        List<Note> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, moduleId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Note n = new Note();
                    n.setId(rs.getInt("id"));
                    n.setValeur(rs.getBigDecimal("valeur"));
                    Timestamp ts = rs.getTimestamp("date_saisie");
                    if (ts != null) {
                        n.setDateSaisie(ts.toLocalDateTime());
                    }
                    Etudiant e = new Etudiant();
                    e.setId(rs.getInt("e_id"));
                    e.setMatricule(rs.getString("matricule"));
                    e.setNom(rs.getString("nom"));
                    e.setPrenom(rs.getString("prenom"));
                    e.setEmail(rs.getString("email"));
                    Date dn = rs.getDate("date_naissance");
                    if (dn != null) {
                        e.setDateNaissance(dn.toLocalDate());
                    }
                    n.setEtudiant(e);
                    liste.add(n);
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des notes du module", ex);
        }
    }

    @Override
    public void enregistrerNotesModule(int moduleId, Map<Integer, BigDecimal> notesParEtudiant) {
        if (notesParEtudiant == null || notesParEtudiant.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO note (etudiant_id, module_id, valeur) VALUES (?, ?, ?) "
                   + "ON DUPLICATE KEY UPDATE valeur = VALUES(valeur)";
        try (Connection cn = ConnectionFactory.getConnection()) {
            boolean autoCommitInitial = cn.getAutoCommit();
            cn.setAutoCommit(false);
            try (PreparedStatement ps = cn.prepareStatement(sql)) {
                for (Map.Entry<Integer, BigDecimal> entry : notesParEtudiant.entrySet()) {
                    ps.setInt(1, entry.getKey());
                    ps.setInt(2, moduleId);
                    ps.setBigDecimal(3, entry.getValue());
                    ps.executeUpdate();
                }
                cn.commit();
            } catch (SQLException ex) {
                cn.rollback();
                throw new DAOException("Erreur lors de l'enregistrement transactionnel des notes", ex);
            } finally {
                cn.setAutoCommit(autoCommitInitial);
            }
        } catch (SQLException ex) {
            throw new DAOException("Impossible d'ouvrir une transaction pour les notes", ex);
        }
    }

    @Override
    public long compterParModule(int moduleId) {
        String sql = "SELECT COUNT(*) FROM note WHERE module_id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, moduleId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du comptage des notes du module", ex);
        }
    }

    @Override
    public List<Object[]> calculerTauxReussiteParModule() {
        String sql = "SELECT m.code, m.intitule, COUNT(n.id), "
                   + "CASE WHEN COUNT(n.id) = 0 THEN 0.0 "
                   + "ELSE 100.0 * SUM(CASE WHEN n.valeur >= 10 THEN 1 ELSE 0 END) / COUNT(n.id) END "
                   + "FROM module m LEFT JOIN note n ON n.module_id = m.id "
                   + "GROUP BY m.id, m.code, m.intitule ORDER BY m.code";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultats.add(new Object[]{
                    rs.getString(1),
                    rs.getString(2),
                    rs.getLong(3),
                    rs.getDouble(4)
                });
            }
            return resultats;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du calcul du taux de réussite par module", ex);
        }
    }

    @Override
    public List<Object[]> findMeilleuresMoyennes(int limite) {
        String sql = "SELECT e.id, e.matricule, e.nom, e.prenom, f.code, "
                   + "ROUND(SUM(n.valeur * m.coefficient) / SUM(m.coefficient), 2) AS moy "
                   + "FROM note n "
                   + "JOIN etudiant e ON n.etudiant_id = e.id "
                   + "JOIN filiere f ON e.filiere_id = f.id "
                   + "JOIN module m ON n.module_id = m.id "
                   + "GROUP BY e.id, e.matricule, e.nom, e.prenom, f.code "
                   + "ORDER BY moy DESC, e.nom ASC LIMIT ?";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultats.add(new Object[]{
                        rs.getInt(1),
                        rs.getString(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getString(5),
                        rs.getBigDecimal(6)
                    });
                }
            }
            return resultats;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du calcul des meilleures moyennes", ex);
        }
    }
}
