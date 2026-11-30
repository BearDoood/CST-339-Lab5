package com.gcu.user.web;

import com.gcu.user.UserAdminViewModel;
import com.gcu.user.UserService;
import com.gcu.user.UserValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

// no role checks here, SecurityConfig limits /admin/** to ADMIN
@Controller
public class UserAdminController
{
    private final UserService userService;

    public UserAdminController(UserService userService)
    {
        this.userService = userService;
    }

    @GetMapping("/admin/users")
    public String list(Model model)
    {
        model.addAttribute("users", userService.listUsers());
        return "admin/users";
    }

    @PostMapping("/admin/users/{id}")
    public String update(@PathVariable Long id, @ModelAttribute UserAdminViewModel form, RedirectAttributes redirect)
    {
        try
        {
            userService.updateAccount(id, form);
            redirect.addFlashAttribute("message", "User updated");
        }
        catch (UserValidationException e)
        {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }
}
