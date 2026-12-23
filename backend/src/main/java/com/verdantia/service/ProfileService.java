package com.verdantia.service;

import com.verdantia.dto.ProfileDtos.ProfileDto;
import com.verdantia.dto.ProfileDtos.UpdateProfileRequest;
import com.verdantia.entity.User;
import com.verdantia.entity.UserProfile;
import com.verdantia.repository.LeaderboardRepository;
import com.verdantia.repository.UserProfileRepository;
import com.verdantia.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.Set;

@Service
public class ProfileService {

    private static final Set<String> VALID_WORLDS = Set.of("forest", "ocean", "desert", "future-city");

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final LeaderboardRepository leaderboardRepository;

    public ProfileService(UserRepository userRepository,
                          UserProfileRepository profileRepository,
                          LeaderboardRepository leaderboardRepository) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.leaderboardRepository = leaderboardRepository;
    }

    public ProfileDto getProfile(String email) {
        User user = requireUser(email);
        UserProfile profile = requireProfile(user);
        return toDto(user, profile);
    }

    @Transactional
    public ProfileDto updateProfile(String email, UpdateProfileRequest req) {
        User user = requireUser(email);
        UserProfile profile = requireProfile(user);
        String username = req.username().trim();
        profile.setUsername(username);
        if (req.bio() != null) {
            profile.setBio(req.bio().trim());
        }
        if (req.selectedWorld() != null && !req.selectedWorld().isBlank()) {
            String world = req.selectedWorld().trim();
            if (!VALID_WORLDS.contains(world)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Unsupported world selection: " + world);
            }
            profile.setSelectedWorld(world);
        }
        profileRepository.save(profile);

        leaderboardRepository.findByUserId(user.getId()).ifPresent(lb -> {
            lb.setUsername(username);
            leaderboardRepository.save(lb);
        });

        return toDto(user, profile);
    }

    private User requireUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private UserProfile requireProfile(User user) {
        return profileRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found."));
    }

    private ProfileDto toDto(User user, UserProfile profile) {
        return new ProfileDto(
                user.getId(),
                profile.getUsername(),
                user.getEmail(),
                profile.getBio(),
                profile.getSelectedWorld(),
                profile.isAvatarSaved()
        );
    }
}
