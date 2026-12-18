
package com.testpilot.controller;

import com.testpilot.dto.*;
import com.testpilot.service.DemoEmployeeService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demo/employees")
public class DemoEmployeeController {

    private final DemoEmployeeService employeeService;

    public DemoEmployeeController(DemoEmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // GET ALL
    @GetMapping
    public ResponseEntity<List<EmployeeResponse>> getAllEmployees() {
        return ResponseEntity.ok(employeeService.getAllEmployees());
    }

    // GET BY ID
    @GetMapping("/{id}")
    public ResponseEntity<EmployeeResponse> getEmployeeById(
            @PathVariable Long id) {
        return ResponseEntity.ok(employeeService.getEmployeeById(id));
    }

    // CREATE
    @PostMapping
    public ResponseEntity<EmployeeResponse> createEmployee(
            @Valid @RequestBody EmployeeRequest request) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(employeeService.createEmployee(request));
    }

    // UPDATE
    @PutMapping("/{id}")
    public ResponseEntity<EmployeeResponse> updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeeRequest request) {

        return ResponseEntity.ok(
                employeeService.updateEmployee(id, request));
    }

    // PARTIAL UPDATE
    @PatchMapping("/{id}")
    public ResponseEntity<EmployeeResponse> patchEmployee(
            @PathVariable Long id,
            @Valid @RequestBody EmployeePatchRequest request) {

        return ResponseEntity.ok(
                employeeService.patchEmployee(id, request));
    }

    // DELETE
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return ResponseEntity.noContent().build();
    }

    // SEARCH BY NAME
    @GetMapping("/search")
    public ResponseEntity<List<EmployeeResponse>> searchEmployees(
            @RequestParam String name) {

        return ResponseEntity.ok(employeeService.searchByName(name));
    }

    // FILTER BY DEPARTMENT
    @GetMapping("/department/{department}")
    public ResponseEntity<List<EmployeeResponse>> filterByDepartment(
            @PathVariable String department) {

        return ResponseEntity.ok(
                employeeService.filterByDepartment(department));
    }

    // FIND BY EMAIL
    @GetMapping("/email/{email}")
    public ResponseEntity<EmployeeResponse> getByEmail(
            @PathVariable String email) {

        return ResponseEntity.ok(
                employeeService.getEmployeeByEmail(email));
    }

    // FILTER, SORT AND PAGINATE
    @GetMapping("/browse")
    public ResponseEntity<PageResponse<EmployeeResponse>> browseEmployees(
            @RequestParam(required = false) String department,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {

        return ResponseEntity.ok(employeeService.getEmployees(
                department, sortBy, direction, page, size));
    }

    // COUNT
    @GetMapping("/count")
    public ResponseEntity<Long> getEmployeeCount() {
        return ResponseEntity.ok(employeeService.getEmployeeCount());
    }

    // UPDATE STATUS
    @PatchMapping("/{id}/status")
    public ResponseEntity<EmployeeResponse> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {

        EmployeePatchRequest patch = new EmployeePatchRequest(
                null, null, null, null, null, request.status());

        return ResponseEntity.ok(
                employeeService.patchEmployee(id, patch));
    }

    // HEALTH
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Demo Employee API is running!");
    }
}
