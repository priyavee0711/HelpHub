package com.helphub.web;

import com.helphub.model.Role;
import com.helphub.model.User;
import com.helphub.model.Need;
import com.helphub.repository.NeedRepository;
import com.helphub.repository.UserRepository;
import com.helphub.service.NeedProgress;
import com.helphub.service.NeedRow;
import com.helphub.service.PasswordUtil;
import com.helphub.service.TrackerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Landing page, registration, login and logout. */
@Controller
public class AuthController {
    private final UserRepository users;
    private final NeedRepository needs;
    private final TrackerService tracker;

    public AuthController(UserRepository users, NeedRepository needs, TrackerService tracker) {
        this.users = users;
        this.needs = needs;
        this.tracker = tracker;
    }

    @GetMapping("/")
    public String landing(HttpSession session, Model model) {
        if (Auth.loggedIn(session)) {
            return "redirect:/dashboard";
        }
        // Live numbers for the welcome page, calculated from the database.
        List<NeedRow> rows = tracker.rows(needs.findAllByOrderByCreatedAtDesc());
        long money = 0, itemCount = 0, volunteerCount = 0;
        List<NeedRow> featured = new ArrayList<>();
        for (NeedRow row : rows) {
            NeedProgress p = row.getProgress();
            money += p.getMoneyReceived();
            itemCount += p.getItemReceived();
            volunteerCount += p.getVolConfirmed();
            Need n = row.getNeed();
            if (featured.size() < 3 && !n.isPastDeadline()) {
                featured.add(row);
            }
        }
        model.addAttribute("statNeeds", rows.size());
        model.addAttribute("statMoney", "\u20B9" + String.format(Locale.US, "%,d", money));
        model.addAttribute("statItems", itemCount);
        model.addAttribute("statVolunteers", volunteerCount);
        model.addAttribute("featured", featured);
        return "index";
    }

    @GetMapping("/register")
    public String registerForm(HttpSession session) {
        return Auth.loggedIn(session) ? "redirect:/dashboard" : "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam(defaultValue = "") String name,
                           @RequestParam(defaultValue = "") String email,
                           @RequestParam(defaultValue = "") String password,
                           @RequestParam(defaultValue = "") String confirm,
                           @RequestParam(defaultValue = "") String role,
                           Model model, RedirectAttributes redirect) {
        name = name.trim();
        email = email.trim().toLowerCase();

        List<String> errors = new ArrayList<>();
        if (name.length() < 2 || name.length() > 60) {
            errors.add("Name must be between 2 and 60 characters.");
        }
        if (!email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$") || email.length() > 120) {
            errors.add("Please enter a valid email address.");
        } else if (users.existsByEmail(email)) {
            errors.add("An account with this email already exists.");
        }
        if (password.length() < 6 || password.length() > 72) {
            errors.add("Password must be between 6 and 72 characters.");
        }
        if (!password.equals(confirm)) {
            errors.add("Passwords do not match.");
        }
        Role chosenRole = null;
        try {
            chosenRole = Role.valueOf(role);
        } catch (IllegalArgumentException e) {
            errors.add("Please choose an account type.");
        }

        if (!errors.isEmpty()) {
            model.addAttribute("errors", errors);
            model.addAttribute("name", name);
            model.addAttribute("email", email);
            model.addAttribute("role", role);
            return "register";
        }

        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hash(password));
        user.setRole(chosenRole);
        users.save(user);

        redirect.addFlashAttribute("msg", "Account created. Please log in.");
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginForm(HttpSession session) {
        return Auth.loggedIn(session) ? "redirect:/dashboard" : "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam(defaultValue = "") String email,
                        @RequestParam(defaultValue = "") String password,
                        HttpServletRequest request, Model model) {
        User user = users.findByEmail(email.trim().toLowerCase()).orElse(null);
        if (user == null || !PasswordUtil.matches(password, user.getPasswordHash())) {
            model.addAttribute("error", "Incorrect email or password.");
            model.addAttribute("email", email);
            return "login";
        }
        HttpSession session = request.getSession();
        request.changeSessionId(); // new session id after login (prevents session fixation)
        session.setAttribute(Auth.USER_ID, user.getId());
        session.setAttribute(Auth.USER_NAME, user.getName());
        session.setAttribute(Auth.USER_ROLE, user.getRole());
        return "redirect:/dashboard";
    }

    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
