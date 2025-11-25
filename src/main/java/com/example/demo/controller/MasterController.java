package com.example.demo.controller;

import java.io.IOException;
import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.form.MasterForm;
import com.example.demo.form.Search;
import com.example.demo.service.employeeService;
import com.example.demo.service.mainService;
import com.example.demo.service.masterService;
import com.example.demo.service.projectService;
import com.example.demo.service.toolService;

@Controller
@RequestMapping("/masters")
public class MasterController {

	private final mainService mainService;
	private final masterService masterService;
	private final employeeService employeeService;
	private final toolService toolService;
	private final projectService projectService;

	public MasterController(
			mainService mainService,
			masterService masterService,
			employeeService employeeService,
			toolService toolService,
			projectService projectService) {
		this.mainService = mainService;
		this.masterService = masterService;
		this.employeeService = employeeService;
		this.toolService = toolService;
		this.projectService = projectService;
	}

	/// トップ表示 ///
	@GetMapping
	public String top() {
		return "commons/top";
	}

	////////////////////////// ログイン //////////////////////////

	/// 管理者 "ログイン" 表示 ///
	@GetMapping("/masterForm")
	public String masterlog() {
		return "masters/master";
	}

	/// 管理者 "ログイン" 処理 ///
	@PostMapping("/masterlogin")
	public String masterLoginForm(
			@RequestParam("master_id") String master_id,
			@RequestParam("master_password") String master_password,
			HttpSession session,
			Model model) {
		session.setAttribute("loginMasPass", master_password);
		return masterService.loginMaster(master_id, master_password, session, model);
	}

	/// ログアウト ///
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/masters";
	}

	////////////////////////// 社員アカウント管理 //////////////////////////

	/// "全社員一覧" 表示 ///
	@GetMapping("/all-list")
	public String list(Model model, HttpSession session) {

		return employeeService.employeeAllList(model, session);
	}

	/// 新規社員 "登録" フォーム表示 ///
	@GetMapping("/new")
	public String newForm(HttpSession session, Model model) {
		return masterService.newForm(session, model);
	}

	/// 社員 "削除" 処理 ///
	@GetMapping("/deleteFlagMaster/{employee_id}")
	public String deleteFlagMaster(@PathVariable String employee_id) {
		return employeeService.deleteFlagMaster(employee_id);
	}

	/// 管理者用 社員アカウント編集  画面表示 ///
	@GetMapping("/employee-edit/{employee_id}")
	public String employeeEdit(Model model,
			@PathVariable String employee_id) {
		employeeService.employeeData(employee_id, model);
		return "masters/employee-edit";
	}

	
	/// 社員アカウント編集 ///

	/// 社員情報 "登録" 処理 ///
	@PostMapping
	public String create(Model model, RedirectAttributes redirectAttributes,
			@RequestParam("employee_id") String employee_id,
			@RequestParam("name") String name,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date Birthday,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date employye_join) {
		return employeeService.employeeRegister(model, redirectAttributes, employee_id, name,
				employye_join, Birthday);
	}

	/// 管理者用 社員アカウント編集 ///
	@PostMapping("/employee-edit/{employee_id}")
	public String employeeEdit(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			@PathVariable String employee_id,
			@RequestParam String new_employee_id,
			@RequestParam String name,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date Birthday,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date employee_join) {
		employeeService.employeeData(employee_id, model);
		return masterService.employeeUpdateForMaster(
				employee_id, new_employee_id,name, employee_join, Birthday,
				model, redirectAttributes, session);
	}
	
	///パスワード忘れ是正措置 ///

	// リセット申請表示
	@GetMapping("/passwordReset")
		public String passwordMaster(Model model) {
			return masterService.passwordMaster(model);
		}
		
	// パスワードリセット処理
	@GetMapping("/passwordReset/{employee_id}")
	public String passwordReset(@PathVariable String employee_id) {
		return masterService.passwordReset(employee_id); // Thymeleafテンプレート
	}
	
	////////////////////////// 管理者管理 //////////////////////////

	/// 管理者 "一覧" 表示 ///
	@GetMapping("/master-list")
	public String masterList(HttpSession session, Model model) {
		return masterService.masterList(session, model);
	}

	/// 登録 ///

	/// 管理者 "登録"表示 ///
	@GetMapping("/newMaster")
	public String masterInsert(HttpSession session, Model model) {
		return masterService.masterInsert(session, model);
	}

	/// "管理者新規" 登録 ///
	@PostMapping("/master")
	public String masterForm(@Valid @ModelAttribute("master") MasterForm masterForm,
			BindingResult result,
			@RequestParam("confirm_password") String confirmPassword,
			Model model, RedirectAttributes redirectAttributes) {
		// 入力チェック
		if (result.hasErrors()) {
			return "masters/newmaster";
		}
		return masterService.registerMaster(masterForm, confirmPassword, model, redirectAttributes);
	}

	/// 更新 ///	

	/// 管理者 "編集" 画面表示 ///
	@GetMapping("/master-edit/{id}")
	public String masterEdit(@PathVariable String id, Model model, HttpSession session) {
		return masterService.masterEdit(id, model, session); // Thymeleafテンプレート
	}

	/// "管理者更新" ///
	@PostMapping("/master-update/{id}")
	public String update(
			@PathVariable String id,
			@Valid @ModelAttribute("master") MasterForm masterForm,
			BindingResult result,
			HttpSession session,
			Model model, RedirectAttributes redirectAttributes,
			@RequestParam("old_master_password") String old_master_password,
			@RequestParam("confirm_password") String confirmPassword) { // 確認用パスワード	

		// 入力チェック
		if (result.hasErrors()) {
			return "masters/master-edit";
		}
		
		return masterService.updateMaster(id, masterForm, old_master_password, confirmPassword,
				session, model);
	}

	/// 削除 ///

	/// 管理者用 "管理者削除" 処理 ///
	@GetMapping("/master-delete/{master_id}/{delete_code}")
	@ResponseBody
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> masterDelete(@PathVariable String master_id, @PathVariable String delete_code,
			Model model, HttpSession session) {
		return masterService.masterDelete(master_id, delete_code, model, session);
	}

	////////////////////////// 設定 //////////////////////////

	// 設定トップページ（全体の外枠）
	@GetMapping("/settings")
	public String settingsPage() {
		return "settings/settings";
	}

	///////// ツール /////////

	/// 管理者用 ツールマスタ表示画面 ///
	@GetMapping("/settings/toolSettings.html")
	public String toolmaster(Model model) {
		toolService.toolMasterAll(model);
		return "settings/toolSettings";
	}

	/// 管理者用 "ツール追加" 処理 ///
	@PostMapping("/toolmaster/add/{category}")
	public String toolmasterAdd(Model model,
			@PathVariable String category,
			@RequestParam String tool_name) {
		toolService.toolmasterAdd(category, tool_name);
		toolService.toolMasterAll(model);
		return "redirect:/masters/settings?tab=toolSettings";
	}

	/// 管理者用 "ツール削除" 処理 ///
	@GetMapping("/tool-delete/{tool_id}/{delete_code}")
	@ResponseBody
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> toolmasterDelete(@PathVariable String tool_id, @PathVariable String delete_code) {
		return toolService.toolmasterDelete(tool_id, delete_code);
	}

	/// 管理者用 ツールマスタ編集表示 ///
	@GetMapping("/toolmaster/edit/{tool_id}")
	public String toolmasterEdit(Model model, @PathVariable String tool_id) {
		model.addAttribute("tool", toolService.findBytoolId(tool_id));
		return "settings/toolName-edit.html";
	}

	/// 管理者用 "ツール編集" 処理 ///
	@PostMapping("/toolmaster/edit/{tool_id}/{category}")
	public String toolmasterEdit(Model model,
			@PathVariable String tool_id,
			@PathVariable String category,
			@RequestParam String tool_name) {
		toolService.toolmasterEdit(tool_id, category, tool_name);
		toolService.toolMasterAll(model);
		return "redirect:/masters/settings?tab=toolSettings";
	}

	///////// 設定 言語/OS/DBマスタ /////////

	/// 表示 ///

	/// "言語設定"表示画面 ///
	@GetMapping("/settings/languageSettings.html")
	public String languagemaster(Model model) {
		projectService.techMasterAll(model);
		return "settings/languageSettings";
	}

	/// "OS設定"表示画面 ///
	@GetMapping("/settings/osSettings.html")
	public String osmaster(Model model) {
		projectService.techMasterAll(model);
		return "settings/osSettings";
	}

	/// "DB設定"表示画面 ///
	@GetMapping("/settings/dbSettings.html")
	public String dbmaster(Model model) {
		projectService.techMasterAll(model);
		return "settings/dbSettings";
	}

	/// 処理 ///

	/// 管理者用 "teck名前編集"画面 ///
	@GetMapping("/edit-techmaster/{id}")
	public String techmasterEdit(Model model,
			@PathVariable String id) {
		model.addAttribute("tech", projectService.findBytechId(id));
		return "settings/techName-edit.html";
	}

	/// "teck削除" 共通処理 ///
	@GetMapping("/delete-techmaster/{id}/{delete_code}")
	@ResponseBody
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> techmasterDelete(@PathVariable String id, @PathVariable String delete_code) {
		return projectService.techmasterDelete(id, delete_code);
	}

	/// "teck追加" 共通処理 ///
	@PostMapping("/add-techmaster/{category}")
	public String techmasterAdd(Model model,
			@PathVariable String category,
			@RequestParam String name) {
		projectService.techmasterAdd(category, name);
		projectService.techMasterAll(model);
		return "redirect:/masters/settings?tab=" + category.toLowerCase() + "Settings";
	}

	/// "teck名前編集" 共通処理 ///
	@PostMapping("/edit-techmaster/{id}/{category}")
	public String techmasterEdit(Model model,
			@PathVariable String id,
			@PathVariable String category,
			@RequestParam String name) {
		projectService.techmasterEdit(id, category, name);
		projectService.techMasterAll(model);
		return "redirect:/masters/settings?tab=" + category.toLowerCase() + "Settings";
	}

	///////// 項目の表示・非表示 /////////

	/// 表示設定画面 ///
	@GetMapping("/settings/displaySettings.html")
	public String displaySettings(Model model) {
		projectService.techMasterAll(model);
		toolService.toolMasterAll(model);
		return "settings/displaySettings";
	}

	/// 管理者用 Toolマスタ表示フラグ 取得 ///
	@GetMapping("/tool/settings/{toolName}")
	public ResponseEntity<Boolean> getToggleStateTool(@PathVariable String toolName) {
		Boolean displayFlag = toolService.getFlag(toolName);
		return ResponseEntity.ok(displayFlag);
	}

	/// 管理者用 Toolマスタ表示フラグ 切替え ///
	@PostMapping("/tool/settings/{toolName}/toggle")
	public ResponseEntity<Boolean> toggleSettingTool(@PathVariable String toolName, @RequestBody Boolean flag) {
		toolService.setFlag(toolName, flag);
		Boolean displayFlag = toolService.getFlag(toolName);
		return ResponseEntity.ok(displayFlag);
	}

	/// 管理者用 Techマスタ表示フラグ 取得 ///
	@GetMapping("/tech/settings/{techName}")
	public ResponseEntity<Boolean> getToggleStateTech(@PathVariable String techName) {
		Boolean displayFlag = projectService.getFlag(techName);
		return ResponseEntity.ok(displayFlag);
	}

	/// 管理者用 Techマスタ表示フラグ 切替え ///
	@PostMapping("/tech/settings/{techName}/toggle")
	public ResponseEntity<Boolean> toggleSettingTech(@PathVariable String techName, @RequestBody Boolean flag) {
		projectService.setFlag(techName, flag);
		Boolean displayFlag = projectService.getFlag(techName);
		return ResponseEntity.ok(displayFlag);
	}

	///////// ゴミ箱 /////////

	/// ゴミ箱表示設定画面 ///
	@GetMapping("/settings/trashSettings.html")
	public String trashSettings(Model model) {
		employeeService.employeeTrashList(model);
		return "settings/trashSettings";
	}

	/// ゴミ箱検索機能 ///
	@GetMapping("/trash-search")
	@ResponseBody
	public List<Search> trashSearch(@RequestParam("query") String query) {
		return employeeService.trashSearch(query);
	}

	/// 管理者用 "ゴミ箱社員削除" 処理 ///
	@PostMapping("/deleteMaster/{id}")
	@ResponseBody
	public ResponseEntity<Boolean> deleteEmployee(@PathVariable("id") String id) {
		try {
			return employeeService.deleteMaster(id);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(false);
		}
	}

	@PostMapping("/restore/{employee_id}")
	@ResponseBody
	/// ゴミ箱復元 ///
	public ResponseEntity<Boolean> restore(@PathVariable String employee_id) {
		return employeeService.restoreMaster(employee_id);
	}

	////////////////////////// その他 //////////////////////////

	/// 検索機能 ///
	@GetMapping("/ajax-search")
	@ResponseBody
	public List<Search> ajaxSearch(@RequestParam("query") String query) {
		return employeeService.ajaxSearch(query);
	}

	/// 印刷用画面 ///
	@GetMapping("/print/skillsheet/{employee_id}")
	public String printExcel(Model model,
			@PathVariable String employee_id) {
		mainService.employeesAllList(employee_id, model);
		return "commons/print.html";
	}

	/// エクセル出力 ///
	@GetMapping("/excel/skillsheet/{employee_id}")
	public ResponseEntity<byte[]> outputExcel(Model model,
			@PathVariable String employee_id) throws IOException {
		return mainService.employeesAllListExcel(employee_id, model);
	}
}
