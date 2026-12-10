package org.example.controller;

import lombok.RequiredArgsConstructor;
import org.example.domain.Employee;
import org.example.domain.Schedule;
import org.example.domain.Shift;
import org.example.service.EmployeeService;
import org.example.service.ScheduleService;
import org.example.service.SchedulingService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/schedule")
public class ScheduleController {

    private final ScheduleService scheduleService;
    private final SchedulingService schedulingService;
    private final EmployeeService employeeService;


    @GetMapping
    public List<Schedule> getAllSchedule(){
        return scheduleService.getAllSchedule();}

    @GetMapping("/unfilled")
    public List<Shift> getUnfilledShift(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){return schedulingService.getUnfilledShifts(date);}

    @GetMapping("/hours")
    public Long getEmployeeHours(@RequestParam Long employeeId, @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        Employee employee = employeeService.getEmployeeById(employeeId);
        return scheduleService.getAssignedMinutes(employee, date);
    }

    @PostMapping("/auto")
    public List<Schedule> autoAssignWeek(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date){
        return schedulingService.autoAssignWeek(date);
    }



    @DeleteMapping("/{scheduleId}")
    public void deleteSchedule(@PathVariable Long scheduleId){
        scheduleService.deleteSchedule(scheduleId);
    }
}
