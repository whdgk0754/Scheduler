package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.domain.Availability;
import org.example.domain.Employee;
import org.example.domain.Schedule;
import org.example.domain.Shift;
import org.springframework.data.util.Optionals;
import org.springframework.stereotype.Service;


import javax.swing.text.html.Option;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor


public class SchedulingService {

    private final AvailabilityService availabilityService;
    private final ShiftService shiftService;
    private final ScheduleService scheduleService;
    private final EmployeeService employeeService;

    private LocalDate getWeekStart(LocalDate date){
        return date.with(DayOfWeek.MONDAY);
    }

    public boolean isEligible(Employee employee, Shift shift){
            Optional<Availability> availability = availabilityService.getByEmployeeAndDay
                    (employee, shift.getDate().getDayOfWeek());



            //encounter null result from availability
            if(availability.isPresent() && Boolean.FALSE.equals(availability.get().getAvailability())) {
                return false;
            }



            //
            if(shift.isNeedSenior() && !employee.isSenior()){
                return false;
            }


            Long maxHour = employee.getMaxHour();
            if(maxHour != null) {

                LocalDate date = shift.getDate();
                long sumOfMinutes = (scheduleService.getAssignedMinutes(employee, date));

                //compare the limit on max hour (should be discussed if employee has no limit on max hour
                if (sumOfMinutes + shift.calculateMinutes() > (maxHour * 60)) {
                    return false;
                }
            }

                return true;




    }

    public Optional<Schedule> autoAssign(Shift shift){

        if(scheduleService.existsByShift(shift)){
            return Optional.empty();
        }

        List<Employee> employeeList = employeeService.getAllEmployee();




        Employee suitableEmployee = null;
        long employeeMinutes = Long.MAX_VALUE;

        for(Employee e : employeeList){

            if(!isEligible(e, shift)){
                continue;
            }

            long currentMinutes = scheduleService.getAssignedMinutes(e, shift.getDate());

            if( currentMinutes < employeeMinutes){
                suitableEmployee = e;
                employeeMinutes = currentMinutes;
            }



        }
        if(suitableEmployee==null){
            return Optional.empty();
        }


        Schedule schedule = new Schedule();
        schedule.setEmployee(suitableEmployee);
        schedule.setShift(shift);


        Schedule savedSchedule = scheduleService.saveSchedule(schedule);
        return Optional.of(savedSchedule);
    }

    public List<Schedule> autoAssignWeek(LocalDate date ){

        List<Schedule> scheduleList = new ArrayList<>();
        List<Shift> shiftList;
        LocalDate weekStart = date.with(DayOfWeek.MONDAY);
        LocalDate weekEnd = weekStart.plusDays(6);
        shiftList = shiftService.getShiftsBetweenDate(weekStart, weekEnd);
        Schedule schedule;


        shiftList.sort(Comparator.comparing(Shift::isNeedSenior).reversed());

        for(Shift s : shiftList) {

            Optional<Schedule> scheduleOptional = autoAssign(s);

//            should be returned unfilled shifts and check with(existsByShift method)
            if (scheduleOptional.isPresent()) {
                schedule = scheduleOptional.get();

                scheduleList.add(schedule);



            }
        }





        return scheduleList;
    }


    public List<Shift> getUnfilledShifts(LocalDate date){


        List<Shift> unfilledShiftList = new ArrayList<>();
        LocalDate weekStart = getWeekStart(date);
        LocalDate weekEnd  = weekStart.plusDays(6);
        List<Shift> weeklyShiftList = shiftService.getShiftsBetweenDate(weekStart, weekEnd);

        for(Shift s: weeklyShiftList){
            if(!scheduleService.existsByShift(s)){
                unfilledShiftList.add(s);
            }


        }




        return unfilledShiftList;
    }

}
