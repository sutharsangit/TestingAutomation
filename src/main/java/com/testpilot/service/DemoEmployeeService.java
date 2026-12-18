
package com.testpilot.service;

import com.testpilot.dto.*;
import com.testpilot.exception.DuplicateResourceException;
import com.testpilot.exception.ResourceNotFoundException;
import com.testpilot.model.DemoEmployee;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Service
public class DemoEmployeeService {

    private final List<DemoEmployee> employees = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public DemoEmployeeService() {
        addSampleEmployee("John", "David", "john@example.com",
                "IT", 45000, "ACTIVE");

        addSampleEmployee("Sarah", "Wilson", "sarah@example.com",
                "HR", 55000, "ACTIVE");

        addSampleEmployee("Michael", "Brown", "michael@example.com",
                "Finance", 60000, "INACTIVE");

        addSampleEmployee("Priya", "Kumar", "priya@example.com",
                "IT", 50000, "ACTIVE");

        addSampleEmployee("Robert", "Smith", "robert@example.com",
                "Sales", 40000, "ACTIVE");
    }

    private void addSampleEmployee(String firstName, String lastName,
                                   String email, String department,
                                   double salary, String status) {

        employees.add(new DemoEmployee(
                idGenerator.incrementAndGet(),
                firstName,
                lastName,
                email,
                department,
                BigDecimal.valueOf(salary),
                status
        ));
    }

    // GET ALL EMPLOYEES
    public List<EmployeeResponse> getAllEmployees() {
        return employees.stream()
                .map(this::toResponse)
                .toList();
    }

    // GET EMPLOYEE BY ID
    public EmployeeResponse getEmployeeById(Long id) {
        return toResponse(findEmployee(id));
    }

    // CREATE EMPLOYEE
    public EmployeeResponse createEmployee(EmployeeRequest request) {

        validateEmail(request.email(), null);
        validateDepartment(request.department());
        validateStatus(request.status());

        DemoEmployee employee = new DemoEmployee(
                idGenerator.incrementAndGet(),
                request.firstName(),
                request.lastName(),
                request.email(),
                request.department(),
                request.salary(),
                request.status().toUpperCase()
        );

        employees.add(employee);

        return toResponse(employee);
    }

    // UPDATE COMPLETE EMPLOYEE
    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        DemoEmployee employee = findEmployee(id);

        validateEmail(request.email(), id);
        validateDepartment(request.department());
        validateStatus(request.status());

        employee.setFirstName(request.firstName());
        employee.setLastName(request.lastName());
        employee.setEmail(request.email());
        employee.setDepartment(request.department());
        employee.setSalary(request.salary());
        employee.setStatus(request.status().toUpperCase());

        return toResponse(employee);
    }

    // PARTIAL UPDATE
    public EmployeeResponse patchEmployee(
            Long id, EmployeePatchRequest request) {

        DemoEmployee employee = findEmployee(id);

        if (request.firstName() != null) {
            employee.setFirstName(request.firstName().trim());
        }

        if (request.lastName() != null) {
            employee.setLastName(request.lastName().trim());
        }

        if (request.email() != null) {
            validateEmail(request.email(), id);
            employee.setEmail(request.email());
        }

        if (request.department() != null) {
            validateDepartment(request.department());
            employee.setDepartment(request.department());
        }

        if (request.salary() != null) {
            employee.setSalary(request.salary());
        }

        if (request.status() != null) {
            validateStatus(request.status());
            employee.setStatus(request.status().toUpperCase());
        }

        return toResponse(employee);
    }

    // DELETE EMPLOYEE
    public void deleteEmployee(Long id) {
        DemoEmployee employee = findEmployee(id);
        employees.remove(employee);
    }

    // SEARCH BY NAME
    public List<EmployeeResponse> searchByName(String name) {

        return employees.stream()
                .filter(employee ->
                        (employee.getFirstName() + " " +
                                employee.getLastName())
                                .toLowerCase()
                                .contains(name.toLowerCase()))
                .map(this::toResponse)
                .toList();
    }

    // FILTER BY DEPARTMENT
    public List<EmployeeResponse> filterByDepartment(String department) {

        return employees.stream()
                .filter(employee -> employee.getDepartment()
                        .equalsIgnoreCase(department))
                .map(this::toResponse)
                .toList();
    }

    // FIND BY EMAIL
    public EmployeeResponse getEmployeeByEmail(String email) {

        return employees.stream()
                .filter(employee ->
                        employee.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with email: " + email));
    }

    // FILTER, SORT AND PAGINATE
    public PageResponse<EmployeeResponse> getEmployees(
            String department,
            String sortBy,
            String direction,
            int page,
            int size) {

        if (page < 0 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be non-negative and size must be between 1 and 100");
        }

        Comparator<DemoEmployee> comparator = switch (sortBy) {
            case "name" -> Comparator.comparing(
                    DemoEmployee::getFirstName,
                    String.CASE_INSENSITIVE_ORDER);
            case "salary" -> Comparator.comparing(
                    DemoEmployee::getSalary);
            case "department" -> Comparator.comparing(
                    DemoEmployee::getDepartment,
                    String.CASE_INSENSITIVE_ORDER);
            case "id" -> Comparator.comparing(DemoEmployee::getId);
            default -> throw new IllegalArgumentException(
                    "Invalid sortBy. Use name, salary, department or id");
        };

        if ("desc".equalsIgnoreCase(direction)) {
            comparator = comparator.reversed();
        } else if (!"asc".equalsIgnoreCase(direction)) {
            throw new IllegalArgumentException(
                    "Direction must be asc or desc");
        }

        List<DemoEmployee> filtered = employees.stream()
                .filter(employee -> department == null ||
                        employee.getDepartment()
                                .equalsIgnoreCase(department))
                .sorted(comparator)
                .toList();

        long totalElements = filtered.size();

        int totalPages = (int) Math.ceil(
                (double) totalElements / size);

        int fromIndex = Math.min(page * size, filtered.size());
        int toIndex = Math.min(fromIndex + size, filtered.size());

        List<EmployeeResponse> content = filtered
                .subList(fromIndex, toIndex)
                .stream()
                .map(this::toResponse)
                .toList();

        return new PageResponse<>(
                content, page, size, totalElements, totalPages);
    }

    // EMPLOYEE COUNT
    public long getEmployeeCount() {
        return employees.size();
    }

    // HELPER METHODS
    private DemoEmployee findEmployee(Long id) {

        return employees.stream()
                .filter(employee -> employee.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Employee not found with ID: " + id));
    }

    private void validateEmail(String email, Long currentId) {

        boolean exists = employees.stream()
                .anyMatch(employee ->
                        employee.getEmail().equalsIgnoreCase(email)
                                && !Objects.equals(employee.getId(), currentId));

        if (exists) {
            throw new DuplicateResourceException(
                    "Email already exists: " + email);
        }
    }

    private void validateDepartment(String department) {

        List<String> validDepartments =
                List.of("IT", "HR", "Finance", "Sales", "Marketing");

        boolean valid = validDepartments.stream()
                .anyMatch(department::equalsIgnoreCase);

        if (!valid) {
            throw new IllegalArgumentException(
                    "Department must be IT, HR, Finance, Sales or Marketing");
        }
    }

    private void validateStatus(String status) {

        if (!List.of("ACTIVE", "INACTIVE")
                .contains(status.toUpperCase())) {
            throw new IllegalArgumentException(
                    "Status must be ACTIVE or INACTIVE");
        }
    }

    private EmployeeResponse toResponse(DemoEmployee employee) {

        return new EmployeeResponse(
                employee.getId(),
                employee.getFirstName(),
                employee.getLastName(),
                employee.getEmail(),
                employee.getDepartment(),
                employee.getSalary(),
                employee.getStatus()
        );
    }
}
