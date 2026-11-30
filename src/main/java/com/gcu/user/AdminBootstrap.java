package com.gcu.user;

import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

// makes sure the admin account exists with a BCrypt hash, the hash comes from configuration so no password is in the code
@Component
public class AdminBootstrap implements ApplicationRunner
{
    private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

    private final UserRepository userRepository;
    private final String adminHash;

    public AdminBootstrap(UserRepository userRepository, @Value("${app.bootstrap-admin-hash:}") String adminHash)
    {
        this.userRepository = userRepository;
        this.adminHash = adminHash;
    }

    @Override
    public void run(ApplicationArguments args)
    {
        Optional<User> existing = userRepository.findByUsername("admin");

        // an old Lab 4 admin with a plain text password can never log in, so it gets the hash
        boolean needsHash = existing.isPresent() && !existing.get().getPassword().startsWith("$2");
        boolean noAdmin = !userRepository.existsByRoleAndEnabled("ADMIN", true);

        if (!needsHash && !noAdmin)
        {
            return;
        }
        if (adminHash == null || adminHash.isBlank())
        {
            log.warn("The admin account needs a BCrypt hash but BOOTSTRAP_ADMIN_HASH is not set");
            return;
        }

        if (!adminHash.startsWith("$2"))
        {
            log.warn("BOOTSTRAP_ADMIN_HASH is not a BCrypt hash, so the admin account was not changed");
            return;
        }

        User admin = existing.orElseGet(User::new);
        admin.setUsername("admin");
        admin.setPassword(adminHash);
        admin.setRole("ADMIN");
        admin.setEnabled(true);
        admin.setPasswordChangeRequired(true);
        userRepository.save(admin);
        log.info("Admin account set from BOOTSTRAP_ADMIN_HASH");
    }
}
