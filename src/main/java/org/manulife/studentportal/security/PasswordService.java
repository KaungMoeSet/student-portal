package org.manulife.studentportal.security;

import lombok.RequiredArgsConstructor;
import org.manulife.studentportal.dto.GeneratedPassword;
import org.manulife.studentportal.utils.RandomPasswordGenerator;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PasswordService {

    private final PasswordEncoder passwordEncoder;

    public GeneratedPassword createPassword(String rawPassword) {

        String passwordToUse = rawPassword;
        if (passwordToUse == null || passwordToUse.isBlank()) {
            passwordToUse = RandomPasswordGenerator.generateRandomPassword(8);
        }

        return new GeneratedPassword(
                passwordToUse,
                passwordEncoder.encode(passwordToUse)
        );
    }
}
