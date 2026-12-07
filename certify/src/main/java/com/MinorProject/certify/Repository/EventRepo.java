package com.MinorProject.certify.Repository;

import com.MinorProject.certify.Model.PortalEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface EventRepo extends JpaRepository<PortalEvent, Integer> {

    // Events from the given day onwards, earliest first.
    List<PortalEvent> findByEventDateGreaterThanEqualOrderByEventDateAsc(LocalDate from);

    List<PortalEvent> findAllByOrderByEventDateDesc();
}
