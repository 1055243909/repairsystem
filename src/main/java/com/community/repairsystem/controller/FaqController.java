package com.community.repairsystem.controller;

import com.community.repairsystem.dto.FaqRequest;
import com.community.repairsystem.service.FaqService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/faqs")
public class FaqController {

    @Autowired
    private FaqService faqService;

    @GetMapping("/active")
    public ResponseEntity<?> getActiveFaqs() {
        return ResponseEntity.ok(faqService.getActiveFaqs());
    }

    @GetMapping("/admin/all")
    public ResponseEntity<?> getAllFaqs() {
        return ResponseEntity.ok(faqService.getAllFaqs());
    }

    @PostMapping
    public ResponseEntity<?> createFaq(@RequestBody FaqRequest request) {
        try {
            return ResponseEntity.ok(faqService.createFaq(request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateFaq(@PathVariable Long id, @RequestBody FaqRequest request) {
        try {
            return ResponseEntity.ok(faqService.updateFaq(id, request));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteFaq(@PathVariable Long id, @RequestParam Long operatorId) {
        try {
            faqService.deleteFaq(id, operatorId);
            return ResponseEntity.ok(Map.of("success", true, "message", "常见问题已删除"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

