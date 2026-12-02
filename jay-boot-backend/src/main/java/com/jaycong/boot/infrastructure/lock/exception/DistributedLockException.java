package com.jaycong.boot.infrastructure.lock.exception;

/**
 * 分布式锁获取失败异常
 */
public class DistributedLockException extends RuntimeException {
    
    public DistributedLockException(String message) {
        super(message);
    }
}
