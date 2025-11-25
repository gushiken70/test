package com.example.demo.dao;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Profile;

@Repository
public class ProfileDao {
	private final JdbcTemplate jdbcTemplate;

	public ProfileDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// ID指定で1件取得
	public Profile findById(String employee_id) {
		String sql = "SELECT * FROM profile WHERE employee_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Profile.class),
				employee_id);
	}

	// プロフィール更新
	public int update(String employee_id, String special, String hobby, String pr) {
		String sql = "UPDATE profile SET special = ?, hobby = ?, pr = ? WHERE employee_id = ?";
		return jdbcTemplate.update(sql,special, hobby, pr, employee_id);
	}
	
	//追加
	public int insert(String employee_id, String special, String hobby, String pr) {
		String sql = "INSERT INTO profile (employee_id, special, hobby, pr) VALUES (?, ?, ?, ?)";
		return jdbcTemplate.update(sql, employee_id,special, hobby, pr);
	}
	
	

}
