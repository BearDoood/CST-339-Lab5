package com.gcu.security;

import java.util.Collection;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.User;

// regular spring security user plus the password change flag from our table
public class AppUserDetails extends User
{
    private final boolean passwordChangeRequired;

    public AppUserDetails(String username, String password, boolean enabled,
                          Collection<? extends GrantedAuthority> authorities, boolean passwordChangeRequired)
    {
        super(username, password, enabled, true, true, true, authorities);
        this.passwordChangeRequired = passwordChangeRequired;
    }

    public boolean isPasswordChangeRequired()
    {
        return passwordChangeRequired;
    }
}
