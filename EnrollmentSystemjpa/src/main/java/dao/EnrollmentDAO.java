package dao;

import config.JPAUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.NoResultException;
import jakarta.persistence.TypedQuery;
import models.Enrollment;

import java.util.List;

public class EnrollmentDAO {

    // CREATE
    public boolean addEnrollment(Enrollment e) {
        if (isDuplicate(e.getStudentId(), e.getCourseId(), 0)) {
            return false;
        }

        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.persist(e);
            tx.commit();
            return true;
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    // READ
    public List<Enrollment> getAllEnrollments() {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Enrollment> query =
                    em.createQuery("SELECT e FROM Enrollment e ORDER BY e.id", Enrollment.class);
            return query.getResultList();
        } finally {
            em.close();
        }
    }

    // UPDATE
    public boolean updateEnrollment(Enrollment e) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            em.merge(e);
            tx.commit();
            return true;
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    // DELETE
    public boolean deleteEnrollment(int id) {
        EntityManager em = JPAUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();
        try {
            tx.begin();
            Enrollment e = em.find(Enrollment.class, id);
            if (e != null) {
                em.remove(e);
            }
            tx.commit();
            return true;
        } catch (Exception ex) {
            if (tx.isActive()) tx.rollback();
            ex.printStackTrace();
            return false;
        } finally {
            em.close();
        }
    }

    // DUPLICATE CHECK (excludeId = 0 when adding a new record)
    public boolean isDuplicate(String studentId, String courseId, int excludeId) {
        EntityManager em = JPAUtil.getEntityManager();
        try {
            TypedQuery<Long> query = em.createQuery(
                "SELECT COUNT(e) FROM Enrollment e " +
                "WHERE e.studentId = :studentId AND e.courseId = :courseId AND e.id <> :excludeId",
                Long.class);
            query.setParameter("studentId", studentId);
            query.setParameter("courseId", courseId);
            query.setParameter("excludeId", excludeId);

            Long count = query.getSingleResult();
            return count != null && count > 0;
        } catch (NoResultException ex) {
            return false;
        } finally {
            em.close();
        }
    }
}
