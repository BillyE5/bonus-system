package com.billye5.bonus.common;

public class ResourceInUseException extends RuntimeException { // 資料還被別人引用，不能刪 → 409
    public ResourceInUseException(String message) {
        super(message);
    }
}
