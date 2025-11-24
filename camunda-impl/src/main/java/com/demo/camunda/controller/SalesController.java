package com.demo.camunda.controller;

import com.demo.common.model.SalesQualificationRequest;
import com.demo.camunda.service.WorkflowService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SalesController {

    private static final Logger logger = LoggerFactory.getLogger(SalesController.class);

    @Autowired
    private WorkflowService workflowService;

    @GetMapping("/")
    public String showForm(Model model) {
        model.addAttribute("request", new SalesQualificationRequest());
        model.addAttribute("engine", "Camunda Platform 8");
        return "sales-form";
    }

    @PostMapping("/submit")
    public String submitForm(@Valid @ModelAttribute("request") SalesQualificationRequest request,
                           BindingResult bindingResult,
                           Model model,
                           RedirectAttributes redirectAttributes) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("engine", "Camunda Platform 8");
            return "sales-form";
        }

        try {
            String processInstanceKey = workflowService.startSalesQualificationProcess(request);
            redirectAttributes.addFlashAttribute("success", true);
            redirectAttributes.addFlashAttribute("processId", processInstanceKey);
            redirectAttributes.addFlashAttribute("companyName", request.getCompanyName());
            logger.info("Successfully started workflow for company: {}, Process Instance: {}",
                    request.getCompanyName(), processInstanceKey);
        } catch (Exception e) {
            logger.error("Error starting workflow", e);
            redirectAttributes.addFlashAttribute("error", true);
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }

        return "redirect:/result";
    }

    @GetMapping("/result")
    public String showResult(Model model) {
        model.addAttribute("engine", "Camunda Platform 8");
        return "result";
    }
}
