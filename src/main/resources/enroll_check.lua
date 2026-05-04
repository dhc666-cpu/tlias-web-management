-- 选课检查Lua脚本
-- KEYS[1]: 课程已选人数key (course:enrolled:{courseId})
-- KEYS[2]: 学生选课记录key (student:courses:{studentId})
-- ARGV[1]: 课程容量
-- ARGV[2]: 课程ID
-- 返回值: 1-成功, 0-失败(容量已满), -1-重复选课

local enrolledKey = KEYS[1]
local studentCoursesKey = KEYS[2]
local capacity = tonumber(ARGV[1])
local courseId = ARGV[2]

-- 检查是否已经选过这门课
-- local studentCourses = redis.call('SMEMBERS', studentCoursesKey)
-- for _, cid in ipairs(studentCourses) do
--     if cid == courseId then
--         return -1  -- 重复选课
--     end
-- end
if redis.call('SISMEMBER', studentCoursesKey, courseId) == 1 then
    return -1
end

-- 检查课程容量
local currentEnrolled = tonumber(redis.call('GET', enrolledKey) or '0')
if currentEnrolled >= capacity then
    return 0  -- 容量已满
end

-- 增加已选人数
redis.call('INCR', enrolledKey)

-- 记录学生选课
redis.call('SADD', studentCoursesKey, courseId)

return 1  -- 选课成功