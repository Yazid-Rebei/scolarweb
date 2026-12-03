package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.ModuleDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.model.Module;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ModuleDAOJdbc implements ModuleDAO {

    private static final String SELECT_BASE =
            "SELECT m.id, m.code, m.intitule, m.coefficient, "
          + "f.id AS f_id, f.code AS f_code, f.libelle AS f_libelle, "
          + "u.id AS u_id, u.login AS u_login, u.nom_complet AS u_nom, u.role AS u_role "
          + "FROM module m "
          + "JOIN filiere f ON m.filiere_id = f.id "
          + "LEFT JOIN utilisateur u ON m.enseignant_id = u.id";

    @Override
    public List<Module> findAll() {
        String sql = SELECT_BASE + " ORDER BY f.code, m.code";
        List<Module> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des modules", ex);
        }
    }

    @Override
    public List<Module> findByFiliere(int filiereId) {
        String sql = SELECT_BASE + " WHERE m.filiere_id = ? ORDER BY m.code";
        List<Module> liste = new ArrayList<>();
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
            throw new DAOException("Erreur lors de la lecture des modules de la filière", ex);
        }
    }

    @Override
    public List<Module> findByEnseignant(int enseignantId) {
        String sql = SELECT_BASE + " WHERE m.enseignant_id = ? ORDER BY m.code";
        List<Module> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, enseignantId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des modules de l'enseignant", ex);
        }
    }

    @Override
    public Optional<Module> findById(int id) {
        String sql = SELECT_BASE + " WHERE m.id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche du module id=" + id, ex);
        }
    }

    @Override
    public Module save(Module m) {
        if (m.getId() == 0) {
            String sql = "INSERT INTO module (code, intitule, coefficient, filiere_id, enseignant_id) "
                       + "VALUES (?, ?, ?, ?, ?)";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                remplirColonnes(ps, m);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        m.setId(keys.getInt(1));
                    }
                }
                return m;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de l'insertion du module", ex);
            }
        } else {
            String sql = "UPDATE module SET code = ?, intitule = ?, coefficient = ?, "
                       + "filiere_id = ?, enseignant_id = ? WHERE id = ?";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                remplirColonnes(ps, m);
                ps.setInt(6, m.getId());
                ps.executeUpdate();
                return m;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de la mise à jour du module", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM module WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression du module", ex);
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        String sql = "SELECT COUNT(*) FROM module WHERE UPPER(code) = UPPER(?) AND id <> ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la vérification du code module", ex);
        }
    }

    private static void remplirColonnes(PreparedStatement ps, Module m) throws SQLException {
        ps.setString(1, m.getCode());
        ps.setString(2, m.getIntitule());
        ps.setInt(3, m.getCoefficient());
        ps.setInt(4, m.getFiliere().getId());
        if (m.getEnseignant() != null && m.getEnseignant().getId() > 0) {
            ps.setInt(5, m.getEnseignant().getId());
        } else {
            ps.setNull(5, Types.INTEGER);
        }
    }

    private static Module map(ResultSet rs) throws SQLException {
        Module m = new Module();
        m.setId(rs.getInt("id"));
        m.setCode(rs.getString("code"));
        m.setIntitule(rs.getString("intitule"));
        m.setCoefficient(rs.getInt("coefficient"));
        m.setFiliere(new Filiere(rs.getInt("f_id"), rs.getString("f_code"), rs.getString("f_libelle")));
        int ensId = rs.getInt("u_id");
        if (!rs.wasNull()) {
            m.setEnseignant(new Utilisateur(ensId, rs.getString("u_login"),
                    rs.getString("u_nom"), rs.getString("u_role")));
        }
        return m;
    }
}
