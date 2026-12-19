package com.example.demo;

import com.example.demo.dto.BloodGroups;
import com.example.demo.dto.DonorEditForm;
import com.example.demo.dto.DonorPage;
import com.example.demo.dto.RegistrationForm;
import com.example.demo.service.DonorService;
import com.example.demo.service.UserNameTakenException;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class HomeController {

    private final DonorService donorService;

    public HomeController(DonorService donorService) {
        this.donorService = donorService;
    }

    @ModelAttribute("bloodGroups")
    public List<String> bloodGroups() {
        return BloodGroups.ALL;
    }

    @GetMapping("/")
    public String index(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName(); // get logged-in username
        model.addAttribute("username", username);
        return "index";
    }

    @GetMapping("/register")
    public String showRegisterForm(@ModelAttribute("form") RegistrationForm form) {
        return "register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("form") RegistrationForm form, BindingResult result) {
        if (!result.hasErrors()) {
            try {
                donorService.register(form);
                return "redirect:/login?registered";
            } catch (UserNameTakenException e) {
                rejectTakenName(result);
            }
        }
        return "register";
    }

    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @GetMapping("/users")
    public String listAllUsers() {
        return "users"; // the page loads donors from /api/users/search
    }

    @GetMapping("/api/users/search")
    @ResponseBody
    public DonorPage searchUsers(
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") int page
    ) {
        return donorService.search(bloodGroup, city, page);
    }

    @GetMapping("/about-us.html")
    public String showAboutPage() {
        return "about-us";
    }

    @GetMapping("/faq.html")
    public String showFaqPage() {
        return "faq";
    }

    @GetMapping("/gallery-2.html")
    public String showGalleryPage() {
        return "gallery";
    }

    // Old static addresses
    @GetMapping("/contact.html")
    public String oldContactPage() {
        return "redirect:/contact";
    }

    @GetMapping("/index.html")
    public String oldHomePage() {
        return "redirect:/";
    }

    @GetMapping("/contact")
    public String showContactPage() {
        return "contact";
    }

    @GetMapping("/admin-login")
    public String adminLoginPage() {
        return "admin-login";
    }

    @GetMapping("/admin")
    public String showAdminDashboard(Model model) {
        model.addAttribute("users", donorService.findAll());
        return "admin";
    }

    @PostMapping("/admin/delete/{id}")
    public String deleteUser(@PathVariable int id) {
        donorService.delete(id);
        return "redirect:/admin";
    }

    @GetMapping("/admin/edit/{id}")
    public String showEditForm(@PathVariable int id, Model model) {
        model.addAttribute("form", DonorEditForm.from(donorService.get(id)));
        return "edit-user"; // maps to edit-user.html
    }

    @PostMapping("/admin/edit/{id}")
    public String updateUser(@PathVariable int id,
                             @Valid @ModelAttribute("form") DonorEditForm form,
                             BindingResult result) {
        if (!result.hasErrors()) {
            try {
                donorService.update(id, form);
                return "redirect:/admin";
            } catch (UserNameTakenException e) {
                rejectTakenName(result);
            }
        }
        return "edit-user";
    }

    private void rejectTakenName(BindingResult result) {
        result.rejectValue("userName", "taken", "That name is already taken. Please choose another.");
    }
}
