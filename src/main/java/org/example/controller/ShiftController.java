package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.domain.Shift;
import org.example.service.ShiftService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/shift")
public class ShiftController {

    private final ShiftService shiftService;

    @GetMapping
    public List<Shift> getAllShift(){
        return shiftService.getAllShift();
    }


    @PostMapping
    public Shift saveShift(@RequestBody Shift shift) {return shiftService.saveShift(shift);}

    @DeleteMapping("/{shiftId}")
    public void deleteShift(@PathVariable Long shiftId){
        shiftService.deleteShift(shiftId);
    }


}
