const callIdInput = document.getElementById("callId");
const wsUrlInput = document.getElementById("wsUrl");
const connectBtn = document.getElementById("connectBtn");
const disconnectBtn = document.getElementById("disconnectBtn");
const startBtn = document.getElementById("startBtn");
const stopBtn = document.getElementById("stopBtn");
const endBtn = document.getElementById("endBtn");
const eventsEl = document.getElementById("events");
const statusEl = document.getElementById("status");

const AUDIO_TARGET_RATE = 16000;
const PCM_MAX = 0x7fff;

let ws;
let audioCtx;
let mediaStream;
let processor;
let gainNode;
let nextPlayTime = 0;

function logEvent(message) {
  const time = new Date().toLocaleTimeString();
  eventsEl.textContent += `[${time}] ${message}\n`;
  eventsEl.scrollTop = eventsEl.scrollHeight;
}

function updateStatus(text) {
  statusEl.textContent = text;
}

function buildWsUrl() {
  const callId = callIdInput.value.trim() || `call-${Date.now()}`;
  callIdInput.value = callId;

  if (wsUrlInput.value.trim()) {
    return wsUrlInput.value.trim().replace("{callId}", callId);
  }

  const protocol = window.location.protocol === "https:" ? "wss" : "ws";
  return `${protocol}://${window.location.host}/ws-audio/calls/${callId}`;
}

function downsampleBuffer(buffer, inputRate, targetRate) {
  if (targetRate === inputRate) {
    return buffer;
  }

  const ratio = inputRate / targetRate;
  const newLength = Math.round(buffer.length / ratio);
  const result = new Float32Array(newLength);
  let offsetResult = 0;
  let offsetBuffer = 0;

  while (offsetResult < result.length) {
    const nextOffsetBuffer = Math.round((offsetResult + 1) * ratio);
    let sum = 0;
    let count = 0;
    for (let i = offsetBuffer; i < nextOffsetBuffer && i < buffer.length; i += 1) {
      sum += buffer[i];
      count += 1;
    }
    result[offsetResult] = count > 0 ? sum / count : 0;
    offsetResult += 1;
    offsetBuffer = nextOffsetBuffer;
  }

  return result;
}

function floatTo16BitPCM(floatBuffer) {
  const length = floatBuffer.length;
  const output = new Int16Array(length);
  for (let i = 0; i < length; i += 1) {
    let s = Math.max(-1, Math.min(1, floatBuffer[i]));
    output[i] = s < 0 ? s * 0x8000 : s * PCM_MAX;
  }
  return output;
}

function handleBinaryAudio(arrayBuffer) {
  if (!audioCtx) {
    audioCtx = new (window.AudioContext || window.webkitAudioContext)();
  }

  const int16 = new Int16Array(arrayBuffer);
  const float32 = new Float32Array(int16.length);
  for (let i = 0; i < int16.length; i += 1) {
    float32[i] = int16[i] / PCM_MAX;
  }

  const buffer = audioCtx.createBuffer(1, float32.length, AUDIO_TARGET_RATE);
  buffer.copyToChannel(float32, 0, 0);

  const source = audioCtx.createBufferSource();
  source.buffer = buffer;
  source.connect(audioCtx.destination);

  if (nextPlayTime < audioCtx.currentTime) {
    nextPlayTime = audioCtx.currentTime + 0.05;
  }

  source.start(nextPlayTime);
  nextPlayTime += buffer.duration;
}

async function startMic() {
  if (!ws || ws.readyState !== WebSocket.OPEN) {
    logEvent("WS not connected.");
    return;
  }

  if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
    logEvent("getUserMedia is not available. Use HTTPS or localhost.");
    return;
  }

  audioCtx = new (window.AudioContext || window.webkitAudioContext)();
  mediaStream = await navigator.mediaDevices.getUserMedia({ audio: true });
  const source = audioCtx.createMediaStreamSource(mediaStream);
  processor = audioCtx.createScriptProcessor(4096, 1, 1);
  gainNode = audioCtx.createGain();
  gainNode.gain.value = 0;

  processor.onaudioprocess = (event) => {
    if (!ws || ws.readyState !== WebSocket.OPEN) {
      return;
    }

    const input = event.inputBuffer.getChannelData(0);
    const downsampled = downsampleBuffer(input, audioCtx.sampleRate, AUDIO_TARGET_RATE);
    const pcm16 = floatTo16BitPCM(downsampled);
    ws.send(pcm16.buffer);
  };

  source.connect(processor);
  processor.connect(gainNode);
  gainNode.connect(audioCtx.destination);

  logEvent("Mic streaming started.");
  startBtn.disabled = true;
  stopBtn.disabled = false;
  endBtn.disabled = false;
}

function stopMic() {
  if (processor) {
    processor.disconnect();
    processor.onaudioprocess = null;
  }
  if (mediaStream) {
    mediaStream.getTracks().forEach((track) => track.stop());
  }
  if (audioCtx) {
    audioCtx.close();
  }

  processor = null;
  mediaStream = null;
  audioCtx = null;
  gainNode = null;

  logEvent("Mic streaming stopped.");
  startBtn.disabled = false;
  stopBtn.disabled = true;
}

connectBtn.addEventListener("click", () => {
  const url = buildWsUrl();
  wsUrlInput.value = url;

  ws = new WebSocket(url);
  ws.binaryType = "arraybuffer";

  ws.onopen = () => {
    updateStatus("Connected");
    logEvent(`WS connected: ${url}`);
    connectBtn.disabled = true;
    disconnectBtn.disabled = false;
    startBtn.disabled = false;
  };

  ws.onclose = () => {
    updateStatus("Disconnected");
    logEvent("WS disconnected.");
    connectBtn.disabled = false;
    disconnectBtn.disabled = true;
    startBtn.disabled = true;
    stopMic();
  };

  ws.onerror = () => {
    logEvent("WS error.");
  };

  ws.onmessage = (event) => {
    if (typeof event.data === "string") {
      logEvent(event.data);
      return;
    }

    handleBinaryAudio(event.data);
  };
});

disconnectBtn.addEventListener("click", () => {
  if (ws) {
    ws.close();
  }
});

startBtn.addEventListener("click", () => {
  startMic().catch((err) => logEvent(`Mic error: ${err.message}`));
});

stopBtn.addEventListener("click", () => {
  stopMic();
});

endBtn.addEventListener("click", () => {
  if (ws && ws.readyState === WebSocket.OPEN) {
    ws.send(JSON.stringify({ type: "end" }));
    logEvent("Sent END.");
  }
});

window.addEventListener("beforeunload", () => {
  if (ws) {
    ws.close();
  }
});

updateStatus("Disconnected");
wsUrlInput.value = buildWsUrl();
