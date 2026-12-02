package com.billye5.bonus.common;

public class BadRequestException extends RuntimeException {    // 請求參數不合法（@Valid 擋不到的）→ 400
    public BadRequestException(String message) {
        super(message);
    }
}
