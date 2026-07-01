package com.dhc.utils;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CurrentHolderTest {

    @AfterEach
    void tearDown() {
        CurrentHolder.remove();
    }

    @Test
    void setAndGetCurrentId() {
        CurrentHolder.setCurrentId(100);
        assertEquals(100, CurrentHolder.getCurrentId());
    }

    @Test
    void setAndGetCurrentJob() {
        CurrentHolder.setCurrentJob(3);
        assertEquals(3, CurrentHolder.getCurrentJob());
    }

    @Test
    void getCurrentId_whenNotSet_returnsNull() {
        assertNull(CurrentHolder.getCurrentId());
    }

    @Test
    void getCurrentJob_whenNotSet_returnsNull() {
        assertNull(CurrentHolder.getCurrentJob());
    }

    @Test
    void remove_clearsAllValues() {
        CurrentHolder.setCurrentId(5);
        CurrentHolder.setCurrentJob(2);

        CurrentHolder.remove();

        assertNull(CurrentHolder.getCurrentId());
        assertNull(CurrentHolder.getCurrentJob());
    }

    @Test
    void setCurrentId_overwritesPreviousValue() {
        CurrentHolder.setCurrentId(1);
        CurrentHolder.setCurrentId(2);
        assertEquals(2, CurrentHolder.getCurrentId());
    }

    @Test
    void setCurrentJob_overwritesPreviousValue() {
        CurrentHolder.setCurrentJob(1);
        CurrentHolder.setCurrentJob(5);
        assertEquals(5, CurrentHolder.getCurrentJob());
    }
}
