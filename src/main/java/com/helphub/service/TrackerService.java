package com.helphub.service;

import com.helphub.model.ContributionStatus;
import com.helphub.model.Need;
import com.helphub.model.VolunteerStatus;
import com.helphub.repository.ItemDonationRepository;
import com.helphub.repository.MoneyDonationRepository;
import com.helphub.repository.VolunteerRegistrationRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;

/** Need Fulfilment Tracker: calculates progress from the real database records every time. */
@Service
public class TrackerService {
    private final MoneyDonationRepository money;
    private final ItemDonationRepository items;
    private final VolunteerRegistrationRepository volunteers;

    public TrackerService(MoneyDonationRepository money, ItemDonationRepository items,
                          VolunteerRegistrationRepository volunteers) {
        this.money = money;
        this.items = items;
        this.volunteers = volunteers;
    }

    public NeedProgress progressFor(Need need) {
        Long id = need.getId();
        return new NeedProgress(
                need.getItemName(),
                need.getTargetAmount(),
                zero(money.sumAmount(id, ContributionStatus.RECEIVED)),
                zero(money.sumAmount(id, ContributionStatus.PLEDGED)),
                need.getTargetQuantity(),
                zero(items.sumQuantity(id, ContributionStatus.RECEIVED)),
                zero(items.sumQuantity(id, ContributionStatus.PLEDGED)),
                need.getVolunteersNeeded(),
                volunteers.countByNeedIdAndStatus(id, VolunteerStatus.CONFIRMED),
                volunteers.countByNeedIdAndStatus(id, VolunteerStatus.REGISTERED));
    }

    public NeedRow row(Need need) {
        return new NeedRow(need, progressFor(need));
    }

    public List<NeedRow> rows(List<Need> needs) {
        List<NeedRow> result = new ArrayList<>();
        for (Need need : needs) {
            result.add(row(need));
        }
        return result;
    }

    private static long zero(Long value) { return value == null ? 0 : value; }
}
