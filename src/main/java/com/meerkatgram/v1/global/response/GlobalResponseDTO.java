package com.meerkatgram.v1.global.response;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;

// 공통 레스폰스
public record GlobalResponseDTO<T>(
        String code,
        String message,
        T payload
) {
    private static final String SUCCESS_CODE = "00";
    private static final String SUCCESS_MESSAGE = "SUCCESS";

    // 정적 팩토리 메소드
    public static <T> GlobalResponseDTO<T> success(T payload){
        return new GlobalResponseDTO<>(SUCCESS_CODE, SUCCESS_MESSAGE, payload);

    }

    public static GlobalResponseDTO<Void> success(){
        return success(null);
    }

    public static GlobalResponseDTO<Void> error(CustomErrorCode customErrorCode){
        return new GlobalResponseDTO<>(customErrorCode.getCode(), customErrorCode.name(), null);
    }
}
