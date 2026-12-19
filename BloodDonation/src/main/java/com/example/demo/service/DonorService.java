package com.example.demo.service;

import com.example.demo.dto.DonorEditForm;
import com.example.demo.dto.DonorForm;
import com.example.demo.dto.DonorPage;
import com.example.demo.dto.DonorView;
import com.example.demo.dto.RegistrationForm;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class DonorService {

    static final int PAGE_SIZE = 12;
    private static final int MAX_PAGE = 1_000_000;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final DonorSessions sessions;
    private final String adminUserName;

    public DonorService(UserRepository userRepository,
                        PasswordEncoder passwordEncoder,
                        DonorSessions sessions,
                        @Value("${app.admin.username}") String adminUserName) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.sessions = sessions;
        this.adminUserName = adminUserName;
    }

    public void register(RegistrationForm form) {
        if (isReserved(form.getUserName()) || userRepository.existsByUserNameIgnoreCase(form.getUserName())) {
            throw new UserNameTakenException();
        }
        User user = new User();
        copyDetails(form, user);
        user.setPassword(passwordEncoder.encode(form.getPassword()));
        save(user);
    }

    public void update(int id, DonorEditForm form) {
        User user = get(id);
        if (isReserved(form.getUserName())
                || userRepository.existsByUserNameIgnoreCaseAndIdNot(form.getUserName(), id)) {
            throw new UserNameTakenException();
        }
        String oldName = user.getUserName();
        boolean loginChanged = form.hasNewPassword() || !form.getUserName().equals(oldName);
        if (form.hasNewPassword() || !Objects.equals(form.getEmail(), user.getEmail())) {
            user.clearResetToken();
        }
        copyDetails(form, user);
        if (form.hasNewPassword()) {
            user.setPassword(passwordEncoder.encode(form.getNewPassword()));
        }
        save(user);
        if (loginChanged) {
            sessions.end(oldName);
        }
    }

    public User get(int id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found"));
    }

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public void delete(int id) {
        userRepository.findById(id).ifPresent(user -> {
            userRepository.delete(user);
            sessions.end(user.getUserName());
        });
    }

    public String emailOf(String userName) {
        return account(userName).getEmail();
    }

    /** Returns false when the current password is wrong. */
    public boolean changeEmail(String userName, String email, String currentPassword) {
        User user = account(userName);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            return false;
        }
        user.setEmail(email);
        user.clearResetToken(); // a link sent to the old address must stop working
        userRepository.save(user);
        return true;
    }

    private User account(String userName) {
        User user = userRepository.findByUserName(userName);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Donor not found");
        }
        return user;
    }

    public DonorPage search(String bloodGroup, String city, int page) {
        String group = bloodGroup == null ? "" : bloodGroup.trim().toUpperCase();
        String place = city == null ? "" : city.trim();
        Pageable pageable = PageRequest.of(Math.clamp(page, 0, MAX_PAGE), PAGE_SIZE, Sort.by("id"));

        Page<User> result;
        if (!group.isEmpty() && !place.isEmpty()) {
            result = userRepository.findByBloodGroupAndCityContainingIgnoreCase(group, place, pageable);
        } else if (!group.isEmpty()) {
            result = userRepository.findByBloodGroup(group, pageable);
        } else if (!place.isEmpty()) {
            result = userRepository.findByCityContainingIgnoreCase(place, pageable);
        } else {
            result = userRepository.findAll(pageable);
        }
        return new DonorPage(result.map(DonorView::from).getContent(), result.getNumber(), result.getTotalPages());
    }

    private boolean isReserved(String userName) {
        String name = simplify(userName);
        return name.equals("admin") || name.equals(simplify(adminUserName));
    }

    /** Drops accents, spaces and symbols, so "ádmin" and "a.d.m.i.n" count as "admin". */
    private static String simplify(String name) {
        return Normalizer.normalize(name, Normalizer.Form.NFKD)
                .replaceAll("[^\\p{L}\\p{N}]", "")
                .toLowerCase(Locale.ROOT);
    }

    private void copyDetails(DonorForm form, User user) {
        user.setUserName(form.getUserName());
        user.setCity(form.getCity());
        user.setAge(form.getAge());
        user.setPhone(form.getPhone());
        user.setBloodGroup(form.getBloodGroup());
        user.setEmail(form.getEmail());
    }

    private void save(User user) {
        try {
            userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException e) {
            // Two requests for the same name can both pass the check above; the unique constraint decides
            throw new UserNameTakenException();
        }
    }
}
