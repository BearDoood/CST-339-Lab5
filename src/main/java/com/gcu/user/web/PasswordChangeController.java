package com.gcu.user.web;

import com.gcu.user.PasswordChangeViewModel;
import com.gcu.user.UserService;
import com.gcu.user.UserValidationException;
import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PasswordChangeController
{
    private final UserService userService;

    public PasswordChangeController(UserService userService)
    {
        this.userService = userService;
    }

    @GetMapping("/password/change")
    public String showForm(Model model)
    {
        model.addAttribute("passwordChange", new PasswordChangeViewModel());
        return "change-password";
    }

    // the username comes from the login session, never from the form
    @PostMapping("/password/change")
    public String submit(@ModelAttribute("passwordChange") PasswordChangeViewModel passwordChange,
                         BindingResult result, Principal principal, RedirectAttributes redirect)
    {
        try
        {
            userService.changePassword(principal.getName(), passwordChange);
            redirect.addFlashAttribute("message", "Password updated");
            return "redirect:/";
        }
        catch (UserValidationException e)
        {
            if (e.getField() != null)
            {
                result.rejectValue(e.getField(), "invalid", e.getMessage());
            }
            else
            {
                result.reject("invalid", e.getMessage());
            }
        }

        passwordChange.setCurrentPassword(null);
        passwordChange.setNewPassword(null);
        passwordChange.setConfirmPassword(null);
        return "change-password";
    }
}
