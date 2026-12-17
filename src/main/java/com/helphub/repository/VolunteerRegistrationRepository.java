package com.helphub.repository;

import com.helphub.model.VolunteerRegistration;
import com.helphub.model.VolunteerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VolunteerRegistrationRepository extends JpaRepository<VolunteerRegistration, Long> {
    long countByNeedIdAndStatus(Long needId, VolunteerStatus status);
    Optional<VolunteerRegistration> findByNeedIdAndVolunteerId(Long needId, Long volunteerId);
    List<VolunteerRegistration> findByNeedIdOrderByCreatedAtDesc(Long needId);
    List<VolunteerRegistration> findByVolunteerIdOrderByCreatedAtDesc(Long volunteerId);
    List<VolunteerRegistration> findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(Long organisationId, VolunteerStatus status);
    void deleteByNeedId(Long needId);
}
