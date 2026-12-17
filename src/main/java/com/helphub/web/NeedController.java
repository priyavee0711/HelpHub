package com.helphub.web;

import com.helphub.model.Need;
import com.helphub.model.Role;
import com.helphub.model.User;
import com.helphub.repository.*;
import com.helphub.service.NeedRow;
import com.helphub.service.TrackerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Community Needs Board: browse, view, create, edit and delete needs. */
@Controller
public class NeedController {
    public static final List<String> CATEGORIES =
            List.of("Food", "Education", "Health", "Shelter & Clothing", "Environment", "Other");

    private final NeedRepository needs;
    private final UserRepository users;
    private final MoneyDonationRepository money;
    private final ItemDonationRepository items;
    private final VolunteerRegistrationRepository volunteers;
    private final TrackerService tracker;

    public NeedController(NeedRepository needs, UserRepository users, MoneyDonationRepository money,
                          ItemDonationRepository items, VolunteerRegistrationRepository volunteers,
                          TrackerService tracker) {
        this.needs = needs;
        this.users = users;
        this.money = money;
        this.items = items;
        this.volunteers = volunteers;
        this.tracker = tracker;
    }

    // ---------- Browse ----------

    @GetMapping("/needs")
    public String board(@RequestParam(defaultValue = "") String q,
                        @RequestParam(defaultValue = "") String category,
                        @RequestParam(defaultValue = "") String help,
                        Model model) {
        String search = q.trim().toLowerCase(Locale.ROOT);
        List<Need> found = new ArrayList<>();
        for (Need n : needs.findAllByOrderByCreatedAtDesc()) {
            boolean matchesText = search.isEmpty()
                    || n.getTitle().toLowerCase(Locale.ROOT).contains(search)
                    || n.getDescription().toLowerCase(Locale.ROOT).contains(search)
                    || n.getOrganisation().getName().toLowerCase(Locale.ROOT).contains(search);
            boolean matchesCategory = category.isEmpty() || category.equals(n.getCategory());
            boolean matchesHelp = help.isEmpty()
                    || (help.equals("money") && n.needsMoney())
                    || (help.equals("items") && n.needsItems())
                    || (help.equals("volunteers") && n.needsVolunteers());
            if (matchesText && matchesCategory && matchesHelp) {
                found.add(n);
            }
        }
        model.addAttribute("rows", tracker.rows(found));
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        model.addAttribute("help", help);
        return "needs";
    }

    @GetMapping("/needs/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        Need need = findNeed(id);
        Role role = Auth.role(session);
        Long userId = Auth.userId(session);

        model.addAttribute("need", need);
        model.addAttribute("progress", tracker.progressFor(need));
        model.addAttribute("roleName", role.name());

        if (Auth.ownsNeed(session, need)) {
            // The owning organisation sees every contribution to its need.
            model.addAttribute("isOwner", true);
            model.addAttribute("moneyList", money.findByNeedIdOrderByCreatedAtDesc(id));
            model.addAttribute("itemList", items.findByNeedIdOrderByCreatedAtDesc(id));
            model.addAttribute("volList", volunteers.findByNeedIdOrderByCreatedAtDesc(id));
        } else if (role == Role.DONOR) {
            // A donor only sees their OWN contributions.
            model.addAttribute("moneyList", money.findByNeedIdAndDonorIdOrderByCreatedAtDesc(id, userId));
            model.addAttribute("itemList", items.findByNeedIdAndDonorIdOrderByCreatedAtDesc(id, userId));
        } else if (role == Role.VOLUNTEER) {
            model.addAttribute("myReg", volunteers.findByNeedIdAndVolunteerId(id, userId).orElse(null));
        }
        return "need-detail";
    }

    // ---------- Create ----------

    @GetMapping("/needs/new")
    public String newForm(HttpSession session, Model model) {
        Auth.requireRole(session, Role.ORGANISATION);
        model.addAttribute("need", new Need());
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("formAction", "/needs");
        model.addAttribute("heading", "Post a community need");
        return "need-form";
    }

    @PostMapping("/needs")
    public String create(@RequestParam(defaultValue = "") String title,
                         @RequestParam(defaultValue = "") String description,
                         @RequestParam(defaultValue = "") String category,
                         @RequestParam(defaultValue = "") String location,
                         @RequestParam(defaultValue = "") String deadline,
                         @RequestParam(defaultValue = "") String targetAmount,
                         @RequestParam(defaultValue = "") String itemName,
                         @RequestParam(defaultValue = "") String targetQuantity,
                         @RequestParam(defaultValue = "") String volunteersNeeded,
                         HttpSession session, Model model, RedirectAttributes redirect) {
        Auth.requireRole(session, Role.ORGANISATION);
        Need need = new Need();
        List<String> errors = fillAndValidate(need, title, description, category, location, deadline,
                targetAmount, itemName, targetQuantity, volunteersNeeded, true);

        if (!errors.isEmpty()) {
            return showForm(model, need, errors, "/needs", "Post a community need");
        }
        User org = users.findById(Auth.userId(session)).orElseThrow(Auth::forbidden);
        need.setOrganisation(org);
        needs.save(need);
        redirect.addFlashAttribute("msg", "Your need has been published.");
        return "redirect:/needs/" + need.getId();
    }

    // ---------- Edit ----------

    @GetMapping("/needs/{id}/edit")
    public String editForm(@PathVariable Long id, HttpSession session, Model model) {
        Need need = ownedNeed(id, session);
        return showForm(model, need, null, "/needs/" + id + "/edit", "Edit need");
    }

    @PostMapping("/needs/{id}/edit")
    public String edit(@PathVariable Long id,
                       @RequestParam(defaultValue = "") String title,
                       @RequestParam(defaultValue = "") String description,
                       @RequestParam(defaultValue = "") String category,
                       @RequestParam(defaultValue = "") String location,
                       @RequestParam(defaultValue = "") String deadline,
                       @RequestParam(defaultValue = "") String targetAmount,
                       @RequestParam(defaultValue = "") String itemName,
                       @RequestParam(defaultValue = "") String targetQuantity,
                       @RequestParam(defaultValue = "") String volunteersNeeded,
                       HttpSession session, Model model, RedirectAttributes redirect) {
        Need need = ownedNeed(id, session);
        List<String> errors = fillAndValidate(need, title, description, category, location, deadline,
                targetAmount, itemName, targetQuantity, volunteersNeeded, false);

        if (!errors.isEmpty()) {
            return showForm(model, need, errors, "/needs/" + id + "/edit", "Edit need");
        }
        needs.save(need);
        redirect.addFlashAttribute("msg", "Need updated.");
        return "redirect:/needs/" + id;
    }

    // ---------- Delete ----------

    @PostMapping("/needs/{id}/delete")
    @Transactional
    public String delete(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        Need need = ownedNeed(id, session);
        // Remove the records that belong to this need first, then the need itself.
        money.deleteByNeedId(id);
        items.deleteByNeedId(id);
        volunteers.deleteByNeedId(id);
        needs.delete(need);
        redirect.addFlashAttribute("msg", "Need deleted.");
        return "redirect:/dashboard";
    }

    // ---------- Helpers ----------

    private Need findNeed(Long id) {
        return needs.findById(id).orElseThrow(Auth::notFound);
    }

    /** Finds the need and makes sure the logged-in organisation owns it. */
    private Need ownedNeed(Long id, HttpSession session) {
        Auth.requireRole(session, Role.ORGANISATION);
        Need need = findNeed(id);
        if (!Auth.ownsNeed(session, need)) {
            throw Auth.forbidden();
        }
        return need;
    }

    private String showForm(Model model, Need need, List<String> errors, String action, String heading) {
        model.addAttribute("need", need);
        model.addAttribute("errors", errors);
        model.addAttribute("categories", CATEGORIES);
        model.addAttribute("formAction", action);
        model.addAttribute("heading", heading);
        return "need-form";
    }

    /** Copies the form values into the need and returns a list of validation problems (empty = OK). */
    private List<String> fillAndValidate(Need need, String title, String description, String category,
                                         String location, String deadline, String targetAmount,
                                         String itemName, String targetQuantity, String volunteersNeeded,
                                         boolean creating) {
        List<String> errors = new ArrayList<>();

        title = title.trim();
        description = description.trim();
        location = location.trim();
        itemName = itemName.trim();

        if (title.length() < 5 || title.length() > 100) errors.add("Title must be 5 to 100 characters.");
        if (description.length() < 10 || description.length() > 1000) errors.add("Description must be 10 to 1000 characters.");
        if (!CATEGORIES.contains(category)) errors.add("Please choose a category.");
        if (location.length() > 100) errors.add("Location must be at most 100 characters.");

        LocalDate date = null;
        try {
            date = LocalDate.parse(deadline);
            if (creating && date.isBefore(LocalDate.now())) errors.add("Deadline cannot be in the past.");
        } catch (DateTimeParseException e) {
            errors.add("Please choose a valid deadline date.");
        }

        long amount = parseNumber(targetAmount, "Money target", 10_000_000L, errors);
        long quantity = parseNumber(targetQuantity, "Item quantity", 100_000L, errors);
        long volunteerCount = parseNumber(volunteersNeeded, "Volunteers needed", 1_000L, errors);

        if (amount == 0 && quantity == 0 && volunteerCount == 0) {
            errors.add("Ask for at least one kind of help: money, items or volunteers.");
        }
        if (quantity > 0 && itemName.isEmpty()) errors.add("Please say which item you need (for example: Blankets).");
        if (itemName.length() > 60) errors.add("Item name must be at most 60 characters.");

        need.setTitle(title);
        need.setDescription(description);
        need.setCategory(category);
        need.setLocation(location);
        need.setDeadline(date);
        need.setTargetAmount(amount);
        need.setItemName(quantity > 0 ? itemName : "");
        need.setTargetQuantity((int) quantity);
        need.setVolunteersNeeded((int) volunteerCount);
        return errors;
    }

    /** Blank means 0. Adds an error and returns 0 when the text is not a valid whole number in range. */
    private static long parseNumber(String text, String label, long max, List<String> errors) {
        if (text == null || text.isBlank()) return 0;
        try {
            long value = Long.parseLong(text.trim());
            if (value < 0 || value > max) {
                errors.add(label + " must be between 0 and " + max + ".");
                return 0;
            }
            return value;
        } catch (NumberFormatException e) {
            errors.add(label + " must be a whole number.");
            return 0;
        }
    }
}
