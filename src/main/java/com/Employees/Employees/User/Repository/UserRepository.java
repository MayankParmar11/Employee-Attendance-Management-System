package com.Employees.Employees.User.Repository;

//import com.Employees.Employees.Entity.Employee;
import com.Employees.Employees.User.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    List<User> id(Long id);
}