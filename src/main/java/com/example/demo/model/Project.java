package com.example.demo.model;

import java.util.Date;

import lombok.Data;

@Data
public class Project {
    private String employee_id;
    private int    project_number;
    private String project_name;
    private String project_work;
    private Date   project_starttime;
    private Date   project_finishtime;
    private String project_erole;
    private int    project_member;
    private String project_achievement;
    private String requirement_analysis;
    private String basic_design;
    private String detailed_design;
    private String programming_test;
    private String system_test;
    private String operation_support;
    private String infra_setup;
    private String management;
    private String others;
}
