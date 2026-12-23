package com.verdantia.service;

import com.verdantia.dto.AuthDtos.*;
import com.verdantia.entity.*;
import com.verdantia.repository.*;
import com.verdantia.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final UserProfileRepository profileRepository;
    private final AvatarRepository avatarRepository;
    private final UserSettingsRepository settingsRepository;
    private final GameProgressRepository progressRepository;
    private final LeaderboardRepository leaderboardRepository;
    private final ActivityLogRepository activityRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       UserProfileRepository profileRepository,
                       AvatarRepository avatarRepository,
                       UserSettingsRepository settingsRepository,
                       GameProgressRepository progressRepository,
                       LeaderboardRepository leaderboardRepository,
                       ActivityLogRepository activityRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
        this.avatarRepository = avatarRepository;
        this.settingsRepository = settingsRepository;
        this.progressRepository = progressRepository;
        this.leaderboardRepository = leaderboardRepository;
        this.activityRepository = activityRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        String email = req.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists.");
        }

        User user = new User();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setRole("USER");
        user = userRepository.save(user);

        String username = req.username().trim();
        UserProfile profile = new UserProfile();
        profile.setUser(user);
        profile.setUsername(username);
        profileRepository.save(profile);

        Avatar avatar = new Avatar();
        avatar.setUser(user);
        avatarRepository.save(avatar);

        UserSettings settings = new UserSettings();
        settings.setUser(user);
        settingsRepository.save(settings);

        GameProgress progress = new GameProgress();
        progress.setUser(user);
        progressRepository.save(progress);

        LeaderboardEntry lb = new LeaderboardEntry();
        lb.setUser(user);
        lb.setUsername(username);
        lb.setAvatarColor(avatar.getOutfitColor());
        lb.setCharacterType(avatar.getCharacterType());
        leaderboardRepository.save(lb);

        activityRepository.save(new ActivityLog(user, "world", "Arrived on Verdantia",
                "Explorer account created. Ready to restore all 4 biomes!", null));

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, new AuthUserDto(user.getId(), username, user.getEmail(), user.getRole(), user.getCreatedAt()));
    }

    public AuthResponse login(LoginRequest req) {
        String email = req.email().trim().toLowerCase();
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password."));

        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        }

        String username = profileRepository.findByUserId(user.getId())
                .map(UserProfile::getUsername)
                .orElse(email.split("@")[0]);

        String token = jwtService.generateToken(user.getId(), user.getEmail(), user.getRole());
        return new AuthResponse(token, new AuthUserDto(user.getId(), username, user.getEmail(), user.getRole(), user.getCreatedAt()));
    }

    public AuthUserDto getCurrentUser(String email) {
        User user = userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        String username = profileRepository.findByUserId(user.getId())
                .map(UserProfile::getUsername)
                .orElse(user.getEmail().split("@")[0]);
        return new AuthUserDto(user.getId(), username, user.getEmail(), user.getRole(), user.getCreatedAt());
    }
}
