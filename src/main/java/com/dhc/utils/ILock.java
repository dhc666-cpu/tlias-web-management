package com.dhc.utils;

public interface ILock {

    /*
    * 尝试获取锁
    * timesoutSec 锁持有的时间，过期后自动释放
    * return true：获取锁成功；false：获取锁失败
    * */
    boolean tryLock(Long timeoutSec);

    /*
    * 释放锁
    * */
    void unLock();

}
