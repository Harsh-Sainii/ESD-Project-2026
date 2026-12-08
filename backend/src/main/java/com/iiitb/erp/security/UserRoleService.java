package com.iiitb.erp.security;

import com.iiitb.erp.entity.Employee;
import com.iiitb.erp.repository.EmployeeRepository;
import com.iiitb.erp.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/**
 * RBAC: decides the role of a Google account by looking its email up in OUR database.
 * Google only proves who the user is; this class decides what they may do.
 */
@Service
@Transactional(readOnly = true)
public class UserRoleService {

    private final EmployeeRepository employeeRepository;
    private final StudentRepository studentRepository;
    private final String adminDepartment;

    public UserRoleService(EmployeeRepository employeeRepository,
                           StudentRepository studentRepository,
                           @Value("${app.admin-department}") String adminDepartment) {
        this.employeeRepository = employeeRepository;
        this.studentRepository = studentRepository;
        this.adminDepartment = adminDepartment;
    }

    public AppRole resolveRole(String email) {
        Optional<Employee> employee = employeeRepository.findWithDepartmentByEmail(email);
        if (employee.isPresent()) {
            if (adminDepartment.equalsIgnoreCase(employee.get().getDepartment().getName())) {
                return AppRole.ADMIN;
            }
            throw denied("Employee " + email + " is not in the " + adminDepartment
                    + " department and cannot access this module");
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            return AppRole.USER;
        }
        throw denied("The account " + email + " is not registered in Academic ERP");
    }

    private static OAuth2AuthenticationException denied(String message) {
        return new OAuth2AuthenticationException(new OAuth2Error("access_denied", message, null), message);
    }
}
