package com.ecole.scolarweb.dao.jdbc;

import com.ecole.scolarweb.dao.UtilisateurDAO;
import com.ecole.scolarweb.model.Utilisateur;
import java.util.List;
import java.util.Optional;

public class UtilisateurDAOJdbc implements UtilisateurDAO {
    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public List<Utilisateur> findAll() {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public Utilisateur save(Utilisateur u) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean delete(int id) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean loginExiste(String login, int idExclu) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }

    @Override
    public boolean updateMotDePasse(int id, String motDePasseHash) {
        throw new UnsupportedOperationException("À implémenter à l'étape 3");
    }
}
