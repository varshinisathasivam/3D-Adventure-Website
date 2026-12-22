package com.verdantia.service;

import com.verdantia.dto.ApiDtos.CompanionMessageDto;
import com.verdantia.dto.ApiDtos.SaveCompanionMessageRequest;
import com.verdantia.entity.CompanionMessage;
import com.verdantia.entity.User;
import com.verdantia.repository.CompanionMessageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanionService {

    private final CompanionMessageRepository messageRepository;

    public CompanionService(CompanionMessageRepository messageRepository) {
        this.messageRepository = messageRepository;
    }

    public List<CompanionMessageDto> getHistory(User user) {
        return messageRepository.findByUserIdOrderByCreatedAtAsc(user.getId()).stream()
                .map(m -> new CompanionMessageDto(m.getId(), m.getSender(), m.getText(), m.getActionTip(), m.getCreatedAt()))
                .toList();
    }

    @Transactional
    public CompanionMessageDto saveMessage(User user, SaveCompanionMessageRequest req) {
        CompanionMessage saved = messageRepository.save(
                new CompanionMessage(user, req.sender(), req.text(), req.actionTip())
        );
        return new CompanionMessageDto(saved.getId(), saved.getSender(), saved.getText(), saved.getActionTip(), saved.getCreatedAt());
    }

    @Transactional
    public void clearHistory(User user) {
        messageRepository.deleteByUserId(user.getId());
    }
}
