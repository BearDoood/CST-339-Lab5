package com.gcu.security;

import com.gcu.user.UserRepository;
import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AppUserDetailsService implements UserDetailsService
{
    private final UserRepository userRepository;

    public AppUserDetailsService(UserRepository userRepository)
    {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException
    {
        com.gcu.user.User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        // the table stores USER or ADMIN, so the ROLE_ prefix is added here once
        // the password is the stored hash, spring security does the comparing
        return new AppUserDetails(
            user.getUsername(),
            user.getPassword(),
            user.isEnabled(),
            List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())),
            user.isPasswordChangeRequired());
    }
}
