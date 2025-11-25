package com.example.demo.form;
 
import lombok.Data;
 
@Data
public class WorkProcessForm {
    private String requirement_analysis = "　";
    private String basic_design = "　";
    private String detailed_design = "　";
    private String programming_test = "　";
    private String system_test = "　";
    private String operation_support = "　";
    private String infra_setup = "　";
    private String management = "　";
    private String others = "　";

    public static WorkProcessForm defaultForm() {
        WorkProcessForm form = new WorkProcessForm();
        String blank = "　";
        form.requirement_analysis = blank;
        form.basic_design = blank;
        form.detailed_design = blank;
        form.programming_test = blank;
        form.system_test = blank;
        form.operation_support = blank;
        form.infra_setup = blank;
        form.management = blank;
        form.others = blank;
        return form;
    }
}