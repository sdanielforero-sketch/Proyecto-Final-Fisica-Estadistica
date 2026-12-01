#!/usr/bin/env bash
pkill -f "Xvfb|x11vnc|websockify|fluxbox|java" 2>/dev/null
rm -f /tmp/.X1-lock
command -v Xvfb >/dev/null || (sudo apt-get update && sudo apt-get install -y xvfb x11vnc fluxbox novnc websockify)
nohup Xvfb :1 -screen 0 1280x768x24 >/dev/null 2>&1 &
sleep 1
DISPLAY=:1 nohup fluxbox >/dev/null 2>&1 &
x11vnc -display :1 -nopw -forever -shared -bg >/dev/null 2>&1
nohup websockify --web=/usr/share/novnc/ 6080 localhost:5900 >/dev/null 2>&1 &
mkdir -p bin && javac -encoding UTF-8 -d bin src/*.java
DISPLAY=:1 nohup java -cp bin Main >/dev/null 2>&1 &
echo "Entorno listo: abre el puerto 6080 en el navegador y entra a vnc.html"
