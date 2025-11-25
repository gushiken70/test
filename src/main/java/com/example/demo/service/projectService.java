package com.example.demo.service;

import java.time.LocalDate;
import java.time.Period;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import jakarta.servlet.http.HttpSession;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.dao.ProjectDao;
import com.example.demo.dao.ProjectTechDao;
import com.example.demo.dao.ProjectToolDao;
import com.example.demo.dao.TechMasterDao;
import com.example.demo.dao.ToolmasterDao;
import com.example.demo.form.WorkProcessForm;
import com.example.demo.model.Project;
import com.example.demo.model.ProjectTech;
import com.example.demo.model.ProjectTool;
import com.example.demo.model.Tech;
import com.example.demo.model.TechMaster;
import com.example.demo.model.Toolmaster;

@Service
public class projectService {

	private final ProjectDao projectDao;
	private final ToolmasterDao toolmasterDao;
	private final ProjectToolDao projectToolDao;
	private final ProjectTechDao projectTechDao;
	private final TechMasterDao techmasterDao;

	public projectService(
			ProjectDao projectDao,
			ToolmasterDao toolMasterDao,
			ProjectToolDao projectToolDao,
			ProjectTechDao projectTechDao,
			TechMasterDao techMasterDao) {
		this.projectDao = projectDao;
		this.toolmasterDao = toolMasterDao;
		this.projectToolDao = projectToolDao;
		this.projectTechDao = projectTechDao;
		this.techmasterDao = techMasterDao;
	}

	////////////////////////// 選択 //////////////////////////

	/// プロジェクトのリストを取得 ///
	public void projectList(String employee_id, Model model) {
		model.addAttribute("projectList", projectDao.findById(employee_id));
	}

	////////////////////////// 基本情報 //////////////////////////

	// プロジェクトの基本情報を1件取得
	public void projectModelSet(Model model, String employee_id, int project_number) {
		model.addAttribute("project", projectDao.findByProjectNo(employee_id, project_number));
	}

	/// プロジェクトの基本情報を登録  ///
	public String PJinsert(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			String employee_id,
			int project_number,
			String project_name,
			String project_work,
			Date project_starttime,
			Date project_finishtime,
			String project_erole,
			int project_member) {

		// プロジェクトナンバーの値チェック
		if (project_number < 1) {
			model.addAttribute("errorMessage", "※プロジェクトNoは1以上の整数にしてください");
			model.addAttribute("employee_id", employee_id);
			return "employees/project-new";
		}
		
		WorkProcessForm form = WorkProcessForm.defaultForm();

		// プロジェクトナンバー重複のチェック
		try {
			projectDao.insert(employee_id, project_number, project_name, project_work, project_starttime,
					project_finishtime, project_erole, project_member);
			projectDao.updateProcess(employee_id, project_number,form);
		} catch (DuplicateKeyException e) {
			model.addAttribute("errorMessage", "※プロジェクトNo： " + project_number + " は既に存在します。");
			return "employees/project-new";
		}
		// リダイレクト先にemployee_idを渡す
		redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	////////////////////////// プロジェクト全体 //////////////////////////

	/// プロジェクト全情報の更新 ///
	public String PJupdate(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			// プロジェクト基本情報↓
			String employee_id,
			int old_number, // 元のナンバー
			int new_number, // 新しいナンバー
			String project_name,
			String project_work,
			Date project_starttime,
			Date project_finishtime,
			String project_erole,
			int project_member,
			String project_achievement,
			// ツール↓
			List<Integer> toolIds,
			// 言語/DB/OS↓
			List<Integer> techIds,
			List<Integer> years,
			// 作業工程↓
			WorkProcessForm form) {
		// プロジェクトナンバーの値チェック
		if (new_number < 1) {
			model.addAttribute("errorMessage", "※プロジェクトNoは1以上の整数にしてください");
			model.addAttribute("employee_id", employee_id);
			projectModelSet(model, employee_id, old_number);
			return "employees/project-update";
		}
		try {
			projectUpdate(model, redirectAttributes, session, employee_id, old_number, new_number,
					project_name, project_work, project_starttime, project_finishtime, project_erole, project_member,
					project_achievement, toolIds, techIds, years, form);
			// 変更したプロジェクトナンバーが重複する場合
		} catch (DuplicateKeyException e) {
			model.addAttribute("errorMessage", "※プロジェクトNo： " + new_number + " は既に存在します。");
			model.addAttribute("employee_id", employee_id);
			projectModelSet(model, employee_id, old_number);
			return "employees/project-update";
		} catch (DataIntegrityViolationException e) {
			// 外部キー制約やproject_techでの重複など
			model.addAttribute("errorMessage", "※プロジェクトNo： " + new_number + " は関連データがあるため更新できません。");
			model.addAttribute("employee_id", employee_id);
			projectModelSet(model, employee_id, old_number);
			return "employees/project-update";
		}
		// リダイレクト先にemployee_idを渡す
		redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	// プロジェクト全情報 更新関数
	public void projectUpdate(Model model, RedirectAttributes redirectAttributes, HttpSession session,
			// プロジェクト基本情報↓
			String employee_id,
			int number,
			int project_number,
			String project_name,
			String project_work,
			Date project_starttime,
			Date project_finishtime,
			String project_erole,
			int project_member,
			String project_achievement,
			// ツール↓
			List<Integer> toolIds,
			// 言語/DB/OS↓
			List<Integer> techIds,
			List<Integer> years,
			// 作業工程↓
			WorkProcessForm form) {
		// 基本プロジェクト情報の更新
		projectDao.update(employee_id, project_number, project_name, project_work, project_starttime,
				project_finishtime, project_erole, project_member, project_achievement, number);

		//作業工程の更新
		projectDao.updateProcess(employee_id, project_number, form);

		// プロジェクトでの利用環境の更新
		projectTechDao.updateTechs(employee_id, project_number, techIds, years);

		// 利用ツールの更新処理
		inserttool(employee_id, project_number, toolIds);
	}

	/// "プロジェクト削除" 処理 ///
	public String PJdelete(
			RedirectAttributes redirectAttributes,
			String employee_id,
			int project_number) {
		projectDao.delete(employee_id, project_number);
		redirectAttributes.addAttribute("employee_id", employee_id);
		return "redirect:/employees/skillsheet/{employee_id}";
	}

	////////////////////////// ツール //////////////////////////

	/////////// スキルシート表示 ///////////

	/// プロジェクトナンバーを元にカテゴリーごとにツールをＭＡＰ ///
	public void projectTools(String employee_id, Model model) {

		// 社員番号から全プロジェクトを取得
		List<Project> projects = projectDao.findById(employee_id);

		// プロジェクト番号ごとにカテゴリーごとのツールをまとめる Map
		Map<Integer, Map<String, List<Toolmaster>>> projectToolMap = new HashMap<>();
		// プロジェクトごとのプロジェクトツールを取得
		for (Project project : projects) {
			List<ProjectTool> tools = projectToolDao.findById(employee_id, project.getProject_number());

			// カテゴリーごとに分類
			Map<String, List<Toolmaster>> categoryMap = new HashMap<>();
			for (ProjectTool pt : tools) {
				try {
					Toolmaster tool = toolmasterDao.findBytoolId(pt.getTool_id()); // ToolMaster から取得

					String displayCategory = convertCategoryName(tool.getCategory());
					categoryMap.computeIfAbsent(displayCategory, k -> new ArrayList<>())
							.add(tool);
				} catch (EmptyResultDataAccessException e) {

				}
			}
			projectToolMap.put(project.getProject_number(), categoryMap);
		}
		// Model に追加して Thymeleaf に渡す
		model.addAttribute("projectToolMap", projectToolMap);
	}

	/////////// 選択 ///////////

	/// プロジェクトの選択ツールからツールIDだけ取得 ///
	public List<Integer> selectProjectTool(String employee_id, int project_number) {

		// 社員番号とプロジェクト番号からプロジェクトツールを取得				
		List<ProjectTool> tools = projectToolDao.findById(employee_id, project_number);

		List<Integer> toolIds = tools.stream()
				.map(ProjectTool::getTool_id)
				.collect(Collectors.toList());
		return toolIds;
	}

	/////////// 更新 ///////////

	/// 選択ツールの更新 ///
	public void inserttool(String employee_id, int project_number, List<Integer> toolIds) {
		// 1. 既存のツールを全削除
		projectToolDao.delete(employee_id, project_number);
		// 2. 選択されたツールを再登録（nullの場合は99）
		if (toolIds != null) {
			projectToolDao.insertTools(employee_id, project_number, toolIds);
		} else {
			List<Integer> toolId = Arrays.asList(99);
			projectToolDao.insertTools(employee_id, project_number, toolId);
		}
	}

	////////////////////////// 言語/DB/OS //////////////////////////

	/////////// スキルシート表示 ///////////

	// 開発環境のデータ（言語/DB/OS + 経験年数）のリストを作成してmodelに格納する
	public void setSUMTechData(String employee_id, Model model) {

		// employee_idとcategoryを指定して、
		// tech_id / tech_name / months_used(合計値)のデータを複数のテーブルから抽出
		List<Tech> languages = projectTechDao.findTechData(employee_id, "Language");

		// マップをモデルに格納
		model.addAttribute("languages", languages);
	}

	/// プロジェクトナンバーを元にカテゴリーごとに環境をＭＡＰ ///
	public void projectTechs(String employee_id, Model model) {

		// 社員番号から全プロジェクトを取得
		List<Project> projects = projectDao.findById(employee_id);

		List<ProjectTech> emloyeeProject = projectTechDao.findById(employee_id);
		// プロジェクトツール番号を元に各ツール情報を取得

		// プロジェクト番号ごとにカテゴリーごとのツールをまとめる Map
		Map<Integer, Map<String, List<TechMaster>>> projectTechMap = new HashMap<>();

		// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
		Map<Integer, Map<String, Integer>> usedMonthsMap = new HashMap<>();

		// プロジェクトごとのプロジェクトツールを取得
		for (Project project : projects) {
			List<ProjectTech> techs = projectTechDao.findById(employee_id, project.getProject_number());

			// カテゴリーごとに分類
			Map<String, List<TechMaster>> categoryMap = new HashMap<>();

			// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
			Map<String, Integer> usedMonths = new HashMap<>();

			for (ProjectTech pt : techs) {
				try {
					TechMaster tech = techmasterDao.findBytechId(pt.getTech_id()); // TechMaster から取得

					String displayCategory = convertCategoryName(tech.getCategory());
					categoryMap.computeIfAbsent(displayCategory, k -> new ArrayList<>())
							.add(tech);
					// usedMonthの値から年月を計算して文字列にする
					int month = projectTechDao.findUsedMonths(employee_id, project.getProject_number(),
							tech.getTech_id());
					//String s = "：" + (month / 12) + "年" + (month % 12) + "ヶ月";
					usedMonths.put(tech.getTech_name(), month);
				} catch (EmptyResultDataAccessException e) {
				}
			}
			projectTechMap.put(project.getProject_number(), categoryMap);
			usedMonthsMap.put(project.getProject_number(), usedMonths);
		}
		// Model に追加して Thymeleaf に渡す
		model.addAttribute("projectTechMap", projectTechMap);
		model.addAttribute("usedMonthsMap", usedMonthsMap);
	}

	/////////// 選択 ///////////

	/// テックマスターをカテゴリごとに取得///
	public void techMaster(Model model) {
		model.addAttribute("languages", techmasterDao.findByCategory("Language"));
		model.addAttribute("databases", techmasterDao.findByCategory("DB"));
		model.addAttribute("operatingSystems", techmasterDao.findByCategory("OS"));
	}

	///選択したツールと環境を取得 ///
	public void projectUpdateList(String employee_id, int project_number, Model model) {
		// 選択ツール一覧取得
		List<Integer> selectedToolIds = selectProjectTool(employee_id, project_number);
		model.addAttribute("selectedTools", selectedToolIds);
		// 選択した利用環境のオブジェクト取得
		List<ProjectTech> selectedTechList = projectTechDao.findById(employee_id, project_number);
		model.addAttribute("selectedTechList", selectedTechList);
	}

	/////////// 更新 ///////////

	/// 選択環境の更新 ///
	public void inserttech(String employee_id, int project_number, List<Integer> techIds, List<Integer> usedMonths) {
		// 1. 既存のツールを全削除
		projectTechDao.delete(employee_id, project_number);
		// 2. 選択されたツールを再登録（nullの場合は99）
		if (techIds != null && usedMonths != null) {
			projectTechDao.insertTechs(employee_id, project_number, techIds, usedMonths);
		} else {
			List<Integer> techId = Arrays.asList(99);
			List<Integer> months = Arrays.asList(99);
			projectTechDao.insertTechs(employee_id, project_number, techId, months);
		}
	}

	////////////////////////// エクセル出力用処理 //////////////////////////

	/////////// プロジェクト ///////////

	/// エクセル用プロジェクトのリストを取得 ///
	public List<Project> projectListExcel(String employee_id) {
		List<Project> projectList = projectDao.findById(employee_id);
		return projectList;
	}

	/////////// ツール ///////////

	/// エクセル用プロジェクトナンバーを元にカテゴリーごとにツールをＭＡＰ ///
	public Map<Integer, Map<String, List<Toolmaster>>> projectToolsExcel(String employee_id) {

		// 社員番号から全プロジェクトを取得
		List<Project> projects = projectDao.findById(employee_id);

		// プロジェクト番号ごとにカテゴリーごとのツールをまとめる Map
		Map<Integer, Map<String, List<Toolmaster>>> projectToolMap = new HashMap<>();
		// プロジェクトごとのプロジェクトツールを取得
		for (Project project : projects) {
			List<ProjectTool> tools = projectToolDao.findById(employee_id, project.getProject_number());

			// カテゴリーごとに分類
			Map<String, List<Toolmaster>> categoryMap = new HashMap<>();
			for (ProjectTool pt : tools) {
				try {
					Toolmaster tool = toolmasterDao.findBytoolId(pt.getTool_id()); // ToolMaster から取得

					String displayCategory = convertCategoryName(tool.getCategory());
					categoryMap.computeIfAbsent(displayCategory, k -> new ArrayList<>())
							.add(tool);
				} catch (EmptyResultDataAccessException e) {

				}
			}
			projectToolMap.put(project.getProject_number(), categoryMap);
		}
		// Model に追加して Thymeleaf に渡す
		return projectToolMap;
	}

	/////////// 言語/OS/DB ///////////

	/// エクセル用プロジェクトナンバーを元にカテゴリーごとに環境をＭＡＰ ///
	public Map<Integer, Map<String, List<TechMaster>>> projectTechsExcel(String employee_id) {

		// 社員番号から全プロジェクトを取得
		List<Project> projects = projectDao.findById(employee_id);

		List<ProjectTech> emloyeeProject = projectTechDao.findById(employee_id);
		// プロジェクトツール番号を元に各ツール情報を取得

		// プロジェクト番号ごとにカテゴリーごとのツールをまとめる Map
		Map<Integer, Map<String, List<TechMaster>>> projectTechMap = new HashMap<>();

		// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
		Map<Integer, Map<String, String>> usedMonthsMap = new HashMap<>();

		// プロジェクトごとのプロジェクトツールを取得
		for (Project project : projects) {
			List<ProjectTech> techs = projectTechDao.findById(employee_id, project.getProject_number());

			// カテゴリーごとに分類
			Map<String, List<TechMaster>> categoryMap = new HashMap<>();

			// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
			Map<String, String> usedMonths = new HashMap<>();

			for (ProjectTech pt : techs) {
				try {
					TechMaster tech = techmasterDao.findBytechId(pt.getTech_id()); // TechMaster から取得
					String displayCategory = convertCategoryName(tech.getCategory());
					categoryMap.computeIfAbsent(displayCategory, k -> new ArrayList<>())
							.add(tech);
					// usedMonthの値から年月を計算して文字列にする
					int month = projectTechDao.findUsedMonths(employee_id, project.getProject_number(),
							tech.getTech_id());
					String s = "：" + (month / 12) + "年" + (month % 12) + "ヶ月";
					usedMonths.put(tech.getTech_name(), s);
				} catch (EmptyResultDataAccessException e) {

				}
			}
			projectTechMap.put(project.getProject_number(), categoryMap);
			usedMonthsMap.put(project.getProject_number(), usedMonths);
		}
		// Model に追加して Thymeleaf に渡す
		return projectTechMap;
	}

	/// エクセル用プロジェクトナンバーを元にカテゴリーごとに環境をＭＡＰ ///
	public Map<Integer, Map<String, String>> projectUsedMonthsMapExcel(String employee_id) {

		// 社員番号から全プロジェクトを取得
		List<Project> projects = projectDao.findById(employee_id);

		List<ProjectTech> emloyeeProject = projectTechDao.findById(employee_id);
		// プロジェクトツール番号を元に各ツール情報を取得

		// プロジェクト番号ごとにカテゴリーごとのツールをまとめる Map
		Map<Integer, Map<String, List<TechMaster>>> projectTechMap = new HashMap<>();

		// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
		Map<Integer, Map<String, String>> usedMonthsMap = new HashMap<>();

		// プロジェクトごとのプロジェクトツールを取得
		for (Project project : projects) {
			List<ProjectTech> techs = projectTechDao.findById(employee_id, project.getProject_number());

			// カテゴリーごとに分類
			Map<String, List<TechMaster>> categoryMap = new HashMap<>();

			// プロジェクト番号ごとに、選択された開発環境の使用期間をリスト化する
			Map<String, String> usedMonths = new HashMap<>();

			for (ProjectTech pt : techs) {
				try {
					TechMaster tech = techmasterDao.findBytechId(pt.getTech_id()); // TechMaster から取得

					String displayCategory = convertCategoryName(tech.getCategory());
					categoryMap.computeIfAbsent(displayCategory, k -> new ArrayList<>())
							.add(tech);
					// usedMonthの値から年月を計算して文字列にする
					int month = projectTechDao.findUsedMonths(employee_id, project.getProject_number(),
							tech.getTech_id());
					String s = "：" + (month / 12) + "年" + (month % 12) + "ヶ月";
					usedMonths.put(tech.getTech_name(), s);
				} catch (EmptyResultDataAccessException e) {

				}
			}
			projectTechMap.put(project.getProject_number(), categoryMap);
			usedMonthsMap.put(project.getProject_number(), usedMonths);
		}
		// Model に追加して Thymeleaf に渡す
		return usedMonthsMap;

	}

	// エクセル用開発環境のデータ（言語/DB/OS + 経験年数）のリストを作成してmodelに格納する
	public List<Tech> setSUMTechDataExcel(String employee_id) {

		// employee_idとcategoryを指定して、
		// tech_id / tech_name / months_used(合計値)のデータを複数のテーブルから抽出
		List<Tech> languages = projectTechDao.findTechData(employee_id, "Language");

		// マップをモデルに格納
		return languages;
	}

	////////////////////////// 設定用処理 //////////////////////////

	/////////// 言語/OS/DB ///////////

	/// 管理者用 "techマスタ" 表示 ///
	public TechMaster findBytechId(String tech_id) {
		return techmasterDao.findByAlltechId(Integer.parseInt(tech_id));
	}

	/// 管理者用 "techマスタ追加" 処理 ///
	public void techmasterAdd(String category, String tech_name) {
		techmasterDao.insert(category, tech_name);
	}

	/// 管理者用 "techマスタ編集" 処理 ///
	public void techmasterEdit(String tech_id, String category, String tech_name) {
		techmasterDao.update(tech_id, category, tech_name);
	}


	/// 管理者用 "techマスタ削除" 処理 ///
	/// 削除確認処理 ///
	public ResponseEntity<Boolean> techmasterDelete(String tech_id, String delete_code) {
		if (delete_code.equals("1234")) {
			techmasterDao.delete(tech_id);
			return ResponseEntity.ok(true);
		} else {
			return ResponseEntity.ok(false);
		}
	}

	// 表示フラグを読み取る
	public Boolean getFlag(String tech_name) {
		return techmasterDao.getFlag(tech_name);
	}

	// 表示フラグを更新
	public void setFlag(String tech_name, Boolean flag) {
		techmasterDao.setFlag(tech_name, flag);
	}

	// フラグの状態に関わらず全て読み取る
	public void techMasterAll(Model model) {
		// ツールマスターをカテゴリごとに取得
		model.addAttribute("languages", techmasterDao.findByCategoryAll("Language"));
		model.addAttribute("databases", techmasterDao.findByCategoryAll("DB"));
		model.addAttribute("operatingSystems", techmasterDao.findByCategoryAll("OS"));
	}

	////////////////////////// その他 //////////////////////////

	/// カテゴリーごとに名前変換 ///
	private String convertCategoryName(String categoryCode) {
		switch (categoryCode) {
		case "com":
			return "コミュニケーション";
		case "file":
			return "ファイル共有";
		case "prext":
			return "プロジェクト管理";
		case "ext":
			return "その他";
		case "connection":
			return "開発";
		case "Language":
			return "プログラミング言語";
		case "DB":
			return "DB";
		case "OS":
			return "OS";
		default:
			return "選択なし";
		}
	}

	////////////////////////// 日付計算 //////////////////////////

	// 2つの日付の差を〇ヶ月換算で計算
	public static int calcTotalMonths(Date startDate, Date endDate) {

		LocalDate startLocalDate = LocalDate.ofInstant(startDate.toInstant(), ZoneId.systemDefault());
		LocalDate endLocalDate = LocalDate.ofInstant(endDate.toInstant(), ZoneId.systemDefault());

		Period period = Period.between(startLocalDate, endLocalDate);

		int totalMonths = period.getYears() * 12 + period.getMonths();

		return totalMonths;
	}

	// 入社年月日から経験年数を計算
	// 生年月日から現在の年齢を計算
	// （端数は切り捨て）
	public static int calcYearsOfExperience(Date startDate) {

		// startDate & startLocalDate -> 入社年月日
		// endLocalDate -> 現在の日時
		LocalDate startLocalDate = LocalDate.ofInstant(startDate.toInstant(), ZoneId.systemDefault());
		LocalDate endLocalDate = LocalDate.ofInstant(new Date().toInstant(), ZoneId.systemDefault());

		Period period = Period.between(startLocalDate, endLocalDate);

		return period.getYears();
	}
}