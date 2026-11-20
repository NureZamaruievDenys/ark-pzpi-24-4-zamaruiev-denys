package com.diary.backend.service;

import com.diary.backend.dto.response.AdminStatsResponse;
import com.diary.backend.dto.response.UserProfileResponse;
import com.diary.backend.entity.User;
import com.diary.backend.exception.ResourceNotFoundException;
import com.diary.backend.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final DeviceRepository deviceRepository;
    private final EventRepository eventRepository;
    private final NoteRepository noteRepository;
    private final DailySummaryRepository summaryRepository;

    public AdminStatsResponse getSystemStats() {
        List<User> allUsers = userRepository.findAll();
        long activeUsers = allUsers.stream().filter(User::isActive).count();

        return new AdminStatsResponse(
                allUsers.size(),
                activeUsers,
                deviceRepository.count(),
                eventRepository.count(),
                noteRepository.count(),
                summaryRepository.count()
        );
    }

    public List<UserProfileResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserProfileResponse::from)
                .toList();
    }

    @Transactional
    public UserProfileResponse updateUserStatus(UUID targetUserId, boolean isActive) {
        User user = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Користувача не знайдено"));
        user.setActive(isActive);
        return UserProfileResponse.from(userRepository.save(user));
    }
}