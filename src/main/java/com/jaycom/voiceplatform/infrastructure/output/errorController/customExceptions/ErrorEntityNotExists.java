package com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions;

import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorCode;

import lombok.Getter;

@Getter
public class ErrorEntityNotExists extends RuntimeException {
    private final String message;
    private final String code;

    public ErrorEntityNotExists(ErrorCode code) {
        super(code.getCode());
        this.message = code.getMessage();
        this.code = code.getCode();
    }

    public ErrorEntityNotExists(final String message) {
        super(message);
        this.message = ErrorCode.ENTIDAD_NO_ENCONTRADA.getMessage();
        this.code = ErrorCode.ENTIDAD_NO_ENCONTRADA.getCode();
    }
}
