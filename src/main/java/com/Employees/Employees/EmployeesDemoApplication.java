package com.Employees.Employees;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

@EnableScheduling
@SpringBootApplication
public class EmployeesDemoApplication {


	public static void main(String[] args) {
		SpringApplication.run(EmployeesDemoApplication.class, args);
	}

}
