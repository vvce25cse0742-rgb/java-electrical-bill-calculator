package com.electricbill.controller;

import com.electricbill.model.BillBreakdown;
import com.electricbill.model.BillRequest;
import com.electricbill.model.ConnectionType;
import com.electricbill.service.BillCalculatorService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

/**
 * MVC controller serving the Electric Bill Calculator page and handling form submissions.
 */
@Controller
public class BillController {

    private final BillCalculatorService billCalculatorService;

    public BillController(BillCalculatorService billCalculatorService) {
        this.billCalculatorService = billCalculatorService;
    }

    @ModelAttribute
    public void populateReferenceData(Model model) {
        model.addAttribute("connectionTypes", ConnectionType.values());
        model.addAttribute("tariffPlans", billCalculatorService.getAllTariffPlans());
    }

    @GetMapping("/")
    public String showCalculator(Model model) {
        if (!model.containsAttribute("billRequest")) {
            BillRequest defaults = new BillRequest();
            defaults.setConnectionType(ConnectionType.RESIDENTIAL);
            defaults.setSanctionedLoadKw(3.0);
            defaults.setUnitsConsumed(250.0);
            defaults.setTaxPercentage(5.0);
            model.addAttribute("billRequest", defaults);
        }
        return "index";
    }

    @GetMapping("/calculate")
    public String redirectCalculateGet() {
        return "redirect:/";
    }

    @PostMapping("/calculate")
    public String calculateBill(
            @Valid @ModelAttribute("billRequest") BillRequest billRequest,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            return "index";
        }

        BillBreakdown breakdown = billCalculatorService.calculateBill(billRequest);
        model.addAttribute("bill", breakdown);
        return "index";
    }
}
