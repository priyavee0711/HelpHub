package com.helphub.web;

import com.helphub.model.*;
import com.helphub.repository.*;
import com.helphub.service.NeedProgress;
import com.helphub.service.NeedRow;
import com.helphub.service.Stat;
import com.helphub.service.TrackerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.*;

/** One dashboard page, with different content for each role. */
@Controller
public class DashboardController {
    private final NeedRepository needs;
    private final MoneyDonationRepository money;
    private final ItemDonationRepository items;
    private final VolunteerRegistrationRepository volunteers;
    private final TrackerService tracker;

    public DashboardController(NeedRepository needs, MoneyDonationRepository money, ItemDonationRepository items,
                               VolunteerRegistrationRepository volunteers, TrackerService tracker) {
        this.needs = needs;
        this.money = money;
        this.items = items;
        this.volunteers = volunteers;
        this.tracker = tracker;
    }

    @GetMapping("/dashboard")
    public String dashboard(HttpSession session, Model model) {
        Role role = Auth.role(session);
        Long userId = Auth.userId(session);
        model.addAttribute("roleName", role.name());

        List<Stat> stats = new ArrayList<>();
        if (role == Role.ORGANISATION) {
            organisation(userId, model, stats);
        } else if (role == Role.DONOR) {
            donor(userId, model, stats);
        } else {
            volunteer(userId, model, stats);
        }
        model.addAttribute("stats", stats);
        return "dashboard";
    }

    // ---------- Organisation ----------
    private void organisation(Long userId, Model model, List<Stat> stats) {
        List<NeedRow> myRows = tracker.rows(needs.findByOrganisationIdOrderByCreatedAtDesc(userId));
        List<MoneyDonation> pendingMoney =
                money.findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(userId, ContributionStatus.PLEDGED);
        List<ItemDonation> pendingItems =
                items.findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(userId, ContributionStatus.PLEDGED);
        List<VolunteerRegistration> pendingVolunteers =
                volunteers.findByNeedOrganisationIdAndStatusOrderByCreatedAtDesc(userId, VolunteerStatus.REGISTERED);

        long moneyReceived = 0, itemsReceived = 0, volunteersConfirmed = 0;
        for (NeedRow row : myRows) {
            NeedProgress p = row.getProgress();
            moneyReceived += p.getMoneyReceived();
            itemsReceived += p.getItemReceived();
            volunteersConfirmed += p.getVolConfirmed();
        }
        int waiting = pendingMoney.size() + pendingItems.size() + pendingVolunteers.size();

        stats.add(new Stat("Needs posted", String.valueOf(myRows.size()), "by your organisation"));
        stats.add(new Stat("Money received", "₹" + String.format(Locale.US, "%,d", moneyReceived), "confirmed by you"));
        stats.add(new Stat("Items received", String.valueOf(itemsReceived), "confirmed by you"));
        stats.add(new Stat("Volunteers confirmed", String.valueOf(volunteersConfirmed), "counted"));
        stats.add(new Stat("Awaiting your confirmation", String.valueOf(waiting), "pledges and sign-ups"));

        model.addAttribute("trackerRows", myRows);
        model.addAttribute("pendingMoney", pendingMoney);
        model.addAttribute("pendingItems", pendingItems);
        model.addAttribute("pendingVolunteers", pendingVolunteers);
    }

    // ---------- Donor ----------
    private void donor(Long userId, Model model, List<Stat> stats) {
        List<MoneyDonation> myMoney = money.findByDonorIdOrderByCreatedAtDesc(userId);
        List<ItemDonation> myItems = items.findByDonorIdOrderByCreatedAtDesc(userId);

        long moneyReceived = 0, moneyPledged = 0, itemsReceived = 0, itemsPledged = 0;
        Set<Long> needIds = new LinkedHashSet<>();
        for (MoneyDonation d : myMoney) {
            needIds.add(d.getNeed().getId());
            if (d.getStatus() == ContributionStatus.RECEIVED) moneyReceived += d.getAmount();
            if (d.getStatus() == ContributionStatus.PLEDGED) moneyPledged += d.getAmount();
        }
        for (ItemDonation d : myItems) {
            needIds.add(d.getNeed().getId());
            if (d.getStatus() == ContributionStatus.RECEIVED) itemsReceived += d.getQuantity();
            if (d.getStatus() == ContributionStatus.PLEDGED) itemsPledged += d.getQuantity();
        }

        stats.add(new Stat("Money received", "₹" + String.format(Locale.US, "%,d", moneyReceived), "confirmed by organisations"));
        stats.add(new Stat("Money pledged", "₹" + String.format(Locale.US, "%,d", moneyPledged), "awaiting confirmation"));
        stats.add(new Stat("Items received", String.valueOf(itemsReceived), "confirmed by organisations"));
        stats.add(new Stat("Items pledged", String.valueOf(itemsPledged), "awaiting confirmation"));
        stats.add(new Stat("Needs supported", String.valueOf(needIds.size()), "you contributed to"));

        model.addAttribute("myMoney", myMoney);
        model.addAttribute("myItems", myItems);
        model.addAttribute("trackerRows", tracker.rows(needs.findAllById(needIds)));
        model.addAttribute("communityRows", openNeeds(6, "money-or-items"));
    }

    // ---------- Volunteer ----------
    private void volunteer(Long userId, Model model, List<Stat> stats) {
        List<VolunteerRegistration> myRegs = volunteers.findByVolunteerIdOrderByCreatedAtDesc(userId);

        long confirmed = 0, waiting = 0;
        Set<Long> needIds = new LinkedHashSet<>();
        for (VolunteerRegistration r : myRegs) {
            if (r.getStatus() == VolunteerStatus.CONFIRMED) confirmed++;
            if (r.getStatus() == VolunteerStatus.REGISTERED) waiting++;
            if (r.getStatus() != VolunteerStatus.CANCELLED) needIds.add(r.getNeed().getId());
        }
        stats.add(new Stat("Confirmed", String.valueOf(confirmed), "places confirmed"));
        stats.add(new Stat("Waiting", String.valueOf(waiting), "awaiting organisation"));
        stats.add(new Stat("Registrations", String.valueOf(myRegs.size()), "in total"));

        model.addAttribute("myRegs", myRegs);
        model.addAttribute("trackerRows", tracker.rows(needs.findAllById(needIds)));
        model.addAttribute("communityRows", openNeeds(6, "volunteers"));
    }

    /** The newest needs that have not passed their deadline, filtered by the kind of help. */
    private List<NeedRow> openNeeds(int limit, String kind) {
        List<Need> result = new ArrayList<>();
        for (Need n : needs.findAllByOrderByCreatedAtDesc()) {
            if (n.isPastDeadline()) continue;
            boolean wanted = kind.equals("volunteers") ? n.needsVolunteers() : (n.needsMoney() || n.needsItems());
            if (wanted) result.add(n);
            if (result.size() == limit) break;
        }
        return tracker.rows(result);
    }
}
