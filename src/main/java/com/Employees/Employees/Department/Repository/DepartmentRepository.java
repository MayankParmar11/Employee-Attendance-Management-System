package com.Employees.Employees.Department.Repository;

import com.Employees.Employees.Department.Entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DepartmentRepository extends JpaRepository<Department, Long> {

    boolean existsByName(String name);

}
