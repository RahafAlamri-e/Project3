package com.example.bank.Service;

import com.example.bank.API.ApiException;
import com.example.bank.DTO.EmployeeDTO;
import com.example.bank.Model.Employee;
import com.example.bank.Model.User;
import com.example.bank.Repository.EmployeeRepository;
import com.example.bank.Repository.AuthRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final AuthRepository authRepository;


    public void registerEmployee(EmployeeDTO dto) {
        if (authRepository.findUserByUsername(dto.getUsername()) != null) {
            throw new ApiException("Username already exists");
        }

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setPassword(new BCryptPasswordEncoder().encode(dto.getPassword()));
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setRole("EMPLOYEE");
        authRepository.save(user);

        Employee employee = new Employee();
        employee.setPosition(dto.getPosition());
        employee.setSalary(dto.getSalary());
        employee.setUser(user);
        employeeRepository.save(employee);
    }


    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }


    public void updateEmployee(Integer employeeId, EmployeeDTO updatedEmployee) {
        Employee employee = employeeRepository.findEmployeeByUserId(employeeId);
        if (employee == null) {
            throw new ApiException("Employee not found");
        }
        employee.setPosition(updatedEmployee.getPosition());
        employee.setSalary(updatedEmployee.getSalary());
        employeeRepository.save(employee);
    }

    public void deleteEmployee(Integer employeeId) {
        Employee employee = employeeRepository.findEmployeeByUserId(employeeId);
        if (employee == null) {
            throw new ApiException("Employee not found");
        }
        employeeRepository.delete(employee);
    }
}
