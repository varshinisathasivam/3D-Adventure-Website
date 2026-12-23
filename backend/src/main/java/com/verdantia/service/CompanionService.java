package com.verdantia.service;

import com.verdantia.dto.CompanionDtos.CompanionMessageDto;
import com.verdantia.dto.CompanionDtos.SaveCompanionMessageRequest;
import com.verdantia.entity.CompanionMessage;
import com.verdantia.entity.User;
import com.verdantia.repository.CompanionMessageRepository;
import com.verdantia.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class CompanionService {

    private final CompanionMessageRepository companionRepository;
    private final UserRepository userRepository;

    public CompanionService(CompanionMessageRepository companionRepository, UserRepository userRepository) {
        this.companionRepository = companionRepository;
        this.userRepository = userRepository;
    }

    public List<CompanionMessageDto> getHistory(String email) {
        User user = requireUser(email);
        return companionRepository.findByUserIdOrderByCreatedAtAsc(user.getId()).stream()
                .map(m -> new CompanionMessageDto(m.getId(), m.getSender(), m.getText(), m.getActionTip(), m.getCreatedAt()))
                .toList();
    }

    @Transactional
    public CompanionMessageDto saveMessage(String email, SaveCompanionMessageRequest req) {
        User user = requireUser(email);
        String sender = "user".equalsIgnoreCase(req.sender()) ? "user" : "assistant";
        CompanionMessage saved = companionRepository.save(
                new CompanionMessage(user, sender, req.text().trim(), req.actionTip())
        );
        return new CompanionMessageDto(saved.getId(), saved.getSender(), saved.getText(), saved.getActionTip(), saved.getCreatedAt());
    }

    @Transactional
    public void clearHistory(String email) {
        User user = requireUser(email);
        companionRepository.deleteByUserId(user.getId());
    }

    private User requireUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }
}
