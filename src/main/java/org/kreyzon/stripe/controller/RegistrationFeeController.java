package org.kreyzon.stripe.controller;

import org.kreyzon.stripe.entity.RegistrationFee;
import org.kreyzon.stripe.service.RegistrationFeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/registrationfees")
public class RegistrationFeeController {
    @Autowired
    private RegistrationFeeService registrationFeeService;

    @PostMapping
    public RegistrationFee createRegistrationFee(@RequestBody RegistrationFee registrationFee) {
        return registrationFeeService.createRegistrationFee(registrationFee);
    }

    @GetMapping
    public List<RegistrationFee> getAllRegistrationFees() {
        return registrationFeeService.getAllRegistrationFees();
    }

    @GetMapping("/{id}")
    public ResponseEntity<RegistrationFee> getRegistrationFeeById(@PathVariable Long id) {
        return registrationFeeService.getRegistrationFeeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


}
