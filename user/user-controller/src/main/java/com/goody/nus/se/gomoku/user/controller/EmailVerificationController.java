package com.goody.nus.se.gomoku.user.controller;

import com.goody.nus.se.gomoku.user.api.request.UserEmailVerifyRequest;
import com.goody.nus.se.gomoku.user.security.service.IEmailService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/verify/send-email")
@RequiredArgsConstructor
public class EmailVerificationController {
    private final IEmailService emailService;

    @PostMapping("/send")
    public String sendVerificationCode(@RequestBody UserEmailVerifyRequest request) {
        emailService.sendVerificationCode(request.getEmail());
        return "Verification code sent to " + request.getEmail();
    }
}
