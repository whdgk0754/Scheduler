package org.example.service;


import lombok.RequiredArgsConstructor;
import org.example.domain.Employee;
import org.example.exception.NotFoundException;
import org.example.repository.EmployeeRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

//    public EmployeeService(EmployeeRepository employeeRepository){
//        this.employeeRepository = employeeRepository;
//    }

    public List<Employee> getAllEmployee(){
        return employeeRepository.findAll();

    }

    public Employee getEmployeeById(Long id){
        return employeeRepository.findById(id)
                .orElseThrow(()-> new NotFoundException("Employee not found: " + id));
    }

    public Employee saveEmployee(Employee employee){return employeeRepository.save(employee);}

    public void deleteEmployee(Long employeeId) {
        Employee employee = getEmployeeById(employeeId);
        employeeRepository.delete(employee);
    }



}
