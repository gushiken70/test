package com.example.demo.dao;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.jdbc.core.BeanPropertyRowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.example.demo.model.Toolmaster;

@Repository
public class ToolmasterDao {
	private final JdbcTemplate jdbcTemplate;

	public ToolmasterDao(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}
	
	////////////////////////// 選択 //////////////////////////

	// 表示中の全件取得
	public List<Toolmaster> findAll() {
		return jdbcTemplate.query(
				"SELECT tool_id, category, tool_name FROM toolmaster where display = true",
				new BeanPropertyRowMapper<>(Toolmaster.class));
	}

	// 各カテゴリーのツール取得
	public List<Toolmaster> findByCategory(String category) {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = ? AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class), category);
	}

	// 表示中のツール情報取得
	public Toolmaster findBytoolId(int tool_id) {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE tool_id = ? AND display = true";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Toolmaster.class),
				tool_id);
	}
	
	// 表示中の指定したtool_idをもとにツール情報をリストに取得
	public List<Toolmaster> findByToolIds(List<Integer> toolIds) {
		if (toolIds.isEmpty())
			return Collections.emptyList();
		String inSql = toolIds.stream().map(id -> "?").collect(Collectors.joining(","));
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE tool_id IN (" + inSql
				+ ") AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class), toolIds.toArray());
	}


	// ツール全件取得
	public Toolmaster findByAlltoolId(int tool_id) {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE tool_id = ?";
		return jdbcTemplate.queryForObject(
				sql,
				new BeanPropertyRowMapper<>(Toolmaster.class),
				tool_id);
	}
	///// カテゴリごとに取得 /////

	// コミュニケーションツール取得
	public List<Toolmaster> findByCom() {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = com AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class));
	}

	// ファイル共有ツール取得
	public List<Toolmaster> findByFile() {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = file AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class));
	}

	// その他プロジェクト管理ツール
	public List<Toolmaster> findByPrext() {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = prext AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class));
	}

	// 開発関連ツール
	public List<Toolmaster> findByConnection() {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = connection AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class));
	}

	// その他ツール	
	public List<Toolmaster> findByExt() {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = ext AND display = true";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class));
	}
	
	////////////////////////// 設定 //////////////////////////
	////////////////////////// 選択 //////////////////////////

	// 指定カテゴリーを"全件取得"
	public List<Toolmaster> findByCategoryAll(String category) {
		String sql = "SELECT tool_id, category, tool_name FROM toolmaster WHERE category = ?";
		return jdbcTemplate.query(sql, new BeanPropertyRowMapper<>(Toolmaster.class), category);
	}

	// フラグの状態でトグルスイッチのON/OFF
	public Boolean getFlag(String tool_name) {
		String sql = "SELECT display FROM toolmaster WHERE tool_name=?";
		return jdbcTemplate.queryForObject(sql, Boolean.class, tool_name);
	}

	////////////////////////// 登録 //////////////////////////

	// マスタに追加
	public int insert(String category, String tool_name) {
		String sql = "INSERT INTO toolmaster (category, tool_name) VALUES (?, ?)";
		return jdbcTemplate.update(sql, category, tool_name);
	}

	////////////////////////// 更新 //////////////////////////

	// マスタを更新
	public int update(String tool_id, String category, String tool_name) {
		String sql = "UPDATE toolmaster SET category=? ,tool_name=? WHERE tool_id=?";
		return jdbcTemplate.update(sql, category, tool_name, tool_id);
	}

	// 表示フラグを更新
	public int setFlag(String tool_name, Boolean flag) {
		String sql = "UPDATE toolmaster SET display = ? WHERE tool_name=?";
		return jdbcTemplate.update(sql, flag, tool_name);
	}

	////////////////////////// 削除 //////////////////////////

	// マスタを削除
	public int delete(String tool_id) {
		String sql = "DELETE FROM toolmaster WHERE tool_id=?";
		return jdbcTemplate.update(sql, tool_id);
	}

}
