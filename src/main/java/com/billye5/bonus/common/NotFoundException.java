package com.billye5.bonus.common;

public class NotFoundException extends RuntimeException {      // 找不到資料 → 404
    public NotFoundException(String message) {
        super(message);
    }
}
