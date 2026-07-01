package com.dhc.controller;

import com.dhc.anno.Log;
import com.dhc.anno.RequireRole;
import com.dhc.pojo.Dept;
import com.dhc.pojo.Result;
import com.dhc.service.DeptService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RequestMapping("/depts")
@RestController
@RequireRole({1, 2, 3, 4, 5})
public class DeptController {

    @Autowired
    private DeptService deptService;

    /*
    * 查询部门列表
    * */
    //@RequestMapping(value = "/depts",method = RequestMethod.GET)
    @GetMapping
    public Result list(){
        //System.out.println("查询全部部门数据");
        log.info("查询全部部门数据");
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    /*
    * 删除部门  方式一：HttpServletRequest 获取请求参数
    * */
    /*@DeleteMapping("/depts")
    public Result delete(HttpServletRequest request){
        String idStr = request.getParameter("id");
        Integer id = Integer.parseInt(idStr);
        System.out.println("删除部门，id："+id);
        return Result.success();
    }*/


    /*
     * 删除部门  方式二：@RequestParam 获取请求参数
     * 通过在url中，http://localhost:8080/depts?id=1
     * */
    @Log
    @DeleteMapping
    public Result delete(Integer id){
        //System.out.println("删除部门，id："+id);
        log.info("删除部门，id：{}",id);
        deptService.deleteById(id);
        return Result.success();
    }


    /*
     * 添加部门
     * json格式的请求参数，通过RequestBody注解将json通过实体对象接收
     * */
    @Log
    @PostMapping
    public Result add(@RequestBody Dept dept){
        //System.out.println("添加部门" + dept);
        log.info("添加部门" + dept);
        deptService.add(dept);
        return Result.success();
    }

    /*
    * 根据id查询部门
    * 通过路径参数查询：depts/1
    * 通过PathVariable注解接收路径参数
    * */
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable Integer id){
        //System.out.println("查询部门id："+id);
        log.info("查询部门id："+id);
        Dept info = deptService.getInfo(id);
        return Result.success(info);
    }


    /*
    * 修改部门
    * */
    @Log
    @PutMapping
    public Result update(@RequestBody Dept dept){
        //System.out.println("修改部门"+dept);
        log.info("修改部门"+dept);
        deptService.update(dept);
        return Result.success();
    }
}
