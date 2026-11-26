package com.electricbill.controller;

import com.electricbill.service.BillCalculatorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(BillController.class)
@Import(BillCalculatorService.class)
class BillControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void getHomePageRendersCalculatorFormAndSliders() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeExists("billRequest", "connectionTypes", "tariffPlans"))
                .andExpect(content().string(containsString("VoltBill Electric Bill Calculator")))
                .andExpect(content().string(containsString("unitsConsumedSlider")))
                .andExpect(content().string(containsString("₹3.50/kWh")));
    }

    @Test
    void getCalculateRedirectsToHome() throws Exception {
        mockMvc.perform(get("/calculate"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void postValidBillRequestRendersInrBreakdownTable() throws Exception {
        mockMvc.perform(post("/calculate")
                        .param("consumerName", "Priya Nair")
                        .param("connectionType", "RESIDENTIAL")
                        .param("sanctionedLoadKw", "3.0")
                        .param("unitsConsumed", "250")
                        .param("taxPercentage", "5.0"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeHasNoErrors("billRequest"))
                .andExpect(model().attributeExists("bill"))
                .andExpect(content().string(containsString("Electricity Bill Breakdown")))
                .andExpect(content().string(containsString("Priya Nair")))
                .andExpect(content().string(containsString("100 kWh")))
                .andExpect(content().string(containsString("50 kWh")))
                .andExpect(content().string(containsString("₹1,601.25")));
    }

    @Test
    void postInvalidBillRequestShowsValidationErrors() throws Exception {
        mockMvc.perform(post("/calculate")
                        .param("consumerName", "")
                        .param("connectionType", "RESIDENTIAL")
                        .param("sanctionedLoadKw", "0")
                        .param("unitsConsumed", "-10")
                        .param("taxPercentage", "5.0"))
                .andExpect(status().isOk())
                .andExpect(view().name("index"))
                .andExpect(model().attributeHasFieldErrors(
                        "billRequest", "consumerName", "sanctionedLoadKw", "unitsConsumed"))
                .andExpect(model().attributeDoesNotExist("bill"));
    }
}
