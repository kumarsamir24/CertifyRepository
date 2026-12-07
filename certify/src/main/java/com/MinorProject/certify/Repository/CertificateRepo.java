package com.MinorProject.certify.Repository;

import com.MinorProject.certify.Model.CandidateCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CertificateRepo extends JpaRepository<CandidateCertificate, Integer> {

    List<CandidateCertificate> findByCandidateId(int candidateId);

    long countByStatus(String status);
}
