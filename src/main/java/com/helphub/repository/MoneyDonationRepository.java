package com.helphub.repository;

import com.helphub.model.ContributionStatus;
import com.helphub.model.MoneyDonation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface MoneyDonationRepository extends JpaRepository<MoneyDonation, Long> {

    /** Sum of amounts for one need with one status (null when there are no rows). */
    @Query("select sum(m.amount) from MoneyDonation m where m.need.id = :needId and m.status = :status")
    Long sumAmount(@Param("needId") Long needId, @Param("status") ContributionStatus status);

    List<MoneyDonation> findByNeedIdOrderByCreatedAtDesc(Long needId);
    List<MoneyDonation> findByNeedIdAndDonorIdOrderByCreatedAtDesc(Long needId, Long donorId);
    List<MoneyDonation> findByDonorIdOrderByCreatedAtDesc(Long donorId);
    List<MoneyDonation> findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(Long organisationId, ContributionStatus status);
    void deleteByNeedId(Long needId);
}
