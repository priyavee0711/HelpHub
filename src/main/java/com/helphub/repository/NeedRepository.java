package com.helphub.repository;

import com.helphub.model.Need;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NeedRepository extends JpaRepository<Need, Long> {
    List<Need> findAllByOrderByCreatedAtDesc();
    List<Need> findByOrganisationIdOrderByCreatedAtDesc(Long organisationId);
}
