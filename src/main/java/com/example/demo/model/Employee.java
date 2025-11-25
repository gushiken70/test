package com.example.demo.model;
 
import java.util.Date;

import lombok.Data;
 
@Data
public class Employee {
    private String employee_id;
    private String employee_password;
    private String name;
    private Date employee_join;
    private Date Birthday;
}