package org.example.service;



import org.example.domain.Availability;
import org.example.domain.Employee;
import org.example.domain.Schedule;
import org.example.domain.Shift;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SchedulingServiceTest {

    Employee employee;
    Shift shift;
    LocalDate date;
    Schedule schedule;

    @Mock
    AvailabilityService availabilityService;
    @Mock
    ScheduleService scheduleService;
    @Mock
    EmployeeService employeeService;
    @Mock
    ShiftService shiftService;

    @InjectMocks
    SchedulingService schedulingService;

    @BeforeEach
    void setUp(){
        employee = new Employee();
        shift = new Shift();
        date = LocalDate.of(2026, 10, 21);
        shift.setDate(date);
    }
   @Test
   void notEligible_returnFalse(){

       Availability availability = new Availability();

       availability.setAvailability(false);

       when(availabilityService.getByEmployeeAndDay(employee, date.getDayOfWeek()))
               .thenReturn(Optional.of(availability));

       boolean result = schedulingService.isEligible(employee, shift);
       assertFalse(result);



   }

   @Test
    void exceedMaxhour_returnFalse(){


       employee.setMaxHour(25L);
       Long assignedMinutes = 1380L;

       when(scheduleService.getAssignedMinutes(employee,date))
               .thenReturn(assignedMinutes);

       shift.setStartTime((LocalTime.of(10,0)));
       shift.setEndTime(LocalTime.of(15,0));


       boolean result = schedulingService.isEligible(employee, shift);
       assertFalse(result);
   }


   @Test
    void exactlyMaxhour_returnTrue(){


       Long assignedMinutes = 1380L;
       employee.setMaxHour(25L);

       when(scheduleService.getAssignedMinutes(employee, date)
               ).thenReturn(assignedMinutes);

       shift.setStartTime((LocalTime.of(10,0)));
       shift.setEndTime(LocalTime.of(12,0));

       boolean result = schedulingService.isEligible(employee, shift);
       assertTrue(result);
   }

    @Test
    void SeniorRequireANDnotSenior_returnFalse(){


        shift.setNeedSenior(true);
        employee.setSenior(false);

        boolean result = schedulingService.isEligible(employee, shift);
        assertFalse(result);

    }

    @Test
    void SeniorRequireANDisSenior_returnTrue(){


        shift.setNeedSenior(true);
        employee.setSenior(true);

        boolean result = schedulingService.isEligible(employee, shift);
        assertTrue(result);
    }


    @Test
    void scheduleAlreadyAssigned_returnEmptyOptional(){

        boolean exist = true;

        when(scheduleService.existsByShift(shift))
                .thenReturn(exist);



        Optional<Schedule> result = schedulingService.autoAssign(shift);
        assertTrue(result.isEmpty());

        verify(scheduleService, never()).saveSchedule(any());

    }

    @Test
    void noneEligibleEmployee_returnEmptyOptional(){
        boolean exist = false;
        when(scheduleService.existsByShift(shift))
                .thenReturn(exist);

        shift.setNeedSenior(true);
        employee.setSenior(false);

        List<Employee> employeeListMock = new ArrayList<>();
        employeeListMock.add(employee);
        when(employeeService.getAllEmployee())
                .thenReturn(employeeListMock);



        Optional<Schedule> result = schedulingService.autoAssign(shift);
        assertTrue(result.isEmpty());

        verify(scheduleService, never()).saveSchedule(any());
    }

    @Test
    void overTwoEmployeeEligible_assignToLowerAssignedHoursEmployee(){
        Employee employeeA = new Employee();
        Employee employeeB = new Employee();
        Employee employeeC = new Employee();

        employeeA.setName("A");
        employeeB.setName("B");
        employeeC.setName("C");

        List<Employee> employeeListMock = List.of(employeeA, employeeB, employeeC);

        when(employeeService.getAllEmployee())
                .thenReturn(employeeListMock);

        long assignedHourA = 35L;
        long assignedHourB = 10L;
        long assignedHourC = 5L;


        when(scheduleService.getAssignedMinutes(employeeA, shift.getDate()))
                .thenReturn(assignedHourA);
        when(scheduleService.getAssignedMinutes(employeeB, shift.getDate()))
                .thenReturn(assignedHourB);
        when(scheduleService.getAssignedMinutes(employeeC, shift.getDate()))
                .thenReturn(assignedHourC);

//invocationOnMock
        when(scheduleService.saveSchedule(any()))
                .thenAnswer(inv -> inv.getArgument(0));


        Optional<Schedule> result = schedulingService.autoAssign(shift);




        assertEquals(employeeC, result.get().getEmployee());




    }

    @Test
    void lowestAssignedIsIneligible_picksNextLowestEligible(){
        Employee employeeA = new Employee();
        Employee employeeB = new Employee();
        Employee employeeC = new Employee();

        employeeA.setName("A");
        employeeB.setName("B");
        employeeC.setName("C");
        employeeA.setSenior(true);
        employeeB.setSenior(true);
        employeeC.setSenior(false);

        shift.setNeedSenior(true);


        List<Employee> employeeListMock = List.of(employeeA, employeeB, employeeC);

        when(employeeService.getAllEmployee())
                .thenReturn(employeeListMock);

        long assignedHourA = 35L;
        long assignedHourB = 10L;


        when(scheduleService.getAssignedMinutes(employeeA, shift.getDate()))
                .thenReturn(assignedHourA);
        when(scheduleService.getAssignedMinutes(employeeB, shift.getDate()))
                .thenReturn(assignedHourB);


//invocationOnMock
        when(scheduleService.saveSchedule(any()))
                .thenAnswer(inv -> inv.getArgument(0));


        Optional<Schedule> result = schedulingService.autoAssign(shift);

        assertEquals(employeeB, result.get().getEmployee());

    }

    @Test
    void allocatedShift_isExcludedFromResult(){
        List<Shift> shiftList = new ArrayList<>();
        List<Shift> result;
        Shift allocatedShift = new Shift();
        allocatedShift.setNeedSenior(true);
        Shift notAllocatedShift = new Shift();
        allocatedShift.setDate(date);
        notAllocatedShift.setDate(date);
        shiftList.add(allocatedShift);
        shiftList.add(notAllocatedShift);

        when(shiftService.getShiftsBetweenDate(any(),any())).thenReturn(shiftList);

        when(scheduleService.existsByShift(allocatedShift)).thenReturn(true);
        when(scheduleService.existsByShift(notAllocatedShift)).thenReturn(false);


        result = schedulingService.getUnfilledShifts(date);

        assertEquals(1, result.size());
        assertEquals(notAllocatedShift, result.get(0));




    }
}
