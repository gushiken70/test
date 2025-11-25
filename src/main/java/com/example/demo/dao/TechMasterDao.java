package com.example.demo.dao;

import java.util.List;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.TechMaster;

@Repository
public class TechMasterDao {

	private final JdbcTemplate jdbcTemplate;

	public TechMasterDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	////////////////////////// 選択 //////////////////////////

	// 表示中の全件取得
	public List<TechMaster> findAll() {
		return jdbcTemplate.query(
				"SELECT tech_id, tech_name, category FROM tech_master WHERE display = true",
				new BeanPropertyRowMapper<>(TechMaster.class));
	}

	// tech_idをもとにtech情報を取得
	public TechMaster findByAlltechId(int tech_id) {
		String sql = "SELECT * FROM tech_master WHERE tech_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(TechMaster.class),
				tech_id);
	}

	// カテゴリー指定してツール取得
	public List<TechMaster> findByCategory(String category) {
		String sql = "SELECT tech_id, tech_name, category FROM tech_master WHERE category = ? AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TechMaster.class), category);
	}

	// 表示中のtech情報を取得
	public TechMaster findBytechId(int tech_id) {
		String sql = "SELECT tech_id, tech_name, category FROM tech_master WHERE tech_id = ? AND display = true";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(TechMaster.class),
				tech_id);
	}

	/*
	public List<TechMaster> findByTechIds(List<Integer> techIds) {
		if (techIds.isEmpty())
			return Collections.emptyList();
		String inSql = techIds.stream().map(id -> "?").collect(Collectors.joining(","));
		String sql = "SELECT tech_id, tech_name, category FROM tech_master WHERE tech_id IN (" + inSql
				+ ") AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TechMaster.class), techIds.toArray());
	}*/

	////////////////////////// 設定 //////////////////////////

	////////////////////////// 選択 //////////////////////////

	// 指定カテゴリーを"全件取得"
	public List<TechMaster> findByCategoryAll(String category) {
		String sql = "SELECT tech_id, tech_name, category FROM tech_master WHERE category = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(TechMaster.class), category);
	}

	// フラグの状態でトグルスイッチのON/OFF
	public Boolean getFlag(String tech_name) {
		String sql = "SELECT display FROM tech_master WHERE tech_name=?";
		return jdbcTemplate.queryForObject(sql, Boolean.class, tech_name);
	}

	////////////////////////// 登録 //////////////////////////

	// マスタに追加
	public int insert(String category, String tech_name) {
		String sql = "INSERT INTO tech_master (category, tech_name) VALUES (?, ?)";
		return jdbcTemplate.update(sql, category, tech_name);
	}

	////////////////////////// 更新 //////////////////////////

	// マスタを更新
	public int update(String tech_id, String category, String tech_name) {
		String sql = "UPDATE tech_master SET category=? ,tech_name=? WHERE tech_id=?";
		return jdbcTemplate.update(sql, category, tech_name, tech_id);
	}

	// 表示フラグを更新
	public int setFlag(String tech_name, Boolean flag) {
		String sql = "UPDATE tech_master SET display = ? WHERE tech_name=?";
		return jdbcTemplate.update(sql, flag, tech_name);
	}

	////////////////////////// 削除 //////////////////////////

	// マスタから削除
	public int delete(String tech_id) {

		// project_techテーブルから参照されていると削除できないため、
		// 先にproject_techテーブルから削除する
		String sql1 = "DELETE FROM project_tech WHERE tech_id=?";
		jdbcTemplate.update(sql1, tech_id);

		String sql2 = "DELETE FROM tech_master WHERE tech_id=?";
		return jdbcTemplate.update(sql2, tech_id);
	}

}
