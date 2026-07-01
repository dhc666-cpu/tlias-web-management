package com.dhc.exception;

import com.dhc.pojo.Result;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DuplicateKeyException;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleException_returnsGenericError() {
        Result result = handler.handleException(new RuntimeException("some error"));

        assertEquals(0, result.getCode());
        assertEquals("出错了，请联系管理员", result.getMsg());
    }

    @Test
    void handleException_withNullPointerException() {
        Result result = handler.handleException(new NullPointerException("null ref"));

        assertEquals(0, result.getCode());
        assertEquals("出错了，请联系管理员", result.getMsg());
    }

    @Test
    void handleDuplicateKeyException_extractsDuplicateValue() {
        String message = "Duplicate entry 'admin' for key 'emp.username'";
        DuplicateKeyException ex = new DuplicateKeyException(message);

        Result result = handler.handleDuplicateKeyException(ex);

        assertEquals(0, result.getCode());
        assertEquals("'admin'已存在", result.getMsg());
    }

    @Test
    void handleDuplicateKeyException_withDifferentValue() {
        String message = "Duplicate entry 'test@email.com' for key 'student.email'";
        DuplicateKeyException ex = new DuplicateKeyException(message);

        Result result = handler.handleDuplicateKeyException(ex);

        assertEquals(0, result.getCode());
        assertEquals("'test@email.com'已存在", result.getMsg());
    }
}
