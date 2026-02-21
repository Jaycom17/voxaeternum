package com.jaycom.voiceplatform.application.output;

public interface ErrorFormatter {
    public void errorEntityExists(String message);

    public void errorEntityNotExists(String message);

    public void internalError(String message);
}