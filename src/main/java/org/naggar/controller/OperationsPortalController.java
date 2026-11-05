package org.naggar.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/")
public class OperationsPortalController {

    @GetMapping({ "/", "dashboard"})
    public String dashboard(Model model) {
        model.addAttribute("activePage", "dashboard");
        return "dashboard";
    }

    @GetMapping("copilot")
    public String copilot(Model model) {
        model.addAttribute("activePage", "copilot");
        return "copilot";
    }

    @GetMapping("approvals")
    public String approvals(Model model) {
        model.addAttribute("activePage", "approvals");
        return "approvals";
    }

    @GetMapping("knowledge")
    public String knowledge(Model model) {
        model.addAttribute("activePage", "knowledge");
        return "knowledge";
    }

    @GetMapping("audit")
    public String audit(Model model) {
        model.addAttribute("activePage", "audit");
        return "audit";
    }
}
