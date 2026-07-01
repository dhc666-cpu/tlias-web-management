package com.dhc.pojo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void success_noData() {
        Result result = Result.success();

        assertEquals(1, result.getCode());
        assertEquals("success", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void success_withData() {
        String data = "test-data";
        Result result = Result.success(data);

        assertEquals(1, result.getCode());
        assertEquals("success", result.getMsg());
        assertEquals("test-data", result.getData());
    }

    @Test
    void success_withObjectData() {
        Dept dept = new Dept();
        dept.setId(1);
        dept.setName("Engineering");

        Result result = Result.success(dept);

        assertEquals(1, result.getCode());
        assertNotNull(result.getData());
        assertEquals(dept, result.getData());
    }

    @Test
    void error_withMessage() {
        Result result = Result.error("something went wrong");

        assertEquals(0, result.getCode());
        assertEquals("something went wrong", result.getMsg());
        assertNull(result.getData());
    }

    @Test
    void error_withEmptyMessage() {
        Result result = Result.error("");

        assertEquals(0, result.getCode());
        assertEquals("", result.getMsg());
    }
}
