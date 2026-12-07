package com.MinorProject.certify.Repository;

import com.MinorProject.certify.Model.JobPost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface JobPostRepo extends JpaRepository<JobPost , Integer> {

    List<JobPost> findByPostName(String postName);

    // Highest job id in use. The service adds 1 to get the next free id.
    @Query("SELECT COALESCE(MAX(j.jobPostId), 0) FROM JobPost j")
    int findMaxId();
}
