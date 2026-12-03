package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.UtilisateurDAO;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAOJdbc implements UtilisateurDAO {

    private static final String COLONNES = "id, login, mot_de_passe, nom_complet, role";

    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE login = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche de l'utilisateur par login", ex);
        }
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche de l'utilisateur id=" + id, ex);
        }
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        String sql = "SELECT " + COLONNES + " FROM utilisateur WHERE role = ? ORDER BY nom_complet";
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, role);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(map(rs));
                }
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche des utilisateurs par rôle", ex);
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        String sql = "SELECT " + COLONNES + " FROM utilisateur ORDER BY role, nom_complet";
        List<Utilisateur> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des utilisateurs", ex);
        }
    }

    @Override
    public Utilisateur save(Utilisateur u) {
        if (u.getId() == 0) {
            String sql = "INSERT INTO utilisateur (login, mot_de_passe, nom_complet, role) VALUES (?, ?, ?, ?)";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, u.getLogin());
                ps.setString(2, u.getMotDePasse());
                ps.setString(3, u.getNomComplet());
                ps.setString(4, u.getRole());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        u.setId(keys.getInt(1));
                    }
                }
                return u;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de la création de l'utilisateur", ex);
            }
        } else {
            String sql = "UPDATE utilisateur SET login = ?, mot_de_passe = ?, nom_complet = ?, role = ? WHERE id = ?";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, u.getLogin());
                ps.setString(2, u.getMotDePasse());
                ps.setString(3, u.getNomComplet());
                ps.setString(4, u.getRole());
                ps.setInt(5, u.getId());
                ps.executeUpdate();
                return u;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de la mise à jour de l'utilisateur", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM utilisateur WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression de l'utilisateur", ex);
        }
    }

    @Override
    public boolean loginExiste(String login, int idExclu) {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE LOWER(login) = LOWER(?) AND id <> ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la vérification du login", ex);
        }
    }

    @Override
    public boolean updateMotDePasse(int id, String motDePasseHash) {
        String sql = "UPDATE utilisateur SET mot_de_passe = ? WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, motDePasseHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du changement de mot de passe", ex);
        }
    }

    private static Utilisateur map(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getInt("id"));
        u.setLogin(rs.getString("login"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setNomComplet(rs.getString("nom_complet"));
        u.setRole(rs.getString("role"));
        return u;
    }
}
