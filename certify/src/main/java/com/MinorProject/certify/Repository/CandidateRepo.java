package com.MinorProject.certify.Repository;

import com.MinorProject.certify.Model.Candidate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CandidateRepo extends JpaRepository<Candidate , Integer> {

    // Finds candidates by email, ignoring upper/lower case.
    @Query("SELECT c FROM Candidate c WHERE LOWER(c.eMail) = LOWER(:email) ORDER BY c.id")
    List<Candidate> findAllByEmailIgnoreCase(@Param("email") String email);

    // Returns the first match, or null when nobody has that email.
    default Candidate findByEmail(String email) {
        List<Candidate> found = findAllByEmailIgnoreCase(email);
        return found.isEmpty() ? null : found.get(0);
    }

    // Highest id in use. The service adds 1 to get the next free id.
    // (Better for a real project: use AUTO_INCREMENT ids. See the README.)
    @Query("SELECT COALESCE(MAX(c.id), 0) FROM Candidate c")
    int findMaxId();
}
