package com.gcu.user;

// what the admin table shows, there is no password here on purpose
public class UserSummaryViewModel
{
    private final Long userId;
    private final String username;
    private final String role;
    private final boolean enabled;
    private final boolean passwordChangeRequired;

    public UserSummaryViewModel(Long userId, String username, String role, boolean enabled, boolean passwordChangeRequired)
    {
        this.userId = userId;
        this.username = username;
        this.role = role;
        this.enabled = enabled;
        this.passwordChangeRequired = passwordChangeRequired;
    }

    public Long getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getRole() { return role; }
    public boolean isEnabled() { return enabled; }
    public boolean isPasswordChangeRequired() { return passwordChangeRequired; }
}
