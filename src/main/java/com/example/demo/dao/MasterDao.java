package com.example.demo.dao;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Master;

@Repository
public class MasterDao {
	private final JdbcTemplate jdbcTemplate;

	public MasterDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	// 全件取得
	public List<Master> findAll() {
		return jdbcTemplate.query(
				"SELECT * FROM master",
				new BeanPropertyRowMapper<>(Master.class));
	}

	// ID指定で1件取得
	public Master findById(String master_id) {
		String sql = "SELECT * FROM master WHERE master_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Master.class),
				master_id);
	}

	//追加
	public int insert(String master_name, String master_id, String master_password) {
		String sql = "INSERT INTO master (master_name,master_id, master_password) VALUES (?, ?, ?)";
		return jdbcTemplate.update(sql, master_name, master_id, master_password);
	}

	// 更新
	public int update(String master_name, String master_id, String master_password, String id) {
		String sql = "UPDATE master SET master_name=?, master_id=?, master_password=? WHERE master_id=?";
		return jdbcTemplate.update(sql, master_name, master_id, master_password, id);
	}

	// 更新（パスワード変更なし）
	public int updateNoPassword(String master_name, String master_id, String id) {
		String sql = "UPDATE master SET master_name=?, master_id=? WHERE master_id=?";
		return jdbcTemplate.update(sql, master_name, master_id, id);
	}

	// 削除
	public int delete(String master_id) {
		String sql = "DELETE FROM master WHERE master_id=?";
		return jdbcTemplate.update(sql, master_id);
	}

	// ハッシュ化パスワード更新
	public int updatePassword(Master master) {
		String master_id = master.getMaster_id();
		String master_password = master.getMaster_password();
		String sql = "UPDATE master SET master_password=? WHERE master_id=?";
		return jdbcTemplate.update(sql, master_password, master_id);
	}

}
