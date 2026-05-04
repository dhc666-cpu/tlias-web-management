package com.dhc.mapper;

/*
* 员工工作经历管理
* */

import com.dhc.pojo.EmpExpr;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface EmpExprMapper {

    /*
    * 批量保存员工工作经历信息
    * */
//    @Insert("insert into emp_expr (emp_id, begin, end, company, job) " +
//            "")
    void insertBatch(List<EmpExpr> exprList);


    /*
    * 根据员工id批量删除员工工作经历信息
    * */
    void deleteByEmpIds(List<Integer> empIds);
}
