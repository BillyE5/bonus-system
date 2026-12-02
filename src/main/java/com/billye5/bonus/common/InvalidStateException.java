package com.billye5.bonus.common;

public class InvalidStateException extends RuntimeException {  // 目前狀態不允許這個操作 → 409
    public InvalidStateException(String message) {
        super(message);
    }
}
