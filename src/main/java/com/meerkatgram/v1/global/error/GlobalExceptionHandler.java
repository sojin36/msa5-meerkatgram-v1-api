package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MultipartException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Meerkatgram 커스텀 예외 처리
     * @param e BusinessException
     * @return 응답
     */

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e) {
        // 서버의 문제(5xx)는 운영 설정의 로그에 남겨야 한다.
        if(e.getCustomErrorCode().getHttpStatus().is5xxServerError()){
            log.error(e.getMessage(), e);
        } else {
            log.debug(e.getMessage(), e);
        }

        return ResponseEntity
                .status(e.getCustomErrorCode().getHttpStatus())
                .body(GlobalResponseDTO.error(e.getCustomErrorCode()));
    }


    // 유효성 관련 핸들링
    @ExceptionHandler({
            // DTO객체 내에서 유효성 체크 예외가 발생했을 때 사용
            MethodArgumentNotValidException.class,

            // @PathVariable @RequestParam에서 선언한 제약조건들을 위반했을 때 사용
            HandlerMethodValidationException.class,

            // Request Body가 없거나 JSON형식이 잘못되었을 때 사용
            HttpMessageNotReadableException.class,

            // 형식이 잘못된 multipart 요청에서 사용
            MultipartException.class,

            // 인코딩이 깨졌거나, 파라미터의 개수 초과
            org.apache.tomcat.util.http.InvalidParameterException.class,
            // 컨트롤러 메소드의 파라미터에 전달된 값이 기대하는 타입으로 변환하지 못할 경우
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);

        return ResponseEntity.status(CustomErrorCode.INVALID_PARAMETER_ERROR.getHttpStatus())
                .body(GlobalResponseDTO.error(CustomErrorCode.INVALID_PARAMETER_ERROR));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> otherHandle(Exception e){
        log.error(e.getMessage(), e);

        return ResponseEntity.status(CustomErrorCode.SYSTEM_ERROR.getHttpStatus())
                .body(GlobalResponseDTO.error(CustomErrorCode.SYSTEM_ERROR));
    }
}
