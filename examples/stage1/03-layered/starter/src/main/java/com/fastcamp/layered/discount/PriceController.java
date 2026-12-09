package com.fastcamp.layered.discount;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PriceController {

    private final PriceService priceService;

    public PriceController(PriceService priceService) {
        this.priceService = priceService;
    }

    // http://localhost:8080/price
    @GetMapping("/price")
    public String price() {
        return priceService.compare(20000);
    }
}
