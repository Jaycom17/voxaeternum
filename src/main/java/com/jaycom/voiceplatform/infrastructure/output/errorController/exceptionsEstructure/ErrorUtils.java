package com.jaycom.voiceplatform.infrastructure.output.errorController.exceptionsEstructure;

public final class ErrorUtils {
    ErrorUtils() {

    }

    public static Error crearError(final String errorCode, final String message, final Integer httpCode) {
        final Error error = new Error();
        error.setErrorCode(errorCode);
        error.setMessage(message);
        error.setHttpCode(httpCode);
        return error;
    }
}
