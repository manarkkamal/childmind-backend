package com.childmind.backend.service;

import com.childmind.backend.dto.response.SpecialistResponse;
import com.childmind.backend.entity.Specialist;
import com.childmind.backend.exception.ApiException;
import com.childmind.backend.repository.SpecialistRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class AdminService {

    private final SpecialistRepository specialistRepository;

    public AdminService(SpecialistRepository specialistRepository) {
        this.specialistRepository = specialistRepository;
    }

    public SpecialistResponse verifySpecialist(UUID specialistId) {
        Specialist specialist = specialistRepository.findById(specialistId)
                .orElseThrow(() -> new ApiException("Specialist not found", HttpStatus.NOT_FOUND));

        specialist.setIsVerified(true);
        specialistRepository.save(specialist);

        return mapToResponse(specialist);
    }

    public List<SpecialistResponse> getUnverifiedSpecialists() {
        return specialistRepository.findAll()
                .stream()
                .filter(s -> !s.getIsVerified())
                .map(this::mapToResponse)
                .collect(Collectors.toList());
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
        return response;
    }
}