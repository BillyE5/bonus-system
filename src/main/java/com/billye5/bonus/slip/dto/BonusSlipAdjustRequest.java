package com.billye5.bonus.slip.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

public record BonusSlipAdjustRequest(
        @NotNull(message = "金額必填")
        @DecimalMin(value = "0", message = "金額不可為負數")
        @Digits(integer = 15, fraction = 0, message = "金額必須是整數")
        BigDecimal amount,

        @NotNull(message = "version 必填（請帶查詢時拿到的 version）")
        Integer version) {}
