package com.example.demo.controller;

import java.util.Date;
import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.form.WorkProcessForm;
import com.example.demo.service.employeeService;
import com.example.demo.service.mainService;
import com.example.demo.service.projectService;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

	private final mainService mainService;
	private final employeeService employeeService;
	private final projectService projectService;

	public EmployeeController(
			mainService mainService,
			employeeService employeeService,
			projectService projectService) {
		this.mainService = mainService;
		this.employeeService = employeeService;
		this.projectService = projectService;
	}

	/// トップ表示💪 ///
	@GetMapping
	public String top() {
		return "commons/top";
	}

	/// スキルシート表示 ///
	@GetMapping("/skillsheet/{employee_id}")
	public String update(Model model, HttpSession session,
			@PathVariable String employee_id) {
		return mainService.employeesAllList(employee_id, model);
	}

	/////////// ログイン機能 ///////////

	/// 社員ログイン ///
	@PostMapping("/login")
	public String loginForm(
			@RequestParam("employee_id") String employee_id,
			@RequestParam("employee_password") String employee_password,
			HttpSession session,
			Model model, RedirectAttributes redirectAttributes) {
		session.setAttribute("employeeId", employee_id);
		return employeeService.employeeLogin(employee_id, employee_password, session, model, redirectAttributes);
	}

	/// ログアウト ///
	@GetMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/employees";
	}

	///////// 社員用  パスワード //////////

	/// パスワード更新  画面表示 ///
	@GetMapping("/password-edit/{employee_id}")
	public String employeeEdit(Model model,HttpSession session,
			@PathVariable String employee_id) {
		if (session.getAttribute("loginMaster.password") == session.getAttribute("loginMasPass")) {
			employeeService.employeeData(employee_id, model);
			return "employees/password";
		} else if (session.getAttribute("login") == session.getAttribute("loginPass")) {
			employeeService.employeeData(employee_id, model);
			return "employees/password";  
		}
		return "redirect:/employees";
	}
		
	

	/// パスワード更新 ///
	@PostMapping("/password-edit/{employee_id}")
	public String employeeEdit(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			@PathVariable String employee_id,
			@RequestParam String old_employee_password,
			@RequestParam String new_employee_password,
			@RequestParam("confirm_password") String confirmPassword) {
		employeeService.employeeData(employee_id, model);
		return employeeService.employeeUpdate(
				employee_id,
				old_employee_password,
				new_employee_password,
				confirmPassword,
				model, redirectAttributes, session);
	}
	
	/// パスワード忘れ是正措置 ///	
	@PostMapping("/passwordReset/{id}")
	@ResponseBody
	public ResponseEntity<Boolean> passwordReset(@PathVariable("id") String employee_id) {
			return employeeService.passwordReset(employee_id);
	}
	
	/////////// 基本情報 ///////////

	/// 基本情報更新フォーム表示 ///
	@GetMapping("/edit/{employee_id}")
	public String employeeEdit(@PathVariable String employee_id, Model model) {
		return employeeService.employeeEditForm(employee_id, model);
	}

	/// 基本情報"更新"処理 ///
	@PostMapping("/basicUpdate/{employee_id}")
	public String basicUpdate(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			@PathVariable String employee_id,
			@RequestParam(value = "projectType", defaultValue = "なし") String projectType,
			@RequestParam(value = "erole", defaultValue = "なし") String erole,
			@RequestParam String skill,
			@RequestParam(required = false, defaultValue = "0") int years) {
		return employeeService.basicUpdate(model, redirectAttributes, employee_id, projectType, erole, skill, years);
	}

	/////////// プロフィール ///////////

	/// プロフィール更新フォーム表示 ///
	@GetMapping("/profile/{employee_id}")
	public String profileForm(@PathVariable String employee_id, Model model) {
		return employeeService.profileEditForm(employee_id, model);
	}

	/// プロフィール"更新"処理 ///
	@PostMapping("/profileupdate/{employee_id}")
	public String update(Model model, RedirectAttributes redirectAttributes,
			@PathVariable String employee_id,
			@RequestParam String special,
			@RequestParam String hobby,
			@RequestParam String pr) {
		return employeeService.profileUpdate(model, redirectAttributes, employee_id, special, hobby, pr);
	}

	/////////// ツール ///////////

	/// 利用ツール更新フォーム表示 ///
	@GetMapping("/tool/{employee_id}")
	public String toolForm(@PathVariable String employee_id, Model model) {
		return employeeService.toolEditForm(employee_id, model); // Thymeleaf のテンプレ
	}

	/// 利用ツール"更新"処理 ///
	@PostMapping("/toolupdate/{employee_id}")
	public String update(Model model, RedirectAttributes redirectAttributes,
			@PathVariable String employee_id,
			@RequestParam(value = "toolIds", required = false) List<Integer> toolIds) {
		return employeeService.toolsUpdate(model, redirectAttributes, employee_id, toolIds);
	}

	/////////// プロジェクト ///////////

	/// プロジェクト "追加" フォーム表示 ///
	@GetMapping("/project-new/{employee_id}")
	public String projectFormEdit(@PathVariable String employee_id) {
		return "employees/project-new.html";
	}

	/// プロジェクト "更新" フォーム表示 ///
	@GetMapping("/project-update/{employee_id}/{project_number}")
	public String projectFormUpdate(@PathVariable String employee_id, @PathVariable int project_number, Model model) {
		return mainService.projectFormUpdate(employee_id, project_number, model);
	}

	/// "プロジェクト追加" 処理 ///
	@PostMapping("/project-new/{employee_id}")
	public String PJinsert(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			@PathVariable String employee_id,
			@RequestParam int project_number,
			@RequestParam String project_name,
			@RequestParam String project_work,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date project_starttime,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date project_finishtime,
			@RequestParam String project_erole,
			@RequestParam(required = false, defaultValue = "0") int project_member) {
		return projectService.PJinsert(model, redirectAttributes, session, employee_id, project_number, project_name,
				project_work, project_starttime, project_finishtime, project_erole, project_member);
	}

	/// "プロジェクト更新" 処理 ///
	@PostMapping("/project-update/{employee_id}/{number}")
	public String PJupdate(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			// プロジェクト基本情報↓
			@PathVariable String employee_id,
			@PathVariable int number,
			@RequestParam int project_number,
			@RequestParam String project_name,
			@RequestParam String project_work,
			@RequestParam @DateTimeFormat(pattern = "yyyy-MM-dd") Date project_starttime,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date project_finishtime,
			@RequestParam String project_erole,
			@RequestParam int project_member,
			@RequestParam String project_achievement,
			// ツール↓
			@RequestParam(value = "toolIds", required = false) List<Integer> toolIds,
			// 言語/DB/OS↓
			@RequestParam(value = "techIds", required = false) List<Integer> techIds,
			@RequestParam(name = "years", required = false) List<Integer> years,
			// 作業工程↓
			WorkProcessForm form) {

		return projectService.PJupdate(model, redirectAttributes, session, employee_id, number, project_number,
				project_name, project_work, project_starttime, project_finishtime, project_erole, project_member,
				project_achievement, toolIds, techIds, years, form);
	}

	/// "プロジェクト削除" 処理 ///
	@GetMapping("/project-delete/{employee_id}/{project_number}")
	public String PJdelete(
			RedirectAttributes redirectAttributes,
			@PathVariable String employee_id,
			@PathVariable int project_number) {
		return projectService.PJdelete(redirectAttributes, employee_id, project_number);
	}
}