package com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions;

import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorCode;

import lombok.Getter;

@Getter
public class ErrorEntityExists extends RuntimeException {
    private final String message;
    private final String code;

    public ErrorEntityExists(ErrorCode code) {
        super(code.getCode());
        this.message = code.getMessage();
        this.code = code.getCode();
    }

    public ErrorEntityExists(final String message) {
        super(message);
        this.message = ErrorCode.ENTIDAD_YA_EXISTE.getMessage();
        this.code = ErrorCode.ENTIDAD_YA_EXISTE.getCode();
    }
}
