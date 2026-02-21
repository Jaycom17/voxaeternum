package com.jaycom.voiceplatform.infrastructure.output.errorController.formatter;

import org.springframework.stereotype.Service;

import com.jaycom.voiceplatform.application.output.ErrorFormatter;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.ErrorEntityExists;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.ErrorEntityNotExists;
import com.jaycom.voiceplatform.infrastructure.output.errorController.customExceptions.InternalError;

@Service
public class ErrorFormatterImpl implements ErrorFormatter{

    @Override
    public void errorEntityExists(String message) {
        ErrorEntityExists objErrorEntityExists = new ErrorEntityExists(message);
        throw objErrorEntityExists;
    }

    @Override
    public void errorEntityNotExists(String message) {
        ErrorEntityNotExists objErrorEntityNotExists = new ErrorEntityNotExists(message);
        throw objErrorEntityNotExists;
    }

    @Override
    public void internalError(String message) {
        InternalError objInternalError = new InternalError(message);
        throw objInternalError;
    }
    
}
