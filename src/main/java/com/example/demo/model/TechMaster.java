package com.example.demo.model;

import org.springframework.data.relational.core.mapping.Table;

import lombok.Data;

@Data
@Table(name = "tech_master")
public class TechMaster {
 
	private int tech_id;
	private String tech_name;
	private String category;
	
}
