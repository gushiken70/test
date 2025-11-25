package com.example.demo.form;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

@Data
public class EmployeeForm {
	
	@NotBlank(message = "IDは必須です")
	@Pattern(regexp =  "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]*$", message = "※社員番号は半角英数字で入力してください")
    private String employee_id;
	
	@NotBlank(message = "パスワードは必須です")
	@Size(min = 8, max = 16, message = "※パスワードは8文字以上16文字以下で入力してください")
	@Pattern(regexp =  "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]*$", message = "※パスワードは半角英数字で入力してください")
    private String employee_password;
	
	
    private String name;
    private String projectType;
    private String erole;
    private String skill;
    private int years;
}