package com.example.demo.service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.RichTextString;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import com.example.demo.model.Basic;
import com.example.demo.model.Employee;
import com.example.demo.model.Profile;
import com.example.demo.model.Project;
import com.example.demo.model.Tech;
import com.example.demo.model.TechMaster;
import com.example.demo.model.Toolmaster;

@Service
public class mainService {

	private final employeeService employeeService;
	private final toolService toolService;
	private final projectService projectService;
	private final profileService profileService;

	public mainService(
			toolService toolService,
			employeeService employeeservice,
			masterService masterService,
			projectService projectService,
			employeeService employeeService,
			profileService profileService) {

		this.toolService = toolService;
		this.employeeService = employeeservice;
		this.projectService = projectService;
		this.profileService = profileService;
	}

	/* 
	 * "管理者"機能 
	 */

	////////////////////////// 表示 //////////////////////////	

	/// スキルシート表示 ///
	public String employeesAllList(String employee_id, Model model) {
		// 社員と基本情報の呼び出し
		employeeService.employeeBasic(employee_id, model);
		// プロフィールの呼び出し
		profileService.profileList(employee_id, model);
		// 選択されたツールの呼び出し
		toolService.toolsCategoryModel(employee_id, model);
		// プロジェクトの呼び出し
		projectService.projectList(employee_id, model);
		// 選択されたプロジェクトツールの呼び出し
		projectService.projectTools(employee_id, model);
		// 選択されたテックの呼び出し
		projectService.projectTechs(employee_id, model);
		// 開発環境のデータ（言語 + 経験年数）を呼び出し
		projectService.setSUMTechData(employee_id, model);
		return "employees/list";
	}

	/// "プロジェクト更新" フォーム表示 ///
	public String projectFormUpdate(String employee_id, int project_number, Model model) {
		model.addAttribute("employee_id", employee_id);
		projectService.projectModelSet(model, employee_id, project_number); // プロジェクトの基本情報
		toolService.toolMaster(model); // ツールの全選択項目表示用
		projectService.techMaster(model); // テックの全選択項目表示用
		// 選択済みのツールと環境の取得
		projectService.projectUpdateList(employee_id, project_number, model);
		return "employees/project-update.html";
	}

	////////////////////////// エクセル出力用処理 //////////////////////////

	/// エクセル書き出し用 ///
	public ResponseEntity<byte[]> employeesAllListExcel(String employee_id, Model model) throws IOException {
		// 社員情報の呼び出し
		Employee employee = employeeService.employeeDataExcel(employee_id);
		// プロフィールの呼び出し
		Profile profile = profileService.profileListExcel(employee_id);
		// 基本情報の呼び出し
		Basic basic = employeeService.basicDataExcel(employee_id);
		// 選択されたツールの呼び出し
		List<Toolmaster> comTools = toolService.toolsCategoryComExcel(employee_id);
		List<Toolmaster> fileTools = toolService.toolsCategoryFileToolsExcel(employee_id);
		List<Toolmaster> prextTools = toolService.toolsCategoryPrextToolsExcel(employee_id);
		List<Toolmaster> connectionTools = toolService.toolsCategoryConnectionToolsExcel(employee_id);
		List<Toolmaster> extTools = toolService.toolsCategoryExtToolsExcel(employee_id);
		// プロジェクトの呼び出し
		List<Project> projectList = projectService.projectListExcel(employee_id);
		// 選択されたプロジェクトツールの呼び出し
		Map<Integer, Map<String, List<Toolmaster>>> projectTools = projectService.projectToolsExcel(employee_id);
		// 選択されたテックの呼び出し
		Map<Integer, Map<String, List<TechMaster>>> projectTechs = projectService.projectTechsExcel(employee_id);
		Map<Integer, Map<String, String>> usedMonths = projectService.projectUsedMonthsMapExcel(employee_id);
		// 開発環境のデータ（言語/DB/OS + 経験年数）を呼び出し
		List<Tech> languages = projectService.setSUMTechDataExcel(employee_id);

		String safeName = sanitizeFileName(employee.getName());
		String outputFileName = "skillsheet_" + safeName + ".xlsx";

		// Excelのテンプレートを読み込む
		try (InputStream fis = getClass().getResourceAsStream("/templates/skillsheet.xlsx");
				Workbook workbook = new XSSFWorkbook(fis);
				ByteArrayOutputStream baos = new ByteArrayOutputStream()) {

			Sheet sheet = workbook.getSheetAt(0); // 最初のシートを取得

			String Value;

			/// 今日の日付を入れる ///
			Cell date = cellAt(sheet, 0, 10); // 0行0列 = A1
			Date today = new Date();
			date.setCellValue(today);

			/// 社員情報の入力 ///
			Cell employeeCell;

			// 社員の名前
			employeeCell = cellAt(sheet, 1, 3); // 安全にセルを取得する関数を使う
			Value = "name:" + employee.getName();
			employeeCell.setCellValue(Value);

			Font font = workbook.createFont();
			font.setBold(true); // 太文字に設定
			font.setFontHeightInPoints((short) 14);

			CellStyle Style = workbook.createCellStyle();
			Style.setFont(font);
			employeeCell.setCellStyle(Style);

			// 職種 & 役割
			employeeCell = cellAt(sheet, 4, 3);
			Value = basic.getProjectType() + "\n" + basic.getErole();
			employeeCell.setCellValue(Value);

			// 開発経験年数
			employeeCell = cellAt(sheet, 7, 3);
			String years = basic.getYears() + "年";
			employeeCell.setCellValue(years);

			// 職種 & 役割
			employeeCell = cellAt(sheet, 11, 1);
			Value = basic.getSkill();
			employeeCell.setCellValue(Value);

			/// プロフィール情報の入力 ///
			Cell profileCell;

			// 得意分野
			profileCell = cellAt(sheet, 4, 8);
			Value = "●得意分野" + "\n" + profile.getSpecial() + "\n\n" +
					"●趣味・特技" + "\n" + profile.getHobby() + "\n\n" +
					"●自己PR" + "\n" + profile.getPr() + "\n";
			profileCell.setCellValue(Value);

			/// Tool情報の入力 ///
			Cell toolCell;

			toolCell = cellAt(sheet, 4, 6);

			Value = "コミュニケーションツール" + "\n";
			toolCell.setCellValue(Value);
			for (Toolmaster comTool : comTools) {
				Value += comTool.getTool_name() + " " + "," + " ";
				//toolCell.setCellValue(Value);
			}

			Value += "\n" + "ファイル共有ツール" + "\n";
			toolCell.setCellValue(Value);
			for (Toolmaster fileTool : fileTools) {
				Value += fileTool.getTool_name() + " " + "," + " ";
				//toolCell.setCellValue(Value);
			}

			Value += "\n" + "その他プロジェクト管理ツール" + "\n";
			toolCell.setCellValue(Value);
			for (Toolmaster prextTool : prextTools) {
				Value += prextTool.getTool_name() + " " + "," + " ";
				//toolCell.setCellValue(Value);
			}

			Value += "\n" + "開発関連ツール" + "\n";
			toolCell.setCellValue(Value);
			for (Toolmaster connectionTool : connectionTools) {
				Value += connectionTool.getTool_name() + " " + "," + " ";
				//toolCell.setCellValue(Value);
			}

			Value += "\n" + "その他ツール" + "\n";
			toolCell.setCellValue(Value);
			for (Toolmaster extTool : extTools) {
				Value += extTool.getTool_name() + " " + "," + " ";
				//toolCell.setCellValue(Value);

			}
			toolCell.setCellValue(Value);

			// カテゴリ名だけを太字にする設定
			createRichTextWithKeywords(workbook, toolCell, Value,
					List.of("コミュニケーションツール", "ファイル共有ツール",
							"その他プロジェクト管理ツール", "開発関連ツール", "その他ツール"));

			/// プロジェクト情報の入力 ///
			Cell projectCell;

			int rowNum = 25; // row index:25 ～
			int colNum = 1; // column index 6 ～ 10

			for (Project project : projectList) {

				// プロジェクトNo
				Value = Integer.toString(project.getProject_number());
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(Value);

				// プロジェクト期間

				//Date型 yyyy-mm-dd hh:mm:ss を String型 yyyy/mm/dd に変換
				SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM");

				Date starttime = project.getProject_starttime();
				String strDate_starttime = dateFormat.format(starttime);

				String strDate_finishtime;
				// finishtimeはnullでないときのみ対応する
				if (project.getProject_finishtime() != null) {
					Date finishtime = project.getProject_finishtime();
					strDate_finishtime = dateFormat.format(finishtime);
				} else {
					strDate_finishtime = "";
				}

				Value = strDate_starttime + "\n～\n" + strDate_finishtime;
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(Value);

				// 業務内容
				Value = project.getProject_name() + "\n《内容》\n" + project.getProject_work();
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(Value);

				// 役割/規模
				Value = project.getProject_erole() + "\n" + project.getProject_member() + "名";
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(Value);

				// 作業工程 F列（● or 〇 or "　"）
				Value = project.getRequirement_analysis() + "《業務分析／要件定義》\n" +
						project.getBasic_design() + "《基本設計》\n" +
						project.getDetailed_design() + "《詳細設計》\n" +
						project.getProgramming_test() + "《プログラミング／テスト》\n" +
						project.getSystem_test() + "《システムテスト》\n" +
						project.getOperation_support() + "《運用／サポート》\n" +
						project.getInfra_setup() + "《インフラ構築》\n" +
						project.getManagement() + "《マネジメント》\n" +
						project.getOthers() + "《その他》";

				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(Value);

				// 作業工程 G列はスキップ
				colNum++;

				// 言語/DB & OS/環境
				String strLang = "";
				String strDB = "";
				String strOS = "";

				for (Map.Entry<String, List<TechMaster>> categoryEntry : projectTechs.get(project.getProject_number())
						.entrySet()) {
					String categoryName = categoryEntry.getKey(); // 例: "プログラミング言語"
					List<TechMaster> techList = categoryEntry.getValue(); // 例: [Java, Python]

					if ("プログラミング言語".equals(categoryName)) {
						strLang += "《言語》\n";
						for (TechMaster language : techList) {
							// ここに処理を書く
							strLang += language.getTech_name() + "\n";
						}
					}

					if ("DB".equals(categoryName)) {
						strDB += "《DB》\n";
						for (TechMaster db : techList) {
							// ここに処理を書く
							strDB += db.getTech_name() + "\n";
						}
					}

					if ("OS".equals(categoryName)) {
						strOS += "《OS》\n";
						for (TechMaster os : techList) {
							// ここに処理を書く
							strOS += os.getTech_name() + "\n";
						}
					}
				}

				// H列：言語/DB
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(strLang + "\n" + strDB);

				// I列：OS/環境
				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(strOS);

				// ツール
				String strCom = "";
				String strFile = "";
				String strPrext = "";
				String strExt = "";
				String strConnection = "";

				for (Map.Entry<String, List<Toolmaster>> categoryEntry : projectTools.get(project.getProject_number())
						.entrySet()) {
					String categoryName = categoryEntry.getKey(); // 例: "プログラミング言語"
					List<Toolmaster> toolList = categoryEntry.getValue(); // 例: [Java, Python]

					if ("コミュニケーション".equals(categoryName)) {
						strCom += "《コミュニケーション》\n";
						for (Toolmaster com : toolList) {
							// ここに処理を書く
							strCom += com.getTool_name() + "\n";
						}
					}

					if ("ファイル共有".equals(categoryName)) {
						strFile += "《ファイル共有》\n";
						for (Toolmaster file : toolList) {
							// ここに処理を書く
							strFile += file.getTool_name() + "\n";
						}
					}

					if ("プロジェクト管理".equals(categoryName)) {
						strPrext += "《プロジェクト管理》\n";
						for (Toolmaster prext : toolList) {
							// ここに処理を書く
							strPrext += prext.getTool_name() + "\n";
						}
					}

					if ("その他".equals(categoryName)) {
						strExt += "《その他》\n";
						for (Toolmaster ext : toolList) {
							// ここに処理を書く
							strExt += ext.getTool_name() + "\n";
						}
					}

					if ("開発".equals(categoryName)) {
						strConnection += "《開発》\n";
						for (Toolmaster connection : toolList) {
							// ここに処理を書く
							strConnection += connection.getTool_name() + "\n";
						}
					}

				}

				projectCell = cellAt(sheet, rowNum, colNum++);
				projectCell.setCellValue(strCom + strFile + strPrext + strExt + strConnection);

				// 特記事項
				Value = project.getProject_achievement();
				projectCell = cellAt(sheet, rowNum, colNum);
				projectCell.setCellValue(Value);

				rowNum++;
				colNum = 1;
			}

			/// 言語経験の入力 ///
			Cell languageCell;
			int tableStartRow = 13;
			int tableEndRow = 22; // 現在の表の最後の行
			int templateRowNum = 22; // コピー元テンプレート行
			colNum = 6;

			rowNum = tableStartRow;

			for (Tech language : languages) {
				// 表の最後を超えたら行コピーして追加
				if (rowNum > tableEndRow) {
					copyRow(sheet, templateRowNum, rowNum, tableEndRow);
					tableEndRow++; // 挿入した分末尾を延長
				}

				Row currentRow = sheet.getRow(rowNum);
				if (currentRow == null)
					currentRow = sheet.createRow(rowNum);

				languageCell = currentRow.getCell(colNum);
				if (languageCell == null)
					languageCell = currentRow.createCell(colNum);

				// 値を上書き
				String value = language.getTech_name() + " : " +
						(language.getMonths_used() / 12) + "年" +
						(language.getMonths_used() % 12) + "ヶ月";
				languageCell.setCellValue(value);

				rowNum++;
			}

			// Spring サイド: Workbook を byte[] に変換
			workbook.write(baos);
			byte[] excelBytes = baos.toByteArray();

			HttpHeaders headers = new HttpHeaders();
			headers.setContentType(MediaType.parseMediaType(
					"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));

			// ✅ 日本語ファイル名を正しく扱う
			String encodedFileName = URLEncoder.encode(outputFileName, StandardCharsets.UTF_8)
					.replaceAll("\\+", "%20");

			headers.add(HttpHeaders.CONTENT_DISPOSITION,
					"attachment; filename*=UTF-8''" + encodedFileName);

			return new ResponseEntity<>(excelBytes, headers, HttpStatus.OK);
		}
	}

	/**
	* 指定した行をコピーして新しい行に作成する
	*
	* @param sheet コピー対象のシート
	* @param srcRowNum コピー元行番号
	* @param destRowNum コピー先行番号
	* @param tableEndRow 現在の表の末尾行（ここ以降の行を押し下げる）
	* @return コピーした行
	*/
	private static Row copyRow(Sheet sheet, int srcRowNum, int destRowNum, int tableEndRow) {
		// 下の行を押し下げる（tableEndRow+1 から最後まで）
		sheet.shiftRows(destRowNum, sheet.getLastRowNum(), 1, true, false);

		Row newRow = sheet.createRow(destRowNum);
		Row srcRow = sheet.getRow(srcRowNum);
		if (srcRow == null)
			return newRow;

		// 行全体のセルスタイルコピー（値はコピーしない）
		for (int i = 0; i < srcRow.getLastCellNum(); i++) {
			Cell oldCell = srcRow.getCell(i);
			if (oldCell == null)
				continue;

			Cell newCell = newRow.createCell(i);
			CellStyle newStyle = sheet.getWorkbook().createCellStyle();
			newStyle.cloneStyleFrom(oldCell.getCellStyle());
			newCell.setCellStyle(newStyle);
		}

		// 結合セルコピー（行番号だけ調整＋重複チェック）
		for (int i = 0; i < sheet.getNumMergedRegions(); i++) {
			CellRangeAddress range = sheet.getMergedRegion(i);
			if (range.getFirstRow() == srcRowNum) {
				CellRangeAddress newRange = new CellRangeAddress(
						destRowNum,
						destRowNum + (range.getLastRow() - range.getFirstRow()),
						range.getFirstColumn(),
						range.getLastColumn());

				boolean overlaps = false;
				for (int j = 0; j < sheet.getNumMergedRegions(); j++) {
					if (sheet.getMergedRegion(j).intersects(newRange)) {
						overlaps = true;
						break;
					}
				}

				if (!overlaps) {
					sheet.addMergedRegion(newRange);
				}
			}
		}

		return newRow;
	}

	// 行と列を同時に指定するメソッド
	private static Cell cellAt(Sheet sheet, int row, int col) {
		Row r = sheet.getRow(row);
		if (r == null) {
			r = sheet.createRow(row);
		}
		Cell c = r.getCell(col);
		if (c == null) {
			c = r.createCell(col);
		}
		return c;
	}


	// ファイル名に指定できない記号を置き換えるメソッド
	public static String sanitizeFileName(String name) {
		return name.replaceAll("[\\\\/:*?\"<>|]", "_");
	}

	// テキスト中のキーワードを太字にするメソッド（text：対象の文字列、keywords：太字にしたいキーワード）
	public static void createRichTextWithKeywords(Workbook workbook, Cell cell, String text, List<String> keywords) {

		//リッチテキスト（RichTextString）オブジェクトを生成
		CreationHelper helper = workbook.getCreationHelper();
		RichTextString richText = helper.createRichTextString(text);

		// 通常フォント
		Font normalFont = workbook.createFont();
		normalFont.setBold(false);
		normalFont.setFontName("Meiryo");
		normalFont.setFontHeightInPoints((short) 9);

		// 太字フォント
		Font boldFont = workbook.createFont();
		boldFont.setBold(true);
		boldFont.setFontName("Meiryo");
		boldFont.setFontHeightInPoints((short) 9);

		// 全体に通常フォントを適用
		richText.applyFont(normalFont);

		// 各キーワードを検索して太字フォントを適用
		//  richText.applyFont(《キーワードの開始位置》,《キーワードの終了位置》, boldFont);
		for (String keyword : keywords) {
			int index = text.indexOf(keyword);
			while (index != -1) {
				int end = index + keyword.length();
				richText.applyFont(index, end, boldFont);
				index = text.indexOf(keyword, end); // 次の出現箇所
			}
		}
		cell.setCellValue(richText);
	}

}
