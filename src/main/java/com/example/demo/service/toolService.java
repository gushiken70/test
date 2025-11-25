package com.example.demo.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.dao.EmployeetoolDao;
import com.example.demo.dao.ToolmasterDao;
import com.example.demo.model.Employeetool;
import com.example.demo.model.Toolmaster;

@Service
public class toolService {

	private final EmployeetoolDao employeetoolDao;
	private final ToolmasterDao toolmasterDao;

	public toolService(
			EmployeetoolDao employeetoolDao,
			ToolmasterDao toolmasterDao) {

		this.employeetoolDao = employeetoolDao;
		this.toolmasterDao = toolmasterDao;
	}

	////////////////////////// スキルシート 表示 //////////////////////////

	// 選択されたツールの呼び出し
		public void toolsCategoryModel(String employee_id, Model model) {
			List<Integer> toolIds;
			try {
				// 社員情報からツール取得
				toolIds = filterByselectTool(employee_id);
			} catch (EmptyResultDataAccessException e) {
				toolIds = Arrays.asList(99);
				employeetoolDao.insertTools(employee_id, toolIds);
			}
			// ツールマスターからツール情報を取得
			List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
			// カテゴリごとに仕分けしてモデルに格納
			model.addAttribute("comTools", filterByCategory(tools, "com"));
			model.addAttribute("fileTools", filterByCategory(tools, "file"));
			model.addAttribute("prextTools", filterByCategory(tools, "prext"));
			model.addAttribute("connectionTools", filterByCategory(tools, "connection"));
			model.addAttribute("extTools", filterByCategory(tools, "ext"));
		}

	////////////////////////// ツール処理 //////////////////////////

	/////////// 表示 ///////////

	/// 各カテゴリーの取得 ＆ 選択済み取得 ///
	public void toolMaster(Model model) {
		// ツールマスターをカテゴリごとに取得
		model.addAttribute("comTools", toolmasterDao.findByCategory("com"));
		model.addAttribute("fileTools", toolmasterDao.findByCategory("file"));
		model.addAttribute("prextTools", toolmasterDao.findByCategory("prext"));
		model.addAttribute("connectionTools", toolmasterDao.findByCategory("connection"));
		model.addAttribute("extTools", toolmasterDao.findByCategory("ext"));
	}
	
	/////////// 更新 ///////////

	// 選択ツールの更新
	public void toolsUpdate(String employee_id, List<Integer> toolIds) {
		// 1. 既存のツールを全削除
		employeetoolDao.delete(employee_id);
		// 2. 選択されたツールを再登録（nullの場合は99）
		if (toolIds != null) {
			employeetoolDao.insertTools(employee_id, toolIds);
		} else {
			List<Integer> toolId = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolId);
		}
	}
	
	/////////// 共通関数 ///////////
	
	// 社員情報から選択ツール取得
	public List<Integer> filterByselectTool(String employee_id) {
		// 社員情報
		List<Employeetool> selectedTools = employeetoolDao.findById(employee_id);
		// tool_id一覧
		List<Integer> toolIds = selectedTools.stream()
				.map(Employeetool::getTool_id)
				.collect(Collectors.toList());
		return toolIds;
	}

	// 選択されたツールをカテゴリごとに取り出し
	private List<Toolmaster> filterByCategory(List<Toolmaster> tools, String category) {
		return tools.stream()
				.filter(t -> category.equals(t.getCategory()))
				.collect(Collectors.toList());
	}
	
	////////////////////////// エクセル出力用処理 //////////////////////////

	// エクセル用選択されたツールの呼び出し
	public List<Toolmaster> toolsCategoryComExcel(String employee_id) {
		List<Integer> toolIds;
		try {
			// 社員情報からツール取得
			toolIds = filterByselectTool(employee_id);
		} catch (EmptyResultDataAccessException e) {
			toolIds = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolIds);
		}
		// ツールマスターからツール情報を取得
		List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
		// カテゴリごとに仕分けしてモデルに格納
		List<Toolmaster> comTools = filterByCategory(tools, "com");
		return comTools;
	}

	public List<Toolmaster> toolsCategoryFileToolsExcel(String employee_id) {
		List<Integer> toolIds;
		try {
			// 社員情報からツール取得
			toolIds = filterByselectTool(employee_id);
		} catch (EmptyResultDataAccessException e) {
			toolIds = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolIds);
		}
		// ツールマスターからツール情報を取得
		List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
		// カテゴリごとに仕分けしてモデルに格納
		List<Toolmaster> fileTools = filterByCategory(tools, "file");
		return fileTools;

	}

	public List<Toolmaster> toolsCategoryPrextToolsExcel(String employee_id) {
		List<Integer> toolIds;
		try {
			// 社員情報からツール取得
			toolIds = filterByselectTool(employee_id);
		} catch (EmptyResultDataAccessException e) {
			toolIds = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolIds);
		}
		// ツールマスターからツール情報を取得
		List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
		// カテゴリごとに仕分けしてモデルに格納
		List<Toolmaster> prextTools = filterByCategory(tools, "prext");
		return prextTools;

	}

	public List<Toolmaster> toolsCategoryConnectionToolsExcel(String employee_id) {
		List<Integer> toolIds;
		try {
			// 社員情報からツール取得
			toolIds = filterByselectTool(employee_id);
		} catch (EmptyResultDataAccessException e) {
			toolIds = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolIds);
		}
		// ツールマスターからツール情報を取得
		List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
		// カテゴリごとに仕分けしてモデルに格納
		List<Toolmaster> connectionTools = filterByCategory(tools, "connection");
		return connectionTools;

	}

	public List<Toolmaster> toolsCategoryExtToolsExcel(String employee_id) {
		List<Integer> toolIds;
		try {
			// 社員情報からツール取得
			toolIds = filterByselectTool(employee_id);
		} catch (EmptyResultDataAccessException e) {
			toolIds = Arrays.asList(99);
			employeetoolDao.insertTools(employee_id, toolIds);
		}
		// ツールマスターからツール情報を取得
		List<Toolmaster> tools = toolmasterDao.findByToolIds(toolIds);
		// カテゴリごとに仕分けしてモデルに格納
		List<Toolmaster> extTools = filterByCategory(tools, "ext");
		return extTools;
	}
	
	////////////////////////// 設定用処理 //////////////////////////

	/// 管理者用 "ツール削除" 処理 ///
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> toolmasterDelete(String tool_id, String delete_code) {
		if (delete_code.equals("1234")) {
			toolmasterDao.delete(tool_id);
			return ResponseEntity.ok(true);
		} else {
			return ResponseEntity.ok(false);
		}
	}

	/// 管理者用 "ツール追加" 処理 ///
	public void toolmasterAdd(String category, String tool_name) {
		toolmasterDao.insert(category, tool_name);
	}

	/// 管理者用 "ツール編集" 処理 ///
	public void toolmasterEdit(String tool_id, String category, String tool_name) {
		toolmasterDao.update(tool_id, category, tool_name);
	}

	/// ツール編集画面表示用処理 ///
	public Toolmaster findBytoolId(String tool_id) {
		return toolmasterDao.findByAlltoolId(Integer.parseInt(tool_id));
	}

	// 表示フラグを読み取る
	public Boolean getFlag(String tool_name) {
		return toolmasterDao.getFlag(tool_name);
	}
	
	// 表示フラグを更新
	public void setFlag(String tool_name, Boolean flag) {
		toolmasterDao.setFlag(tool_name, flag);
	}
	
	// カテゴリを指定して全件取得
	public void toolMasterAll(Model model) {
		// ツールマスターをカテゴリごとに取得
		model.addAttribute("comTools", toolmasterDao.findByCategoryAll("com"));
		model.addAttribute("fileTools", toolmasterDao.findByCategoryAll("file"));
		model.addAttribute("prextTools", toolmasterDao.findByCategoryAll("prext"));
		model.addAttribute("connectionTools", toolmasterDao.findByCategoryAll("connection"));
		model.addAttribute("extTools", toolmasterDao.findByCategoryAll("ext"));
	}
	
}
