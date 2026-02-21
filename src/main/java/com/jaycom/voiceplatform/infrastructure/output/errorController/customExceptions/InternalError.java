package com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions;

import com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure.ErrorCode;

public class InternalError extends ManageClientRuntimeException {
    private static final String EXCEPTION_FORMAT = "%s - Violación a regla de negocio: %s";
  
    private final String internalMessage;
  
    public InternalError(final String internalMessage) {
      super(ErrorCode.VIOLACION_REGLA_DE_NEGOCIO);
      this.internalMessage = internalMessage;
    }
  
    @Override
    public String formatException() {
      return String.format(EXCEPTION_FORMAT, codigoError.getCode(), internalMessage);
    }
}
