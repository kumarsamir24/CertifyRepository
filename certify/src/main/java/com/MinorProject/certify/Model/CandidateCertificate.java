package com.MinorProject.certify.Model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.NoArgsConstructor;

/** One certificate that a candidate added. The status is VERIFIED, PENDING or REJECTED. */
@Data
@NoArgsConstructor
@Entity
public class CandidateCertificate {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private int candidateId;       // which candidate owns this certificate
    private String title;
    private String issuer;
    private String credentialId;
    private int issueYear;
    private String status;
    private String note;
}
