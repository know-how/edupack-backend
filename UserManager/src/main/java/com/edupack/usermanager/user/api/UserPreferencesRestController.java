package com.edupack.usermanager.user.api;

import com.edupack.commons.exceptions.AccessDeniedException;
import com.edupack.usermanager.user.model.User;
import com.edupack.usermanager.user.model.UserPreference;
import com.edupack.usermanager.user.repository.UserPreferenceRepository;
import com.edupack.usermanager.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@Tag(name = "User Preferences")
@RequestMapping("/v1/user/preferences")
public class UserPreferencesRestController {

    private final UserPreferenceRepository preferenceRepository;
    private final UserRepository userRepository;

    public UserPreferencesRestController(UserPreferenceRepository preferenceRepository,
                                         UserRepository userRepository) {
        this.preferenceRepository = preferenceRepository;
        this.userRepository = userRepository;
    }

    @GetMapping
    @Operation(summary = "Get the signed-in user's preferences")
    public Map<String, Map<String, String>> getPreferences(Principal principal) {
        User user = currentUser(principal);
        Map<String, Map<String, String>> result = new LinkedHashMap<>();
        preferenceRepository.findByUser_Id(user.getId()).forEach(preference -> {
            if (preference.isDeleted()) {
                return;
            }
            result.computeIfAbsent(preference.getCategory(), key -> new LinkedHashMap<>())
                    .put(preference.getPrefKey(), preference.getPrefValue());
        });
        return result;
    }

    @PutMapping
    @Transactional
    @Operation(summary = "Upsert preference values for a category for the signed-in user")
    public Map<String, Map<String, String>> updatePreferences(@RequestBody PreferenceUpdateRequest request,
                                                              Principal principal) {
        if (request == null || request.getCategory() == null || request.getCategory().isBlank()
                || request.getValues() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "category and values are required");
        }

        User user = currentUser(principal);
        String category = request.getCategory().trim();

        request.getValues().forEach((key, value) -> {
            if (key == null || key.isBlank()) {
                return;
            }
            UserPreference preference = preferenceRepository
                    .findByUser_IdAndCategoryAndPrefKey(user.getId(), category, key.trim())
                    .orElseGet(() -> {
                        UserPreference created = new UserPreference();
                        created.setUser(user);
                        created.setCategory(category);
                        created.setPrefKey(key.trim());
                        return created;
                    });
            preference.setPrefValue(value == null ? "" : value);
            preference.setActive(true);
            preference.setDeleted(false);
            preferenceRepository.save(preference);
        });

        preferenceRepository.flush();
        return getPreferences(principal);
    }

    private User currentUser(Principal principal) {
        if (principal == null) {
            throw new AccessDeniedException("Only logged in users can manage their preferences");
        }
        return userRepository.findByUsername(principal.getName())
                .orElseThrow(() -> new AccessDeniedException("User not found"));
    }

    public static class PreferenceUpdateRequest {
        private String category;
        private Map<String, String> values = new LinkedHashMap<>();

        public String getCategory() {
            return category;
        }

        public void setCategory(String category) {
            this.category = category;
        }

        public Map<String, String> getValues() {
            return values;
        }

        public void setValues(Map<String, String> values) {
            this.values = values;
        }
    }
}
