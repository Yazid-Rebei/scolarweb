package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class FiliereDAOJdbc implements FiliereDAO {

    @Override
    public List<Filiere> findAll() {
        String sql = "SELECT id, code, libelle FROM filiere ORDER BY code";
        List<Filiere> liste = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(map(rs));
            }
            return liste;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la lecture des filières", ex);
        }
    }

    @Override
    public Optional<Filiere> findById(int id) {
        String sql = "SELECT id, code, libelle FROM filiere WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la recherche de la filière id=" + id, ex);
        }
    }

    @Override
    public Filiere save(Filiere f) {
        if (f.getId() == 0) {
            String sql = "INSERT INTO filiere (code, libelle) VALUES (?, ?)";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, f.getCode());
                ps.setString(2, f.getLibelle());
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        f.setId(keys.getInt(1));
                    }
                }
                return f;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de l'insertion de la filière", ex);
            }
        } else {
            String sql = "UPDATE filiere SET code = ?, libelle = ? WHERE id = ?";
            try (Connection cn = ConnectionFactory.getConnection();
                 PreparedStatement ps = cn.prepareStatement(sql)) {
                ps.setString(1, f.getCode());
                ps.setString(2, f.getLibelle());
                ps.setInt(3, f.getId());
                ps.executeUpdate();
                return f;
            } catch (SQLException ex) {
                throw new DAOException("Erreur lors de la mise à jour de la filière", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        String sql = "DELETE FROM filiere WHERE id = ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la suppression de la filière", ex);
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        String sql = "SELECT COUNT(*) FROM filiere WHERE UPPER(code) = UPPER(?) AND id <> ?";
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getLong(1) > 0;
            }
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors de la vérification du code filière", ex);
        }
    }

    @Override
    public List<Object[]> compterEtudiantsParFiliere() {
        String sql = "SELECT f.code, f.libelle, COUNT(e.id) "
                   + "FROM filiere f LEFT JOIN etudiant e ON e.filiere_id = f.id "
                   + "GROUP BY f.id, f.code, f.libelle ORDER BY f.code";
        List<Object[]> resultats = new ArrayList<>();
        try (Connection cn = ConnectionFactory.getConnection();
             PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultats.add(new Object[]{
                    rs.getString(1),
                    rs.getString(2),
                    rs.getLong(3)
                });
            }
            return resultats;
        } catch (SQLException ex) {
            throw new DAOException("Erreur lors du comptage des étudiants par filière", ex);
        }
    }

    private static Filiere map(ResultSet rs) throws SQLException {
        return new Filiere(rs.getInt("id"), rs.getString("code"), rs.getString("libelle"));
    }
}
