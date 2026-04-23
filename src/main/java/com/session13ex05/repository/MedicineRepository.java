package com.session13ex05.repository;

import com.session13ex05.model.Medicine;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class MedicineRepository {

    @Autowired
    private SessionFactory sessionFactory;

    public List<Medicine> findAll() {
        Session session = sessionFactory.getCurrentSession();
        return session.createQuery("FROM Medicine", Medicine.class).getResultList();
    }

    public Medicine findById(Long id) {
        Session session = sessionFactory.getCurrentSession();
        return session.get(Medicine.class, id);
    }

    public void save(Medicine medicine) {
        Session session = sessionFactory.getCurrentSession();
        session.merge(medicine);
    }

    public void delete(Long id) {
        Session session = sessionFactory.getCurrentSession();
        Medicine medicine = session.get(Medicine.class, id);
        if (medicine != null) {
            session.remove(medicine);
        }
    }
}
