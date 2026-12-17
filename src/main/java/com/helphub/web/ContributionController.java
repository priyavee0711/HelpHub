package com.helphub.web;

import com.helphub.model.*;
import com.helphub.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Money donations, item donations and volunteer registrations.
 * Donors/volunteers create records; the owning organisation confirms that they were received.
 */
@Controller
public class ContributionController {
    private final NeedRepository needs;
    private final UserRepository users;
    private final MoneyDonationRepository money;
    private final ItemDonationRepository items;
    private final VolunteerRegistrationRepository volunteers;

    public ContributionController(NeedRepository needs, UserRepository users, MoneyDonationRepository money,
                                  ItemDonationRepository items, VolunteerRegistrationRepository volunteers) {
        this.needs = needs;
        this.users = users;
        this.money = money;
        this.items = items;
        this.volunteers = volunteers;
    }

    // ================= Creating contributions =================

    @PostMapping("/needs/{id}/money")
    public String donateMoney(@PathVariable Long id,
                              @RequestParam(defaultValue = "") String amount,
                              @RequestParam(defaultValue = "") String note,
                              HttpSession session, RedirectAttributes redirect) {
        Auth.requireRole(session, Role.DONOR);
        Need need = findNeed(id);
        String problem = null;
        long value = 0;

        if (!need.needsMoney()) problem = "This need is not asking for money.";
        else if (need.isPastDeadline()) problem = "This need has passed its deadline.";
        else {
            try {
                value = Long.parseLong(amount.trim());
                if (value < 1 || value > 10_000_000L) problem = "Amount must be between 1 and 10,000,000 rupees.";
            } catch (NumberFormatException e) {
                problem = "Please enter the amount as a whole number of rupees.";
            }
        }
        if (note.trim().length() > 200) problem = "Note must be at most 200 characters.";

        if (problem != null) {
            redirect.addFlashAttribute("error", problem);
        } else {
            MoneyDonation donation = new MoneyDonation();
            donation.setNeed(need);
            donation.setDonor(currentUser(session));
            donation.setAmount(value);
            donation.setNote(note.trim());
            money.save(donation); // status starts as PLEDGED
            redirect.addFlashAttribute("msg", "Contribution recorded as pledged. It counts as received once the organisation confirms it.");
        }
        return "redirect:/needs/" + id;
    }

    @PostMapping("/needs/{id}/items")
    public String donateItems(@PathVariable Long id,
                              @RequestParam(defaultValue = "") String itemName,
                              @RequestParam(defaultValue = "") String quantity,
                              @RequestParam(defaultValue = "") String note,
                              HttpSession session, RedirectAttributes redirect) {
        Auth.requireRole(session, Role.DONOR);
        Need need = findNeed(id);
        String problem = null;
        long value = 0;
        itemName = itemName.trim();

        if (!need.needsItems()) problem = "This need is not asking for physical items.";
        else if (need.isPastDeadline()) problem = "This need has passed its deadline.";
        else if (itemName.isEmpty() || itemName.length() > 60) problem = "Please enter the item (up to 60 characters).";
        else {
            try {
                value = Long.parseLong(quantity.trim());
                if (value < 1 || value > 100_000L) problem = "Quantity must be between 1 and 100,000.";
            } catch (NumberFormatException e) {
                problem = "Quantity must be a whole number.";
            }
        }
        if (note.trim().length() > 200) problem = "Note must be at most 200 characters.";

        if (problem != null) {
            redirect.addFlashAttribute("error", problem);
        } else {
            ItemDonation donation = new ItemDonation();
            donation.setNeed(need);
            donation.setDonor(currentUser(session));
            donation.setItemName(itemName);
            donation.setQuantity((int) value);
            donation.setNote(note.trim());
            items.save(donation); // status starts as PLEDGED
            redirect.addFlashAttribute("msg", "Item pledge recorded. It counts as received once the organisation confirms it.");
        }
        return "redirect:/needs/" + id;
    }

    @PostMapping("/needs/{id}/volunteer")
    public String volunteer(@PathVariable Long id,
                            @RequestParam(defaultValue = "") String message,
                            HttpSession session, RedirectAttributes redirect) {
        Auth.requireRole(session, Role.VOLUNTEER);
        Need need = findNeed(id);
        Long userId = Auth.userId(session);

        if (!need.needsVolunteers()) {
            redirect.addFlashAttribute("error", "This need is not asking for volunteers.");
        } else if (need.isPastDeadline()) {
            redirect.addFlashAttribute("error", "This need has passed its deadline.");
        } else if (message.trim().length() > 200) {
            redirect.addFlashAttribute("error", "Message must be at most 200 characters.");
        } else {
            VolunteerRegistration reg = volunteers.findByNeedIdAndVolunteerId(id, userId).orElse(null);
            if (reg != null && reg.getStatus() != VolunteerStatus.CANCELLED) {
                redirect.addFlashAttribute("error", "You are already registered for this need.");
            } else {
                if (reg == null) {
                    reg = new VolunteerRegistration();
                    reg.setNeed(need);
                    reg.setVolunteer(currentUser(session));
                }
                reg.setMessage(message.trim());
                reg.setStatus(VolunteerStatus.REGISTERED);
                volunteers.save(reg);
                redirect.addFlashAttribute("msg", "You are registered. The organisation will confirm your place.");
            }
        }
        return "redirect:/needs/" + id;
    }

    // ================= Organisation confirms / cancels =================

    @PostMapping("/contributions/money/{id}/received")
    public String moneyReceived(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                                HttpSession session, RedirectAttributes redirect) {
        MoneyDonation d = money.findById(id).orElseThrow(Auth::notFound);
        requireOwner(session, d.getNeed());
        if (d.getStatus() == ContributionStatus.PLEDGED) {
            d.setStatus(ContributionStatus.RECEIVED);
            money.save(d);
            redirect.addFlashAttribute("msg", "Money contribution marked as received.");
        }
        return back(ret, d.getNeed());
    }

    @PostMapping("/contributions/money/{id}/cancel")
    public String moneyCancel(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                              HttpSession session, RedirectAttributes redirect) {
        MoneyDonation d = money.findById(id).orElseThrow(Auth::notFound);
        boolean isDonor = Auth.role(session) == Role.DONOR && d.getDonor().getId().equals(Auth.userId(session));
        if (!isDonor && !Auth.ownsNeed(session, d.getNeed())) throw Auth.forbidden();
        if (d.getStatus() == ContributionStatus.PLEDGED) {
            d.setStatus(ContributionStatus.CANCELLED);
            money.save(d);
            redirect.addFlashAttribute("msg", "Pledge cancelled.");
        }
        return back(ret, d.getNeed());
    }

    @PostMapping("/contributions/items/{id}/received")
    public String itemReceived(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                               HttpSession session, RedirectAttributes redirect) {
        ItemDonation d = items.findById(id).orElseThrow(Auth::notFound);
        requireOwner(session, d.getNeed());
        if (d.getStatus() == ContributionStatus.PLEDGED) {
            d.setStatus(ContributionStatus.RECEIVED);
            items.save(d);
            redirect.addFlashAttribute("msg", "Items marked as received.");
        }
        return back(ret, d.getNeed());
    }

    @PostMapping("/contributions/items/{id}/cancel")
    public String itemCancel(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                             HttpSession session, RedirectAttributes redirect) {
        ItemDonation d = items.findById(id).orElseThrow(Auth::notFound);
        boolean isDonor = Auth.role(session) == Role.DONOR && d.getDonor().getId().equals(Auth.userId(session));
        if (!isDonor && !Auth.ownsNeed(session, d.getNeed())) throw Auth.forbidden();
        if (d.getStatus() == ContributionStatus.PLEDGED) {
            d.setStatus(ContributionStatus.CANCELLED);
            items.save(d);
            redirect.addFlashAttribute("msg", "Pledge cancelled.");
        }
        return back(ret, d.getNeed());
    }

    @PostMapping("/volunteers/{id}/confirm")
    public String volunteerConfirm(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                                   HttpSession session, RedirectAttributes redirect) {
        VolunteerRegistration r = volunteers.findById(id).orElseThrow(Auth::notFound);
        requireOwner(session, r.getNeed());
        if (r.getStatus() == VolunteerStatus.REGISTERED) {
            r.setStatus(VolunteerStatus.CONFIRMED);
            volunteers.save(r);
            redirect.addFlashAttribute("msg", "Volunteer confirmed.");
        }
        return back(ret, r.getNeed());
    }

    @PostMapping("/volunteers/{id}/cancel")
    public String volunteerCancel(@PathVariable Long id, @RequestParam(defaultValue = "need") String ret,
                                  HttpSession session, RedirectAttributes redirect) {
        VolunteerRegistration r = volunteers.findById(id).orElseThrow(Auth::notFound);
        boolean isVolunteer = Auth.role(session) == Role.VOLUNTEER && r.getVolunteer().getId().equals(Auth.userId(session));
        if (!isVolunteer && !Auth.ownsNeed(session, r.getNeed())) throw Auth.forbidden();
        if (r.getStatus() != VolunteerStatus.CANCELLED) {
            r.setStatus(VolunteerStatus.CANCELLED);
            volunteers.save(r);
            redirect.addFlashAttribute("msg", "Registration cancelled.");
        }
        return back(ret, r.getNeed());
    }

    // ================= Helpers =================

    private Need findNeed(Long id) {
        return needs.findById(id).orElseThrow(Auth::notFound);
    }

    private User currentUser(HttpSession session) {
        return users.findById(Auth.userId(session)).orElseThrow(Auth::forbidden);
    }

    /** Only the organisation that owns the need may continue. */
    private void requireOwner(HttpSession session, Need need) {
        if (!Auth.ownsNeed(session, need)) throw Auth.forbidden();
    }

    /** Go back to the dashboard or to the need page, depending on where the button was clicked. */
    private String back(String ret, Need need) {
        return "dashboard".equals(ret) ? "redirect:/dashboard" : "redirect:/needs/" + need.getId();
    }
}
