package com.pagepulse.controller;

import com.pagepulse.dto.AuditReport;
import com.pagepulse.dto.AuditRequest;
import com.pagepulse.service.AuditService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

// CLASS: AuditController - the "controller" layer. Its only job is to sit at the HTTP boundary:
// receive a request, hand it to the service, return whatever the service gives back.
// @RestController = @Controller + @ResponseBody, so every method's return value is
// automatically serialized to JSON instead of treated as a view name.
@RestController
@RequestMapping("/api")
// @CrossOrigin lets the React dev server (a different origin, e.g. localhost:5173) call this
// API from the browser during local development without the browser blocking it as CORS.
@CrossOrigin(origins = "*")
public class AuditController {

    // FIELD: auditService - the dependency this controller needs to do real work.
    private final AuditService auditService;

    // CONSTRUCTOR: Spring sees this constructor and automatically injects an AuditService
    // instance into it (constructor injection - the recommended way over @Autowired on a field).
    public AuditController(AuditService auditService) {
        this.auditService = auditService;
    }

    // METHOD: auditUrl - handles POST /api/audit.
    // @Valid triggers the @NotBlank check on AuditRequest BEFORE this method body even runs;
    // if it fails, GlobalExceptionHandler.handleValidation() catches it, not this method.
    @PostMapping("/audit")
    public ResponseEntity<AuditReport> auditUrl(@Valid @RequestBody AuditRequest request) {
        AuditReport report = auditService.audit(request.getUrl());
        return ResponseEntity.ok(report);
    }

    // METHOD: health - a tiny convenience endpoint so you (or a deploy platform's health check)
    // can confirm the server is up without triggering an actual page fetch.
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Page Pulse is running");
    }
}
