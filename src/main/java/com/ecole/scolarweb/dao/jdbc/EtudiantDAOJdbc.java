package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EtudiantDAOJdbc implements EtudiantDAO {

    private static final String SELECT_BASE =
            "SELECT e.id, e.matricule, e.nom, e.prenom, e.email, e.date_naissance, "
          + "f.id AS f_id, f.code AS f_code, f.libelle AS f_libelle "
          + "FROM etudiant e JOIN filiere f ON e.filiere_id = f.id";

    @Override
    public List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite) {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1=1");
        String motif = motif(motCle);
        if (motif != null) {
            sql.append(" AND (LOWER(e.nom) LIKE ? OR LOWER(e.prenom) LIKE ? OR LOWER(e.matricule) LIKE ?)");
        }
        if (filiereId != null) {
            sql.append(" AND e.filiere_id = ?");
        }
        sql.append(" ORDER BY e.nom, e.prenom LIMIT ? OFFSET ?");

        List<Etudiant> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            int idx = remplirFiltres(ps, motif, filiereId);
            ps.setInt(idx++, limite);
            ps.setInt(idx, offset);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche des étudiants", ex);
        }
    }

    @Override
    public long compter(String motCle, Integer filiereId) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM etudiant e WHERE 1=1");
        String motif = motif(motCle);
        if (motif != null) {
            sql.append(" AND (LOWER(e.nom) LIKE ? OR LOWER(e.prenom) LIKE ? OR LOWER(e.matricule) LIKE ?)");
        }
        if (filiereId != null) {
            sql.append(" AND e.filiere_id = ?");
        }

        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql.toString())) {
            remplirFiltres(ps, motif, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getLong(1) : 0L;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du comptage des étudiants", ex);
        }
    }

    @Override
    public List<Etudiant> findByFiliere(int filiereId) {
        String sql = SELECT_BASE + " WHERE e.filiere_id = ? ORDER BY e.nom, e.prenom";
        List<Etudiant> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, filiereId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des étudiants de la filière", ex);
        }
    }

    @Override
    public Optional<Etudiant> findById(int id) {
        String sql = SELECT_BASE + " WHERE e.id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche de l'étudiant id=" + id, ex);
        }
    }

    @Override
    public Etudiant save(Etudiant e) {
        if (e.getId() == 0) {
            String sql = "INSERT INTO etudiant (matricule, nom, prenom, email, date_naissance, filiere_id) "
                       + "VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                remplirColonnes(ps, e);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        e.setId(keys.getInt(1));
                    }
                }
                return e;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de l'insertion de l'étudiant", ex);
            }
        } else {
            String sql = "UPDATE etudiant SET matricule = ?, nom = ?, prenom = ?, email = ?, "
                       + "date_naissance = ?, filiere_id = ? WHERE id = ?";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                remplirColonnes(ps, e);
                ps.setInt(7, e.getId());
                ps.executeUpdate();
                return e;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de la mise à jour de l'étudiant", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM etudiant WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression de l'étudiant", ex);
        }
    }

    @Override
    public boolean matriculeExiste(String matricule, int idExclu) {
        String sql = "SELECT COUNT(*) FROM etudiant WHERE UPPER(matricule) = UPPER(?) AND id <> ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, matricule);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la vérification du matricule", ex);
        }
    }

    @Override
    public boolean emailExiste(String email, int idExclu) {
        String sql = "SELECT COUNT(*) FROM etudiant WHERE LOWER(email) = LOWER(?) AND id <> ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la vérification de l'e-mail", ex);
        }
    }

    private static int remplirFiltres(PreparedStatement ps, String motif, Integer filiereId) throws SQLException {
        int idx = 1;
        if (motif != null) {
            ps.setString(idx++, motif);
            ps.setString(idx++, motif);
            ps.setString(idx++, motif);
        }
        if (filiereId != null) {
            ps.setInt(idx++, filiereId);
        }
        return idx;
    }

    private static void remplirColonnes(PreparedStatement ps, Etudiant e) throws SQLException {
        ps.setString(1, e.getMatricule());
        ps.setString(2, e.getNom());
        ps.setString(3, e.getPrenom());
        ps.setString(4, e.getEmail());
        if (e.getDateNaissance() != null) {
            ps.setDate(5, Date.valueOf(e.getDateNaissance()));
        } else {
            ps.setNull(5, Types.DATE);
        }
        ps.setInt(6, e.getFiliere().getId());
    }

    private static String motif(String motCle) {
        return (motCle == null || motCle.isBlank()) ? null : "%" + motCle.trim().toLowerCase() + "%";
    }

    private static Etudiant map(ResultSet rs) throws SQLException {
        Etudiant e = new Etudiant();
        e.setId(rs.getInt("id"));
        e.setMatricule(rs.getString("matricule"));
        e.setNom(rs.getString("nom"));
        e.setPrenom(rs.getString("prenom"));
        e.setEmail(rs.getString("email"));
        Date dn = rs.getDate("date_naissance");
        if (dn != null) {
            e.setDateNaissance(dn.toLocalDate());
        }
        e.setFiliere(new Filiere(rs.getInt("f_id"), rs.getString("f_code"), rs.getString("f_libelle")));
        return e;
    }
}
