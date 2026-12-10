package com.meerkatgram.v1.global.error.custom;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {
    private final CustomErrorCode customErrorCode;

    public BusinessException(CustomErrorCode customErrorCode, String message){
        super(message);
        this.customErrorCode = customErrorCode;
    }
}

