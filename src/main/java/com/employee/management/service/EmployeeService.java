package com.employee.management.service;

import com.employee.management.entity.Employee;

import java.util.List;

public interface EmployeeService {
    
    Employee createEmployee(Employee employee);
    
    Employee updateEmployee(Long id, Employee employee);
    
    void deleteEmployee(Long id);
    
    Employee getEmployeeById(Long id);
    
    List<Employee> getAllEmployees();
    
    List<Employee> getEmployeesByDepartment(String department);
    
    List<Employee> searchEmployees(String searchTerm);
}
