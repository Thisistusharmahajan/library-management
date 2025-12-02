package com.example.library.service;

import com.example.library.entity.Book;
import com.example.library.entity.Issue;
import com.example.library.entity.User;
import com.example.library.repository.IssueRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class IssueService {
    @Autowired
    private IssueRepository issueRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private UserService userService;

    public Issue requestBook(Long userId, Long bookId) {
        Book book = bookService.findById(bookId);
        if (book == null || !book.isAvailable()) {
            throw new RuntimeException("Book not available");
        }
        User user = userService.findByUsername(userService.loadUserByUsername(userId.toString()).getUsername());
        Issue issue = new Issue();
        issue.setUser(user);
        issue.setBook(book);
        issue.setStatus(Issue.Status.REQUESTED);
        return issueRepository.save(issue);
    }

    public List<Issue> findByUser(Long userId) {
        User user = userService.findByUsername(userService.loadUserByUsername(userId.toString()).getUsername());
        return issueRepository.findByUser(user);
    }

    public List<Issue> findAll() {
        return issueRepository.findAll();
    }

    public Issue approveIssue(Long issueId) {
        Issue issue = issueRepository.findById(issueId).orElseThrow(() -> new RuntimeException("Issue not found"));
        if (issue.getStatus() == Issue.Status.REQUESTED) {
            issue.setStatus(Issue.Status.ISSUED);
            issue.setIssueDate(new Date());
            Book book = issue.getBook();
            book.setAvailable(false);
            bookService.save(book);
            return issueRepository.save(issue);
        }
        throw new RuntimeException("Cannot approve issue");
    }

    public Issue returnBook(Long issueId) {
        Issue issue = issueRepository.findById(issueId).orElseThrow(() -> new RuntimeException("Issue not found"));
        if (issue.getStatus() == Issue.Status.ISSUED) {
            issue.setStatus(Issue.Status.RETURNED);
            issue.setReturnDate(new Date());
            Book book = issue.getBook();
            book.setAvailable(true);
            bookService.save(book);
            return issueRepository.save(issue);
        }
        throw new RuntimeException("Cannot return book");
    }

    public Issue denyIssue(Long issueId) {
        Issue issue = issueRepository.findById(issueId).orElseThrow(() -> new RuntimeException("Issue not found"));
        if (issue.getStatus() == Issue.Status.REQUESTED) {
            issue.setStatus(Issue.Status.DENIED);
            return issueRepository.save(issue);
        }
        throw new RuntimeException("Cannot deny issue");
    }
}