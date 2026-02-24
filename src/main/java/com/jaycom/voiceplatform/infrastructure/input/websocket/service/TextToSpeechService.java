package com.jaycom.voiceplatform.infrastructure.input.websocket.service;

public interface TextToSpeechService {
    byte[] synthesizePcm16k(String text);
}
