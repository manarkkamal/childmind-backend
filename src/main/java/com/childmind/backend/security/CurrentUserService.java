package com.childmind.backend.security;

import com.childmind.backend.entity.User;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CurrentUserService {

    private final UserRepository userRepository;

    public CurrentUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User requireCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED);
        }
        Object principal = auth.getPrincipal();
        if (principal == null || "anonymousUser".equals(principal.toString())) {
            throw new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED);
        }

        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ApiException("Unauthorized", HttpStatus.UNAUTHORIZED));
    }

    /**
     * Ensures the path/query user id matches the authenticated user (prevents acting as another account).
     */
    public void requireCurrentUserId(UUID userId) {
        User current = requireCurrentUser();
        if (!current.getId().equals(userId)) {
            throw new ApiException("Forbidden", HttpStatus.FORBIDDEN);
        }
    }
}
