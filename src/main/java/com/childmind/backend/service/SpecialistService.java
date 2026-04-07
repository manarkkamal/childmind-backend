package com.childmind.backend.service;

import com.childmind.backend.dto.request.SpecialistProfileRequest;
import com.childmind.backend.dto.response.SpecialistResponse;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.entity.User;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.SpecialistRepository;
import com.childmind.backend.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SpecialistService {

    private final SpecialistRepository specialistRepository;
    private final UserRepository userRepository;

    public SpecialistService(SpecialistRepository specialistRepository, UserRepository userRepository) {
        this.specialistRepository = specialistRepository;
        this.userRepository = userRepository;
    }

    public SpecialistResponse completeProfile(UUID userId, SpecialistProfileRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ApiException("User not found", HttpStatus.NOT_FOUND));

        if (specialistRepository.existsByUserId(userId)) {
            throw new ApiException("Specialist profile already exists", HttpStatus.CONFLICT);
        }

        Specialist specialist = new Specialist();
        specialist.setUser(user);
        specialist.setSpecialization(request.getSpecialization());
        specialist.setSessionPrice(request.getSessionPrice());
        specialist.setYearsOfExperience(request.getYearsOfExperience());
        specialist.setBio(request.getBio());
        specialist.setIsVerified(false);
        if (request.getZoneId() != null && !request.getZoneId().isBlank()) {
            try {
                ZoneId.of(request.getZoneId().trim());
            } catch (RuntimeException e) {
                throw new ApiException("Invalid time zone id", HttpStatus.BAD_REQUEST);
            }
            specialist.setZoneId(request.getZoneId().trim());
        } else {
            specialist.setZoneId("UTC");
        }

        specialistRepository.save(specialist);

        return mapToResponse(specialist);
    }

    public List<SpecialistResponse> getAllVerified() {
        return specialistRepository.findAll()
                .stream()
                .filter(s -> s.getIsVerified())
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public SpecialistResponse getById(UUID specialistId) {
        Specialist specialist = specialistRepository.findById(specialistId)
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));
        return mapToResponse(specialist);
    }

    private SpecialistResponse mapToResponse(Specialist specialist) {
        SpecialistResponse response = new SpecialistResponse();
        response.setId(specialist.getId());
        response.setUserId(specialist.getUser().getId());
        response.setFullName(specialist.getUser().getFullName());
        response.setEmail(specialist.getUser().getEmail());
        response.setSpecialization(specialist.getSpecialization());
        response.setYearsOfExperience(specialist.getYearsOfExperience());
        response.setSessionPrice(specialist.getSessionPrice());
        response.setBio(specialist.getBio());
        response.setIsVerified(specialist.getIsVerified());
        response.setZoneId(specialist.getZoneId());
        return response;
    }
}