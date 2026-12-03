package com.ecole.scolarweb.dao.hibernate;

import com.ecole.scolarweb.dao.DAOException;
import com.ecole.scolarweb.dao.EtudiantDAO;
import com.ecole.scolarweb.model.Etudiant;
import com.ecole.scolarweb.model.Filiere;
import com.ecole.scolarweb.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;

public class EtudiantDAOHibernate implements EtudiantDAO {

    private final SessionFactory sf = HibernateUtil.getSessionFactory();

    // Clause commune à rechercher et compter. Les paramètres nuls désactivent le filtre.
    private static final String FILTRE =
            " where (:mc is null or lower(e.nom) like :mc or lower(e.prenom) like :mc"
          + " or lower(e.matricule) like :mc)"
          + " and (:fid is null or e.filiere.id = :fid)";

    @Override
    public List<Etudiant> rechercher(String motCle, Integer filiereId, int offset, int limite) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select e from Etudiant e join fetch e.filiere" + FILTRE
                          + " order by e.nom, e.prenom", Etudiant.class)
                    .setParameter("mc", motif(motCle))
                    .setParameter("fid", filiereId)
                    .setFirstResult(offset) // équivalent de OFFSET
                    .setMaxResults(limite)  // équivalent de LIMIT
                    .getResultList();
        }
    }

    @Override
    public long compter(String motCle, Integer filiereId) {
        try (Session s = sf.openSession()) {
            return s.createQuery("select count(e) from Etudiant e" + FILTRE, Long.class)
                    .setParameter("mc", motif(motCle))
                    .setParameter("fid", filiereId)
                    .getSingleResult();
        }
    }

    @Override
    public List<Etudiant> findByFiliere(int filiereId) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select e from Etudiant e join fetch e.filiere "
                          + "where e.filiere.id = :fid order by e.nom, e.prenom",
                            Etudiant.class)
                    .setParameter("fid", filiereId)
                    .getResultList();
        }
    }

    @Override
    public Optional<Etudiant> findById(int id) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select e from Etudiant e join fetch e.filiere where e.id = :id",
                            Etudiant.class)
                    .setParameter("id", id)
                    .uniqueResultOptional();
        }
    }

    @Override
    public Etudiant save(Etudiant e) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                if (e.getFiliere() != null && e.getFiliere().getId() > 0) {
                    e.setFiliere(s.getReference(Filiere.class, e.getFiliere().getId()));
                }
                Etudiant resultat;
                if (e.getId() == 0) {
                    s.persist(e); // INSERT ; l'id généré est placé dans e
                    resultat = e;
                } else {
                    resultat = s.merge(e); // UPDATE à partir d'un objet détaché
                }
                tx.commit();
                return resultat;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de l'enregistrement de l'étudiant", ex);
            }
        }
    }

    @Override
    public boolean delete(int id) {
        try (Session s = sf.openSession()) {
            Transaction tx = s.beginTransaction();
            try {
                Etudiant e = s.get(Etudiant.class, id);
                if (e == null) {
                    tx.commit();
                    return false;
                }
                s.remove(e);
                tx.commit();
                return true;
            } catch (RuntimeException ex) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw new DAOException("Erreur lors de la suppression de l'étudiant", ex);
            }
        }
    }

    @Override
    public boolean matriculeExiste(String matricule, int idExclu) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(e) from Etudiant e where lower(e.matricule) = lower(:m) and e.id <> :id",
                            Long.class)
                    .setParameter("m", matricule)
                    .setParameter("id", idExclu)
                    .getSingleResult() > 0;
        }
    }

    @Override
    public boolean emailExiste(String email, int idExclu) {
        try (Session s = sf.openSession()) {
            return s.createQuery(
                            "select count(e) from Etudiant e where lower(e.email) = lower(:em) and e.id <> :id",
                            Long.class)
                    .setParameter("em", email)
                    .setParameter("id", idExclu)
                    .getSingleResult() > 0;
        }
    }

    private static String motif(String motCle) {
        return (motCle == null || motCle.isBlank()) ? null : "%" + motCle.trim().toLowerCase() + "%";
    }
}
