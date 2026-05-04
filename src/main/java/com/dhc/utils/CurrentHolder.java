package com.dhc.utils;

public class CurrentHolder {

    private static final ThreadLocal<Integer> CURRENT_ID = new ThreadLocal<>();
    private static final ThreadLocal<Integer> CURRENT_JOB = new ThreadLocal<>();

    public static void setCurrentId(Integer userId) {
        CURRENT_ID.set(userId);
    }

    public static Integer getCurrentId() {
        return CURRENT_ID.get();
    }

    public static void setCurrentJob(Integer job) {
        CURRENT_JOB.set(job);
    }

    public static Integer getCurrentJob() {
        return CURRENT_JOB.get();
    }

    public static void remove() {
        CURRENT_ID.remove();
        CURRENT_JOB.remove();
    }
}