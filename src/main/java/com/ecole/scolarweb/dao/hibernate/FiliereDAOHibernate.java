package com.ecole.scolarweb.dao.hibernate;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.FiliereDAO;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class FiliereDAOHibernate implements FiliereDAO {

    private final SessionFactory sf = HibernateUtil.getSessionFactory();

    @Override
    public List<Filiere> findAll() {
        try (Session s = sf.openSession()) {
            return s.createQuery("select f from Filiere f order by f.code", Filiere.class)
                    .getResultList();
        }
    }

    @Override
    public Optional<Filiere> findById(int id) {
        try (Session s = sf.openSession()) {
            return Optional.ofNullable(s.get(Filiere.class, id));
        }
    }

    @Override
    public Filiere save(Filiere f) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Filiere resultat;
                if (f.getId() == 0) {
                    s.persist(f);
                    resultat = f;
                } else {
                    resultat = s.merge(f);
                }
                tx.commit();
                return resultat;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de l'enregistrement de la filière", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Filiere f = s.get(Filiere.class, id);
                if (f == null) {
                    tx.commit();
                    return false;
                }
                s.remove(f);
                tx.commit();
                return true;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de la suppression de la filière", ex);
            }
        }
    }

    @Override
    public boolean codeExiste(String code, int idExclu) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(f) from Filiere f where lower(f.code) = lower(:c) and f.id <> :id",
                            Long.class)
                    .setParameter("c", code)
                    .setParameter("id", idExclu)
                    .getSingleResult() > 0;
        }
    }

    @Override
    public List<Object[]> compterEtudiantsParFiliere() {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select f.code, f.libelle, count(e) "
                          + "from Filiere f left join Etudiant e on e.filiere = f "
                          + "group by f.id, f.code, f.libelle order by f.code",
                            Object[].class)
                    .getResultList();
        }
    }
}
