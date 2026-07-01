package com.dhc.controller;

import com.dhc.anno.RequireRole;
import com.dhc.pojo.*;
import com.dhc.service.ClazzService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/clazzs")
@RequireRole({1, 2, 3, 4, 5})
public class ClazzController {

    @Autowired
    private ClazzService clazzService;

    /*
    * 条件分页查询班级列表
    * */
    @GetMapping
    public Result page(ClazzQueryParam clazzQueryParam){
        log.info("条件分页查询班级列表：{}", clazzQueryParam);
        PageResult<Clazz> clazzResult = clazzService.page(clazzQueryParam);
        return Result.success(clazzResult);
    }

    /*
    * 根据ID查询班级详情
    * */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Integer id){
        log.info("根据ID查询班级详情：{}", id);
        Clazz clazz = clazzService.getById(id);
        if(clazz != null){
            return Result.success(clazz);
        }else{
            return Result.error("班级不存在");
        }
    }

    /*
    * 新增班级
    * */
    @PostMapping
    public Result save(@RequestBody Clazz clazz){
        log.info("新增班级：{}", clazz);
        clazzService.save(clazz);
        return Result.success();
    }

    /*
    * 修改班级
    * */
    @PutMapping
    public Result update(@RequestBody Clazz clazz){
        log.info("修改班级：{}", clazz);
        clazzService.update(clazz);
        return Result.success();
    }

    /*
    * 删除班级
    * */
    @DeleteMapping("/{ids}")
    public Result delete(@PathVariable List<Integer> ids){
        log.info("删除班级：{}", ids);
        clazzService.delete(ids);
        return Result.success();
    }
}
