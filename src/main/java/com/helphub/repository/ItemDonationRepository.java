package com.helphub.repository;

import com.helphub.model.ContributionStatus;
import com.helphub.model.ItemDonation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface ItemDonationRepository extends JpaRepository<ItemDonation, Long> {

    /** Total quantity for one need with one status (null when there are no rows). */
    @Query("select sum(i.quantity) from ItemDonation i where i.need.id = :needId and i.status = :status")
    Long sumQuantity(@Param("needId") Long needId, @Param("status") ContributionStatus status);

    List<ItemDonation> findByNeedIdOrderByCreatedAtDesc(Long needId);
    List<ItemDonation> findByNeedIdAndDonorIdOrderByCreatedAtDesc(Long needId, Long donorId);
    List<ItemDonation> findByDonorIdOrderByCreatedAtDesc(Long donorId);
    List<ItemDonation> findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(Long organisationId, ContributionStatus status);
    void deleteByNeedId(Long needId);
}
