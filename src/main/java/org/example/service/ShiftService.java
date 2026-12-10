package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.Shift;
import org.example.exception.NotFoundException;
import org.example.repository.ShiftRepository;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ShiftService {

    private final ShiftRepository shiftRepository;

    public List<Shift> getAllShift(){
        return shiftRepository.findAll();
    }

    public List<Shift> getShiftsBetweenDate(LocalDate start, LocalDate end){

        return shiftRepository.findByDateBetween(start, end);
    }

    public Shift getShitById(Long shiftId){
        return shiftRepository.findById(shiftId)
            .orElseThrow(()-> new NotFoundException("Shift not found: " + shiftId));
    }

    public Shift saveShift(Shift shift){return shiftRepository.save(shift);}

    public void deleteShift(Long shiftId){
        Shift shift = getShitById(shiftId);
        shiftRepository.delete(shift);

    }



}
