package com.example.demo.model;

import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table(name = "project_tech")
public class ProjectTech {
		
		private String employee_id;
	    private int    project_number;
	    private int    tech_id;
	    private int    months_used;
}
