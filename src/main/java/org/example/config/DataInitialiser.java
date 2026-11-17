package org.example.config;

import lombok.RequiredArgsConstructor;
import org.example.domain.Availability;
import org.example.domain.Employee;
import org.example.domain.Shift;
import org.example.repository.AvailabilityRepository;
import org.example.repository.EmployeeRepository;
import org.example.repository.ShiftRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Component
@RequiredArgsConstructor
public class DataInitialiser implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final AvailabilityRepository availabilityRepository;
    private final ShiftRepository shiftRepository;

    @Override
    public void run(String... args) throws Exception {


        Employee employee = new Employee();
        Employee employee2 = new Employee();
        Employee employee3 = new Employee();
        Employee employee4 = new Employee();

        employee.setSenior(true);
        employee.setMaxHour(40L);
        employee.setName("James");

        employee2.setSenior(false);
        employee2.setMaxHour(20L);
        employee2.setName("b");

        employee3.setSenior(false);
        employee3.setMaxHour(30L);
        employee3.setName("c");

        employee4.setSenior(true);
        employee4.setMaxHour(null);
        employee4.setName("d");


        employeeRepository.save(employee);
        employeeRepository.save(employee2);
        employeeRepository.save(employee3);
        employeeRepository.save(employee4);


        Availability availability = new Availability();

        availability.setEmployee(employee);
        availability.setAvailability(false);
        availability.setDayOfWeek(DayOfWeek.WEDNESDAY);

        availabilityRepository.save(availability);

        LocalDate date = LocalDate.of(2026, 11, 16);


        for (int i = 0; i < 5; i++) {
            Shift shift = new Shift();
            Shift shiftSenior = new Shift();

            shift.setDate(date.plusDays(i));
            shift.setStartTime(LocalTime.of(9, 30));
            shift.setEndTime(LocalTime.of(16, 0));
            shift.setNeedSenior(false);

            shiftSenior.setDate(date.plusDays(i));
            shiftSenior.setStartTime(LocalTime.of(16, 0));
            shiftSenior.setEndTime(LocalTime.of(23, 0));
            shiftSenior.setNeedSenior(true);

            if (i == 4) {
                Shift shiftFriday = new Shift();
                shiftFriday.setDate(date.plusDays(i));
                shiftFriday.setStartTime(LocalTime.of(16, 0));
                shiftFriday.setEndTime(LocalTime.of(1, 0));
                shiftFriday.setNeedSenior(true);

                shiftRepository.save(shiftFriday);

            }

            shiftRepository.save(shiftSenior);
            shiftRepository.save(shift);


        }

    }


}
