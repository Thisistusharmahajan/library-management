package com.example.library.controller;

import com.example.library.entity.Issue;
import com.example.library.service.IssueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map; // Added missing import

@RestController
@RequestMapping("/api")
public class IssueController {
    @Autowired
    private IssueService issueService;

    @PostMapping("/student/issue")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<Issue> requestBook(@RequestBody Map<String, Long> body) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(issueService.requestBook(Long.parseLong(username), body.get("bookId")));
    }

    @GetMapping("/student/issues")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<List<Issue>> getUserIssues() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return ResponseEntity.ok(issueService.findByUser(Long.parseLong(username)));
    }

    @GetMapping("/admin/issues")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<Issue>> getAllIssues() {
        return ResponseEntity.ok(issueService.findAll());
    }

    @PutMapping("/admin/issue/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Issue> approveIssue(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.approveIssue(id));
    }

    @PutMapping("/admin/issue/{id}/return")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Issue> returnBook(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.returnBook(id));
    }

    @PutMapping("/admin/issue/{id}/deny")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Issue> denyIssue(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.denyIssue(id));
    }
}