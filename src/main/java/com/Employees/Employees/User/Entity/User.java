package com.Employees.Employees.User.Entity;


import com.Employees.Employees.Designation.Entity.Designation;
import com.Employees.Employees.Role.Entity.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity
@Table(name = "users")
public class User {


    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_Name", nullable = false)
    private String name;

    @Column(unique = true)
    private String email;

    private Double salary;

    private String Department;

    @ManyToOne
    @JoinColumn(name = "role_id", nullable = false)
    private Role role;

    @ManyToOne
    @JoinColumn(name = "designation_id")
    private Designation designation;

}
