package com.tmc.identity;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import java.util.Map;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class IdentityController {
    private static final String EMPLOYEE_ID = "employeeId";

    private final Authenticator authenticator;
    private final QRCodeGenerator generator;
    private final QRCodeValidator validator;

    public IdentityController(Authenticator authenticator, QRCodeGenerator generator,
                              QRCodeValidator validator) {
        this.authenticator = authenticator;
        this.generator = generator;
        this.validator = validator;
    }

    @ModelAttribute
    public void preventCaching(HttpServletResponse response) {
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
    }

    @PostMapping("/auth/login")
    public Employee authenticate(@Valid @RequestBody LoginRequest login,
                                 HttpServletRequest request) {
        requireSameOrigin(request);
        var employee = authenticator.authenticate(login.employeeId(), login.password())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                "Employee ID or password is incorrect"));
        var previousSession = request.getSession(false);
        if (previousSession != null) previousSession.invalidate();
        request.getSession().setAttribute(EMPLOYEE_ID, employee.id());
        return employee;
    }

    @GetMapping("/auth/session")
    public Employee session(HttpServletRequest request) {
        return requireEmployee(request.getSession(false));
    }

    @PostMapping("/auth/logout")
    public Map<String, String> signOut(HttpServletRequest request) {
        requireSameOrigin(request);
        var session = request.getSession(false);
        if (session != null) session.invalidate();
        return Map.of("message", "Signed out");
    }

    @PostMapping("/employees/{id}/qr")
    public QRCode generate(@PathVariable int id, HttpServletRequest request) {
        requireSameOrigin(request);
        var employee = requireEmployee(request.getSession(false));
        if (employee.id() != id) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                "You can only request your own QR code");
        }
        return generator.generateQRCode(employee.id());
    }

    @PostMapping("/validation")
    public QRCodeValidator.ValidationResult validate(@Valid @RequestBody ValidationRequest request) {
        return validator.validate(request.token(), request.factoryId());
    }

    private Employee requireEmployee(HttpSession session) {
        if (session != null && session.getAttribute(EMPLOYEE_ID) instanceof Integer employeeId) {
            var employee = authenticator.findActiveEmployee(employeeId);
            if (employee.isPresent()) return employee.get();
            session.invalidate();
        }
        throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please sign in again");
    }

    private void requireSameOrigin(HttpServletRequest request) {
        if ("cross-site".equals(request.getHeader("Sec-Fetch-Site"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Cross-site request rejected");
        }
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> unauthorized(ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
            .body(Map.of("message", error.getReason() == null ? "Request rejected" : error.getReason()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> invalid(IllegalArgumentException error) {
        return Map.of("message", error.getMessage());
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public Map<String, String> unavailable() {
        return Map.of("message", "Identity service is temporarily unavailable");
    }

    public record LoginRequest(@Positive int employeeId, @NotBlank String password) {}
    public record ValidationRequest(@NotBlank String token, @Positive int factoryId) {}
}
