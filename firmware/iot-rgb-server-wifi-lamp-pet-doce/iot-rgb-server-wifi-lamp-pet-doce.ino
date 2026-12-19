#include <WiFi.h>
#include <WebServer.h>
#include <ArduinoJson.h>
#include "secrets.h"

#include <ESPmDNS.h>
#include <ArduinoOTA.h>

const int pwmFreq = 5000;
const int pwmResolution = 8;
const unsigned long maxFadeMs = 60000;

struct RgbChannel {
  int pins[3];
  int current[3];
  int start[3];
  int target[3];
  int baseColor[3];
  unsigned long fadeStartMs;
  unsigned long fadeDurationMs;
  bool fading;
  bool pulse;
  bool pulseUp;
};

RgbChannel lamp1 = {{7, 6, 5}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, 0, 0, false, false, true};
RgbChannel lamp2 = {{3, 4, 10}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, {0, 0, 0}, 0, 0, false, false, true};

WebServer server(80);

void writeLampPwm(const RgbChannel& lamp) {
  for (int i = 0; i < 3; i++) {
    ledcWrite(lamp.pins[i], lamp.current[i]);
  }
}

void updateFade(RgbChannel& lamp, unsigned long now) {
  if (!lamp.fading) {
    return;
  }

  unsigned long elapsed = now - lamp.fadeStartMs;
  if (elapsed >= lamp.fadeDurationMs) {
    for (int i = 0; i < 3; i++) {
      lamp.current[i] = lamp.target[i];
    }
    writeLampPwm(lamp);

    if (lamp.pulse && lamp.fadeDurationMs > 0) {
      lamp.pulseUp = !lamp.pulseUp;
      for (int i = 0; i < 3; i++) {
        lamp.start[i] = lamp.current[i];
        lamp.target[i] = lamp.pulseUp ? lamp.baseColor[i] : 0;
      }
      lamp.fadeStartMs = now;
    } else {
      lamp.fading = false;
    }
    return;
  }

  float progress = (float)elapsed / (float)lamp.fadeDurationMs;
  bool changed = false;

  for (int i = 0; i < 3; i++) {
    int nextVal = (int)lroundf(lamp.start[i] + (lamp.target[i] - lamp.start[i]) * progress);
    if (nextVal != lamp.current[i]) {
      lamp.current[i] = nextVal;
      changed = true;
    }
  }

  if (changed) {
    writeLampPwm(lamp);
  }
}

void handleLedPost(RgbChannel& lamp) {
  String postBody = server.arg("plain");
  JsonDocument doc;
  DeserializationError error = deserializeJson(doc, postBody);

  if (error) {
    server.send(400, "application/json", "{\"error\":\"Invalid JSON format\"}");
    return;
  }

  if (!doc["isAvailable"].isNull()) {
    server.send(200, "application/json", "{\"info\":\"lamp is working\"}");
    return;
  }

  int nextTarget[3] = {lamp.baseColor[0], lamp.baseColor[1], lamp.baseColor[2]};
  const char* keys[3] = {"r", "g", "b"};

  for (int i = 0; i < 3; i++) {
    if (doc[keys[i]].is<int>()) {
      nextTarget[i] = constrain(doc[keys[i]].as<int>(), 0, 255);
    }
  }

  unsigned long fadeMs = 0;
  if (doc["fadeMs"].is<long>() || doc["fadeMs"].is<unsigned long>()) {
    long rawFade = doc["fadeMs"].as<long>();
    if (rawFade > 0) {
      fadeMs = min((unsigned long)rawFade, maxFadeMs);
    }
  }

  bool hasColor = (nextTarget[0] + nextTarget[1] + nextTarget[2]) > 0;
  lamp.pulse = (fadeMs > 0) && hasColor;
  lamp.pulseUp = true;

  for (int i = 0; i < 3; i++) {
    lamp.baseColor[i] = nextTarget[i];
    lamp.start[i] = lamp.current[i];
    lamp.target[i] = nextTarget[i];
  }

  if (fadeMs == 0) {
    for (int i = 0; i < 3; i++) {
      lamp.current[i] = lamp.target[i];
    }
    lamp.fading = false;
    writeLampPwm(lamp);
  } else {
    lamp.fadeStartMs = millis();
    lamp.fadeDurationMs = fadeMs;
    lamp.fading = true;
  }

  String response;
  JsonDocument responseDoc;
  responseDoc["status"] = "success";

  JsonObject current = responseDoc["current_color"].to<JsonObject>();
  current["r"] = lamp.baseColor[0];
  current["g"] = lamp.baseColor[1];
  current["b"] = lamp.baseColor[2];
  responseDoc["fadeMs"] = fadeMs;

  serializeJson(responseDoc, response);
  server.send(200, "application/json", response);
}

void handleStatusGet() {
  JsonDocument doc;

  JsonObject l1 = doc["lamp1"].to<JsonObject>();
  l1["r"] = lamp1.baseColor[0];
  l1["g"] = lamp1.baseColor[1];
  l1["b"] = lamp1.baseColor[2];

  JsonObject l2 = doc["lamp2"].to<JsonObject>();
  l2["r"] = lamp2.baseColor[0];
  l2["g"] = lamp2.baseColor[1];
  l2["b"] = lamp2.baseColor[2];

  doc["isActive"] = true;
  doc["isWorking"] = (lamp1.baseColor[0] + lamp1.baseColor[1] + lamp1.baseColor[2] +
                      lamp2.baseColor[0] + lamp2.baseColor[1] + lamp2.baseColor[2]) > 0;

  String response;
  serializeJson(doc, response);
  server.send(200, "application/json", response);
}

void setup() {
  Serial.begin(115200);

  for (int i = 0; i < 3; i++) {
    ledcAttach(lamp1.pins[i], pwmFreq, pwmResolution);
    ledcAttach(lamp2.pins[i], pwmFreq, pwmResolution);
  }
  writeLampPwm(lamp1);
  writeLampPwm(lamp2);

  if (!WiFi.config(local_IP, gateway, subnet, primaryDNS, secondaryDNS)) {
    Serial.println("Ошибка конфигурации статического IP!");
  }

  WiFi.begin(ssid, password);
  Serial.print("Подключение к Wi-Fi");
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
    neopixelWrite(RGB_BUILTIN, 0, 50, 0);
  }

  Serial.println("");
  Serial.print("IP-адрес ESP32-C3: ");
  Serial.println(WiFi.localIP());

  server.on("/api/lamp/color/1", HTTP_POST, []() {
    handleLedPost(lamp1);
  });
  server.on("/api/lamp/color/2", HTTP_POST, []() {
    handleLedPost(lamp2);
  });
  server.on("/api/lamp/status", HTTP_GET, handleStatusGet);

  server.begin();
  Serial.println("API Сервер запущен");
  neopixelWrite(RGB_BUILTIN, 128, 0, 0);

  ArduinoOTA.setHostname("ESP32-C3-RGB");
  ArduinoOTA.onStart([]() {
    server.stop();
    neopixelWrite(RGB_BUILTIN, 0, 0, 128);
  });
  ArduinoOTA.onEnd([]() {
    neopixelWrite(RGB_BUILTIN, 0, 128, 0);
  });
  ArduinoOTA.onError([](ota_error_t error) {
    neopixelWrite(RGB_BUILTIN, 255, 0, 0);
  });
  ArduinoOTA.begin();
}

void loop() {
  server.handleClient();
  ArduinoOTA.handle();

  unsigned long now = millis();
  updateFade(lamp1, now);
  updateFade(lamp2, now);

  delay(2);
}
