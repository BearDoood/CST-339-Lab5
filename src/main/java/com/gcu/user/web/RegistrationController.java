package com.gcu.user.web;

import com.gcu.user.RegistrationViewModel;
import com.gcu.user.UserService;
import com.gcu.user.UserValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class RegistrationController
{
    private final UserService userService;

    public RegistrationController(UserService userService)
    {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String showForm(Model model)
    {
        model.addAttribute("registration", new RegistrationViewModel());
        return "register";
    }

    @PostMapping("/register")
    public String submit(@ModelAttribute("registration") RegistrationViewModel registration,
                         BindingResult result, RedirectAttributes redirect)
    {
        try
        {
            userService.register(registration);
            redirect.addFlashAttribute("message", "Account created. You can log in now.");
            return "redirect:/login";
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

        // never send the password back to the browser
        registration.setPassword(null);
        registration.setConfirmPassword(null);
        return "register";
    }
}
