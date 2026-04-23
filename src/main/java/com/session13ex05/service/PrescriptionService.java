package com.session13ex05.service;

import com.session13ex05.model.Prescription;
import com.session13ex05.repository.PrescriptionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public List<Prescription> findAllWithDetails() {
        return prescriptionRepository.findAllWithDetails();
    }

    public List<Prescription> findByPatientCode(String patientCode) {
        return prescriptionRepository.findByPatientCode(patientCode);
    }

    public void save(Prescription prescription) {
        prescriptionRepository.save(prescription);
    }

    public Prescription findById(Long id) {
        return prescriptionRepository.findById(id);
    }

    public void delete(Long id) {
        prescriptionRepository.delete(id);
    }
}
