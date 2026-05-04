package com.dhc.mapper;

import com.dhc.pojo.Clazz;
import com.dhc.pojo.ClazzQueryParam;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface ClazzMapper {
    /*
    * 条件分页查询班级信息
    * */
    List<Clazz> page(ClazzQueryParam clazzQueryParam);

    /*
    * 根据ID查询班级详情
    * */
    @Select("select c.*,e.name master_name from clazz c left join emp e on c.master_id = e.id where c.id = #{id}")
    Clazz getById(Integer id);

    /*
    * 新增班级
    * */
    @Insert("insert into clazz(name, room, begin_date, end_date, master_id, subject, create_time, update_time) " +
            "values(#{name}, #{room}, #{beginDate}, #{endDate}, #{masterId}, #{subject}, #{createTime}, #{updateTime})")
    void insert(Clazz clazz);

    /*
    * 修改班级
    * */
    @Update("update clazz set name=#{name}, room=#{room}, begin_date=#{beginDate}, end_date=#{endDate}, " +
            "master_id=#{masterId}, subject=#{subject}, update_time=#{updateTime} where id=#{id}")
    void update(Clazz clazz);

    /*
    * 删除班级
    * */
    @Delete("delete from clazz where id = #{id}")
    void deleteById(Integer id);

    /*
    * 批量删除班级
    * */
    void deleteByIds(List<Integer> ids);
}
