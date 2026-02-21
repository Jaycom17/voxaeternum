package com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions;

import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorCode;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public abstract class ManageClientRuntimeException extends RuntimeException {
    protected ErrorCode codigoError;

    public abstract String formatException();
}
