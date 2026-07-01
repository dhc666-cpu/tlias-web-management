package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.GenderOption;
import com.dhc.pojo.JobOption;
import com.dhc.pojo.Result;
import com.dhc.service.ReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/report")
@RequireRole({1, 2, 3, 4, 5})
public class ReportController {

    @Autowired
    private ReportService reportService;

    /*
    * 统计员工职位人数
    * */
    @GetMapping("/empJobData")
    public Result getEmpJobData(){
        log.info("统计员工职位人数");
        JobOption jo = reportService.getEmpJobData();
        return Result.success(jo);
    }

    /*
    * 统计员工性别信息
    * */
    @GetMapping("/empGenderData")
    public Result getRmpGenderData(){
        log.info("统计员工性别信息");
        List<Map> list= reportService.getEmpGenderData();
        return Result.success(list);
    }
}
