package com.session13ex05.repository;

import com.session13ex05.model.Prescription;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class PrescriptionRepository {

    @Autowired
    private SessionFactory sessionFactory;

    // Lấy tất cả và fetch luôn details để Thymeleaf không bị lỗi Lazy
    public List<Prescription> findAllWithDetails() {
        Session session = sessionFactory.getCurrentSession();
        String hql = "SELECT DISTINCT p FROM Prescription p LEFT JOIN FETCH p.details";
        return session.createQuery(hql, Prescription.class).getResultList();
    }

    // Tìm kiếm theo mã bệnh nhân (tương đối)
    public List<Prescription> findByPatientCode(String patientCode) {
        Session session = sessionFactory.getCurrentSession();
        String hql = "SELECT DISTINCT p FROM Prescription p LEFT JOIN FETCH p.details WHERE p.patientCode LIKE :code";
        Query<Prescription> query = session.createQuery(hql, Prescription.class);
        query.setParameter("code", "%" + patientCode + "%");
        return query.getResultList();
    }

    // Lưu Đơn thuốc (Cascade.ALL sẽ tự động lưu các details bên trong)
    public void save(Prescription prescription) {
        Session session = sessionFactory.getCurrentSession();
        session.merge(prescription);
    }

    // Tìm theo ID
    public Prescription findById(Long id) {
        Session session = sessionFactory.getCurrentSession();
        String hql = "SELECT DISTINCT p FROM Prescription p LEFT JOIN FETCH p.details WHERE p.id = :id";
        return session.createQuery(hql, Prescription.class)
                .setParameter("id", id)
                .uniqueResult();
    }

    // Xóa Đơn thuốc
    public void delete(Long id) {
        Session session = sessionFactory.getCurrentSession();
        Prescription prescription = session.get(Prescription.class, id);
        if (prescription != null) {
            session.remove(prescription);
        }
    }
}
