#pragma once
#include <WiFi.h>
const char* ssid = "";
const char* password = "";

//адрес платы в сети (пример)
IPAddress local_IP(192, 168, 0, 200);
//адрес вашего роутера (пример)
IPAddress gateway(192, 168, 0, 1);
//можно не менять 
IPAddress subnet(255, 255, 255, 0);
IPAddress primaryDNS(8, 8, 8, 8);
IPAddress secondaryDNS(8, 8, 4, 4);