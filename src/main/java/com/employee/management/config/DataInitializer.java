package com.employee.management.config;

import com.employee.management.entity.Employee;
import com.employee.management.entity.User;
import com.employee.management.repository.EmployeeRepository;
import com.employee.management.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Create default users if not exist
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);

            User user = new User();
            user.setUsername("user");
            user.setPassword(passwordEncoder.encode("user123"));
            user.setRole("ROLE_USER");
            userRepository.save(user);

            System.out.println("Default users created:");
            System.out.println("Admin - username: admin, password: admin123");
            System.out.println("User - username: user, password: user123");
        }

        // Create sample employees if not exist
        if (employeeRepository.count() == 0) {
            Employee emp1 = new Employee();
            emp1.setFirstName("John");
            emp1.setLastName("Doe");
            emp1.setEmail("john.doe@company.com");
            emp1.setDepartment("IT");
            emp1.setSalary(75000.00);
            emp1.setHireDate(LocalDate.of(2020, 1, 15));
            emp1.setPhoneNumber("+1234567890");
            emp1.setJobTitle("Software Engineer");
            employeeRepository.save(emp1);

            Employee emp2 = new Employee();
            emp2.setFirstName("Jane");
            emp2.setLastName("Smith");
            emp2.setEmail("jane.smith@company.com");
            emp2.setDepartment("HR");
            emp2.setSalary(65000.00);
            emp2.setHireDate(LocalDate.of(2019, 3, 20));
            emp2.setPhoneNumber("+1234567891");
            emp2.setJobTitle("HR Manager");
            employeeRepository.save(emp2);

            Employee emp3 = new Employee();
            emp3.setFirstName("Mike");
            emp3.setLastName("Johnson");
            emp3.setEmail("mike.johnson@company.com");
            emp3.setDepartment("Finance");
            emp3.setSalary(80000.00);
            emp3.setHireDate(LocalDate.of(2021, 6, 10));
            emp3.setPhoneNumber("+1234567892");
            emp3.setJobTitle("Financial Analyst");
            employeeRepository.save(emp3);

            System.out.println("Sample employees created successfully!");
        }
    }
}
