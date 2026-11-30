package com.gcu.user;

import java.util.List;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService
{
    private static final Set<String> ALLOWED_ROLES = Set.of("USER", "ADMIN");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder)
    {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // public registration always makes a USER, the browser never picks the role
    @Transactional
    public void register(RegistrationViewModel vm)
    {
        String username = vm.getUsername() == null ? "" : vm.getUsername().trim();
        String password = vm.getPassword();

        if (username.isEmpty())
        {
            throw new UserValidationException("username", "Username is required");
        }
        if (password == null || password.isEmpty())
        {
            throw new UserValidationException("password", "Password is required");
        }
        if (!password.equals(vm.getConfirmPassword()))
        {
            throw new UserValidationException("confirmPassword", "Passwords do not match");
        }
        if (userRepository.existsByUsername(username))
        {
            throw new UserValidationException("username", "Username is already taken");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("USER");
        user.setEnabled(true);
        user.setPasswordChangeRequired(false);
        userRepository.save(user);
    }

    public User findByUsername(String username)
    {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UserValidationException(null, "User not found"));
    }

    public List<UserSummaryViewModel> listUsers()
    {
        return userRepository.findAll().stream()
            .map(u -> new UserSummaryViewModel(u.getUserId(), u.getUsername(), u.getRole(), u.isEnabled(), u.isPasswordChangeRequired()))
            .toList();
    }

    // admin changes to role, enabled status, and the password change flag
    @Transactional
    public void updateAccount(Long userId, UserAdminViewModel vm)
    {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new UserValidationException(null, "User not found"));

        if (vm.getRole() == null || !ALLOWED_ROLES.contains(vm.getRole()))
        {
            throw new UserValidationException("role", "Role must be USER or ADMIN");
        }

        boolean isActiveAdmin = user.isEnabled() && "ADMIN".equals(user.getRole());
        boolean willBeActiveAdmin = vm.isEnabled() && "ADMIN".equals(vm.getRole());

        // never leave the app without an enabled administrator
        if (isActiveAdmin && !willBeActiveAdmin && userRepository.countByRoleAndEnabled("ADMIN", true) <= 1)
        {
            throw new UserValidationException(null, "The only active administrator cannot be removed or disabled");
        }

        user.setRole(vm.getRole());
        user.setEnabled(vm.isEnabled());
        user.setPasswordChangeRequired(vm.isPasswordChangeRequired());
        userRepository.save(user);
    }

    // the current password is checked with the encoder, this is not a login
    @Transactional
    public void changePassword(String username, PasswordChangeViewModel vm)
    {
        User user = findByUsername(username);

        if (vm.getCurrentPassword() == null || !passwordEncoder.matches(vm.getCurrentPassword(), user.getPassword()))
        {
            throw new UserValidationException("currentPassword", "Current password is not correct");
        }
        if (vm.getNewPassword() == null || vm.getNewPassword().isEmpty())
        {
            throw new UserValidationException("newPassword", "New password is required");
        }
        if (!vm.getNewPassword().equals(vm.getConfirmPassword()))
        {
            throw new UserValidationException("confirmPassword", "Passwords do not match");
        }
        if (passwordEncoder.matches(vm.getNewPassword(), user.getPassword()))
        {
            throw new UserValidationException("newPassword", "Choose a different password");
        }

        user.setPassword(passwordEncoder.encode(vm.getNewPassword()));
        user.setPasswordChangeRequired(false);
        userRepository.save(user);
    }
}
