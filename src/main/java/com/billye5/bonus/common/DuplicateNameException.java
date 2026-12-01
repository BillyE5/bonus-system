package com.billye5.bonus.common;

public class DuplicateNameException extends RuntimeException {
    public DuplicateNameException(String message) {
        super(message);          // 把訊息交給父類別保存
    }
}