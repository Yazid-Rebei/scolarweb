package com.ecole.scolarweb.dao.hibernate;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.UtilisateurDAO;
import com.ecole.scolarweb.model.Utilisateur;
import com.ecole.scolarweb.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class UtilisateurDAOHibernate implements UtilisateurDAO {

    private final SessionFactory sf = HibernateUtil.getSessionFactory();

    @Override
    public Optional<Utilisateur> findByLogin(String login) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select u from Utilisateur u where u.login = :login",
                            Utilisateur.class)
                    .setParameter("login", login)
                    .uniqueResultOptional();
        }
    }

    @Override
    public Optional<Utilisateur> findById(int id) {
        try (Session s = sf.openSession()) {
            return Optional.ofNullable(s.get(Utilisateur.class, id));
        }
    }

    @Override
    public List<Utilisateur> findByRole(String role) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select u from Utilisateur u where u.role = :role order by u.nomComplet",
                            Utilisateur.class)
                    .setParameter("role", role)
                    .getResultList();
        }
    }

    @Override
    public List<Utilisateur> findAll() {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select u from Utilisateur u order by u.role, u.nomComplet",
                            Utilisateur.class)
                    .getResultList();
        }
    }

    @Override
    public Utilisateur save(Utilisateur u) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Utilisateur resultat;
                if (u.getId() == 0) {
                    s.persist(u);
                    resultat = u;
                } else {
                    resultat = s.merge(u);
                }
                tx.commit();
                return resultat;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de l'enregistrement de l'utilisateur", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Utilisateur u = s.get(Utilisateur.class, id);
                if (u == null) {
                    tx.commit();
                    return false;
                }
                s.remove(u);
                tx.commit();
                return true;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de la suppression de l'utilisateur", ex);
            }
        }
    }

    @Override
    public boolean loginExiste(String login, int idExclu) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(u) from Utilisateur u where lower(u.login) = lower(:l) and u.id <> :id",
                            Long.class)
                    .setParameter("l", login)
                    .setParameter("id", idExclu)
                    .getSingleResult() > 0;
        }
    }

    @Override
    public boolean updateMotDePasse(int id, String motDePasseHash) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Utilisateur u = s.get(Utilisateur.class, id);
                if (u == null) {
                    tx.commit();
                    return false;
                }
                u.setMotDePasse(motDePasseHash);
                tx.commit();
                return true;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de la mise à jour du mot de passe", ex);
            }
        }
    }
}
