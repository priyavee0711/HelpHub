package com.helphub.config;

import com.helphub.model.*;
import com.helphub.repository.*;
import com.helphub.service.PasswordUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

/**
 * Adds demo data the first time the app starts (only when the database has no users).
 * Everything created here has sampleData = true, so the pages show a "Sample data" badge.
 * Records created by real users through the website are never marked as sample data.
 */
@Component
public class SampleDataLoader implements CommandLineRunner {
    public static final String DEMO_PASSWORD = "Demo@123";

    private final boolean enabled;
    private final UserRepository users;
    private final NeedRepository needs;
    private final MoneyDonationRepository money;
    private final ItemDonationRepository items;
    private final VolunteerRegistrationRepository volunteers;

    public SampleDataLoader(@Value("${helphub.seed-sample-data:true}") boolean enabled,
                            UserRepository users, NeedRepository needs, MoneyDonationRepository money,
                            ItemDonationRepository items, VolunteerRegistrationRepository volunteers) {
        this.enabled = enabled;
        this.users = users;
        this.needs = needs;
        this.money = money;
        this.items = items;
        this.volunteers = volunteers;
    }

    @Override
    public void run(String... args) {
        if (!enabled || users.count() > 0) return;

        User hope = user("Hope Foundation", "org@helphub.test", Role.ORGANISATION);
        User green = user("Green Earth Trust", "org2@helphub.test", Role.ORGANISATION);
        User donor = user("Asha Donor", "donor@helphub.test", Role.DONOR);
        User donor2 = user("Ravi Donor", "donor2@helphub.test", Role.DONOR);
        User vol = user("Meera Volunteer", "volunteer@helphub.test", Role.VOLUNTEER);
        User vol2 = user("Kiran Volunteer", "volunteer2@helphub.test", Role.VOLUNTEER);
        User vol3 = user("Sana Volunteer", "volunteer3@helphub.test", Role.VOLUNTEER);

        Need blankets = need(hope, "Winter blankets for shelter residents",
                "Night temperatures are dropping and our shelter needs warm blankets and a heating fund for 60 residents.",
                "Shelter & Clothing", "Bengaluru", 30, 20000, "Blankets", 100, 5);
        Need books = need(hope, "Books for the village library",
                "Help us stock a children's reading corner with story books and school textbooks.",
                "Education", "Tumakuru", 45, 0, "Books", 200, 3);
        Need food = need(hope, "Weekend community meal drive",
                "We cook and serve 300 meals every weekend. Funds cover groceries; volunteers help cook and serve.",
                "Food", "Bengaluru", 20, 15000, "", 0, 10);
        Need cleanup = need(green, "Lake clean-up day",
                "Join us for a morning of collecting waste and planting native shrubs around the lake.",
                "Environment", "Bengaluru", 14, 0, "", 0, 15);
        Need saplings = need(green, "Tree saplings for the school campus",
                "Fund and donate native saplings so students can plant and look after their own trees.",
                "Environment", "Mysuru", 60, 5000, "Saplings", 100, 0);

        // Blankets: some received, some only pledged (pledged must NOT count as received).
        moneyRecord(blankets, donor, 8000, ContributionStatus.RECEIVED);
        moneyRecord(blankets, donor2, 3000, ContributionStatus.PLEDGED);
        itemRecord(blankets, donor, "Blankets", 40, ContributionStatus.RECEIVED);
        itemRecord(blankets, donor2, "Blankets", 20, ContributionStatus.PLEDGED);
        volunteerRecord(blankets, vol, VolunteerStatus.CONFIRMED);
        volunteerRecord(blankets, vol2, VolunteerStatus.CONFIRMED);
        volunteerRecord(blankets, vol3, VolunteerStatus.REGISTERED);

        itemRecord(books, donor2, "Story books", 55, ContributionStatus.RECEIVED);
        volunteerRecord(books, vol, VolunteerStatus.REGISTERED);

        moneyRecord(food, donor, 5000, ContributionStatus.RECEIVED);
        volunteerRecord(food, vol3, VolunteerStatus.CONFIRMED);

        volunteerRecord(cleanup, vol2, VolunteerStatus.CONFIRMED);
        moneyRecord(saplings, donor2, 5000, ContributionStatus.RECEIVED);
        itemRecord(saplings, donor, "Saplings", 25, ContributionStatus.PLEDGED);
    }

    private User user(String name, String email, Role role) {
        User u = new User();
        u.setName(name);
        u.setEmail(email);
        u.setRole(role);
        u.setPasswordHash(PasswordUtil.hash(DEMO_PASSWORD));
        u.setSampleData(true);
        return users.save(u);
    }

    private Need need(User org, String title, String description, String category, String location,
                      int daysLeft, long amount, String itemName, int quantity, int volunteerCount) {
        Need n = new Need();
        n.setOrganisation(org);
        n.setTitle(title);
        n.setDescription(description);
        n.setCategory(category);
        n.setLocation(location);
        n.setDeadline(LocalDate.now().plusDays(daysLeft));
        n.setTargetAmount(amount);
        n.setItemName(itemName);
        n.setTargetQuantity(quantity);
        n.setVolunteersNeeded(volunteerCount);
        n.setSampleData(true);
        return needs.save(n);
    }

    private void moneyRecord(Need need, User donor, long amount, ContributionStatus status) {
        MoneyDonation d = new MoneyDonation();
        d.setNeed(need);
        d.setDonor(donor);
        d.setAmount(amount);
        d.setStatus(status);
        d.setSampleData(true);
        money.save(d);
    }

    private void itemRecord(Need need, User donor, String itemName, int quantity, ContributionStatus status) {
        ItemDonation d = new ItemDonation();
        d.setNeed(need);
        d.setDonor(donor);
        d.setItemName(itemName);
        d.setQuantity(quantity);
        d.setStatus(status);
        d.setSampleData(true);
        items.save(d);
    }

    private void volunteerRecord(Need need, User volunteer, VolunteerStatus status) {
        VolunteerRegistration r = new VolunteerRegistration();
        r.setNeed(need);
        r.setVolunteer(volunteer);
        r.setMessage("Happy to help!");
        r.setStatus(status);
        r.setSampleData(true);
        volunteers.save(r);
    }
}
