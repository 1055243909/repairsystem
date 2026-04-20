package com.community.repairsystem.service;

import com.community.repairsystem.dto.FaqDTO;
import com.community.repairsystem.dto.FaqRequest;
import com.community.repairsystem.entity.Faq;
import com.community.repairsystem.entity.User;
import com.community.repairsystem.enums.UserRole;
import com.community.repairsystem.repository.FaqRepository;
import com.community.repairsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class FaqService {

    @Autowired
    private FaqRepository faqRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional(readOnly = true)
    public List<FaqDTO> getActiveFaqs() {
        return faqRepository.findByIsActiveTrueOrderBySortOrderAscUpdateTimeDesc()
                .stream()
                .map(FaqDTO::fromEntity)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<FaqDTO> getAllFaqs() {
        return faqRepository.findAllByOrderBySortOrderAscUpdateTimeDesc()
                .stream()
                .map(FaqDTO::fromEntity)
                .collect(Collectors.toList());
    }

    public FaqDTO createFaq(FaqRequest request) {
        User admin = getAdminOperator(request.getOperatorId());
        validateFaqRequest(request);

        Faq faq = new Faq();
        faq.setQuestion(request.getQuestion().trim());
        faq.setAnswer(request.getAnswer().trim());
        faq.setIsActive(request.getIsActive() == null || request.getIsActive());
        faq.setSortOrder(request.getSortOrder() == null ? 0 : request.getSortOrder());
        faq.setCreatedBy(admin);
        return FaqDTO.fromEntity(faqRepository.save(faq));
    }

    public FaqDTO updateFaq(Long id, FaqRequest request) {
        getAdminOperator(request.getOperatorId());

        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("常见问题不存在"));

        if (request.getQuestion() != null && !request.getQuestion().trim().isEmpty()) {
            faq.setQuestion(request.getQuestion().trim());
        }
        if (request.getAnswer() != null && !request.getAnswer().trim().isEmpty()) {
            faq.setAnswer(request.getAnswer().trim());
        }
        if (request.getIsActive() != null) {
            faq.setIsActive(request.getIsActive());
        }
        if (request.getSortOrder() != null) {
            faq.setSortOrder(request.getSortOrder());
        }

        return FaqDTO.fromEntity(faqRepository.save(faq));
    }

    public void deleteFaq(Long id, Long operatorId) {
        getAdminOperator(operatorId);
        Faq faq = faqRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("常见问题不存在"));
        faqRepository.delete(faq);
    }

    private void validateFaqRequest(FaqRequest request) {
        if (request.getQuestion() == null || request.getQuestion().trim().isEmpty()) {
            throw new IllegalArgumentException("问题不能为空");
        }
        if (request.getAnswer() == null || request.getAnswer().trim().isEmpty()) {
            throw new IllegalArgumentException("解决方案不能为空");
        }
    }

    private User getAdminOperator(Long operatorId) {
        if (operatorId == null) {
            throw new IllegalArgumentException("管理员信息不能为空");
        }
        User user = userRepository.findById(operatorId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        if (user.getRole() != UserRole.ADMIN) {
            throw new IllegalArgumentException("只有管理员可以操作常见问题");
        }
        return user;
    }
}

