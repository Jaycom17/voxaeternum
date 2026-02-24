package com.jaycom.voiceplatform.infrastructure.input.websocket.service;

public interface SpeechToTextService {
    String transcribePcm16k(byte[] pcmData);
}
