package com.dhc.service.impl;


import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.dhc.mapper.EmpExprMapper;
import com.dhc.mapper.EmpMapper;
import com.dhc.pojo.*;
import com.dhc.service.EmpService;
import com.dhc.service.RedisService;
import com.dhc.utils.JwtUtils;
import com.dhc.utils.Mutex;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class EmpServiceImpl implements EmpService {

    @Autowired
    private EmpMapper empMapper;

    @Autowired
    private EmpExprMapper empExprMapper;

    @Autowired
    private RedisService  redisService;

    @Autowired
    private Mutex lock;

    /*
    * 分页查询
    * */
    //原始分页查询
    /*@Override
    public PageResult<Emp> page(Integer page, Integer pageSize) {
        //调用Mapper接口，查询总记录数
        Long total = empMapper.count();
        //调用Mapper接口，查询结果列表
        Integer start = (page - 1) * pageSize;
        List<Emp> rows = empMapper.list(start, pageSize);
        return new PageResult<Emp>(total,rows);*/

    /*
    * PageHelper实现分页查询
    * */
    @Override
    public PageResult<Emp> page(EmpQueryParam empQueryParam) {
        //1.设置分页参数（PageHelper）
        PageHelper.startPage(empQueryParam.getPage(),empQueryParam.getPageSize());
        //2.执行查询
        List<Emp> list = empMapper.list(empQueryParam);
        //3.解析查询结果并封装
        Page<Emp> p = (Page<Emp>) list;
        return new PageResult<Emp>(p.getTotal(),p.getResult());
    }

    /*
    * 新增员工
    * */
    @Transactional //事务管理
    @Override
    public void save(Emp emp) {
        //添加员工信息
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.insert(emp);

        //添加员工工作经历信息
        List<EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            //遍历集合，为empId赋值
            exprList.forEach(empExpr ->
                    empExpr.setEmpId(emp.getId()));
            empExprMapper.insertBatch(exprList);
        }
    }

    /*
    * 删除员工
    * */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void delete(List<Integer> ids) {
        //批量删除员工信息
        empMapper.deleteByIds(ids);
        //批量删除员工工作经历信息
        empExprMapper.deleteByEmpIds(ids);
    }

    @Resource
    private StringRedisTemplate stringRedisTemplate;
    /*
    * 根据id查询员工信息
    * */
    @Override
    public Emp getInfo(Integer id) {
        //缓存穿透
        //Emp emp = getWithPassThrough(id);

        //互斥锁解决缓存击穿
        Emp emp = getWithMutex(id);
        /*if(emp == null){
            return Result.error("员工不存在");
        }
        return Result.success(emp);*/
        return emp;
    }

    /*
     * 互斥锁解决击穿
     * */
    public Emp getWithMutex(Integer id) {
        String key = "emp:id:" + id;
        //1.尝试从Redis缓存中获取员工信息
        String empJson = stringRedisTemplate.opsForValue().get(key);
        //2.判断缓存是否存在员工信息
        if(StrUtil.isNotBlank(empJson)){
            //3.存在，直接返回
            return JSONUtil.toBean(empJson, Emp.class);
        }
        //判断命中的是否是空值
        if(empJson != null){
            return null;
        }
        //4.实现缓存重建
        //4.1 获取互斥锁
        String lockkey = "lock:emp:" + id;
        Emp emp = null;
        try {
            boolean isLock = lock.tryLock(lockkey);
            //4.2 判断是否获取成功
            if(!isLock){
                //4.3失败，则休眠并重试
                Thread.sleep(50);
                return getWithMutex(id);
            }
            //4.3失败，则休眠并重试
            //4.4成功，根据id查询数据库
            emp = empMapper.getById(id);
            //5.数据库不存在，返回错误
            if(emp == null){
                //将空值缓存到Redis中
                stringRedisTemplate.opsForValue().set(key, "", 2L, TimeUnit.MINUTES);
                return null;
            }
            //6.将员工信息缓存到Redis中
            stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(emp), 60 * 60 * 24, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } finally {
            //7.释放互斥锁
            lock.unLock(lockkey);
        }
        //8.返回员工信息
        return emp;
    }

    /*
    * 穿透
    * */
    public Emp getWithPassThrough(Integer id) {
        String key = "emp:id:" + id;
        //1.尝试从Redis缓存中获取员工信息
        String empJson = stringRedisTemplate.opsForValue().get(key);
        //2.判断缓存是否存在员工信息
        if(StrUtil.isNotBlank(empJson)){
            //3.存在，直接返回
            return JSONUtil.toBean(empJson, Emp.class);
        }
        //判断命中的是否是空值
        if(empJson != null){
            return null;
        }
        //4.不存在，查询数据库
        Emp emp = empMapper.getById(id);
        //5.数据库不存在，返回错误
        if(emp == null){
            //将空值缓存到Redis中
            stringRedisTemplate.opsForValue().set(key, "", 2L, TimeUnit.MINUTES);
            return null;
        }
        //6.将员工信息缓存到Redis中
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(emp), 60 * 60 * 24, TimeUnit.SECONDS);
        return emp;
    }

    /*
    * 修改员工信息
    * */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void update(Emp emp) {
        //1.根据id修改员工的基本信息
        emp.setUpdateTime(LocalDateTime.now());
        empMapper.update(emp);
        //2.根据id修改员工的工作经历信息
        //2.1 先根据员工id删除原有的工作经历
        empExprMapper.deleteByEmpIds(Arrays.asList(emp.getId()));
        //2.2 再添加这个员工新的工作经历
        List<EmpExpr> exprList = emp.getExprList();
        if(!CollectionUtils.isEmpty(exprList)){
            exprList.forEach(empExpr -> empExpr.setEmpId(emp.getId()));
            empExprMapper.insertBatch(exprList);
        }
        //删除缓存
        stringRedisTemplate.delete("emp:id:" + emp.getId());
    }

    /*
    * 登录
    * */
    @Override
    public LoginInfo login(Emp emp) {
        // 1. 调用Mapper接口，根据用户名和密码查询员工
        Emp e = empMapper.selectByUsernameAndPassword(emp);
        // 2. 判断员工是否存在，存在则返回员工信息，不存在则返回null
        if(e != null){
            log.info("员工登录成功：id={}, username={}", e.getId(), e.getUsername());
            // 生成JWT令牌
            Map<String,Object> claims = new HashMap<>();
            claims.put("id",e.getId());
            claims.put("username",e.getUsername());
            claims.put("job",e.getJob()); // 添加职位信息到Token中
            
            String token = JwtUtils.generateToken(claims);

            // 将token存储到Redis中，设置过期时间为24小时
            String redisKey = "token:" + e.getId();
            redisService.set(redisKey, token, 24 * 60 * 60);

            return new LoginInfo(e.getId(),e.getUsername(),e.getName(),token);
        }
        return null;
    }
}
