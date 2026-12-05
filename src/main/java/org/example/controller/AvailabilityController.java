package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.domain.Availability;
import org.example.service.AvailabilityService;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/availability")
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    @GetMapping
    public List<Availability> getAllAvailability(){
        return availabilityService.getAllAvailability();
    }

    @PostMapping
    public Availability saveAvailability(@RequestBody Availability availability){
        return availabilityService.saveAvailability(availability);
    }

    @DeleteMapping("/{availabilityId}")
    public void deleteAvailability(@PathVariable Long availabilityId){
        availabilityService.deleteAvailability(availabilityId);
    }
}
