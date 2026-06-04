package com.ecocalc.controller;

import com.ecocalc.model.FootprintRequest;
import com.ecocalc.model.FootprintResult;
import com.ecocalc.service.CalculatorService;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for the EcoCalc v2 Carbon Footprint Calculator.
 */
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class CalculatorController {

    private final CalculatorService calculatorService;

    public CalculatorController(CalculatorService calculatorService) {
        this.calculatorService = calculatorService;
    }

    /**
     * Calculate the carbon footprint from the user's lifestyle inputs.
     *
     * @param request All lifestyle inputs (transportation, energy, food, shopping)
     * @return Detailed breakdown with scores, badges, suggestions, and benchmarks
     */
    @PostMapping("/calculate")
    public FootprintResult calculate(@RequestBody FootprintRequest request) {
        return calculatorService.calculate(request);
    }
}
