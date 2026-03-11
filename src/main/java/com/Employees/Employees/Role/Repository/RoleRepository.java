package com.Employees.Employees.Role.Repository;

import com.Employees.Employees.Role.Entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoleRepository extends JpaRepository<Role , Long> {
    Role findByName(String name);
}
