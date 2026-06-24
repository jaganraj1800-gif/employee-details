package com.example.employeeservice.repository;

import com.example.employeeservice.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee, UUID> {
    
    /**
     * Optimizes the existence check by executing a lightweight boolean projection count query
     * rather than fetching or mapping full entities. Leverages index-only scans on the employee_code column.
     */
    @Query("SELECT COUNT(e) > 0 FROM Employee e WHERE e.employeeCode = :employeeCode")
    boolean existsByEmployeeCode(@Param("employeeCode") String employeeCode);

    /**
     * Retrieve an employee by their unique code.
     * Wrapped in an Optional container to prevent NullPointerExceptions in client code.
     */
    @Query("SELECT e FROM Employee e WHERE e.employeeCode = :employeeCode")
    Optional<Employee> findByEmployeeCode(@Param("employeeCode") String employeeCode);
}
