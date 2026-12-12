package com.interviewforge.user;

import com.interviewforge.auth.AppPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.nio.charset.StandardCharsets;

@Service
public class AccountLifecycleService {
    private final UserAccountRepository accounts;
    private final PasswordEncoder passwordEncoder;

    public AccountLifecycleService(UserAccountRepository accounts, PasswordEncoder passwordEncoder) {
        this.accounts = accounts;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void deleteAccount(AppPrincipal principal, String passwordConfirmation) {
        if (passwordConfirmation.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new PasswordConfirmationFailedException();
        }
        UserAccount account = accounts.findById(principal.userId())
                .orElseThrow(() -> new com.interviewforge.questionbank.ResourceNotFoundException("User", principal.userId()));
        if (!passwordEncoder.matches(passwordConfirmation, account.getPasswordHash())) {
            throw new PasswordConfirmationFailedException();
        }
        accounts.delete(account);
        accounts.flush();
    }
}
