#!/bin/sh
# Opens the virtual screen, the page that shows it and the program. Closing the program opens it again.
set -eu

export DISPLAY=:1
# A container that restarts still has the files of the last screen.
rm -f /tmp/.X1-lock /tmp/.X11-unix/X1
# Only the page inside this container can reach the screen, so it has no password.
Xvnc :1 -geometry 1280x800 -depth 24 -SecurityTypes None -localhost -AlwaysShared -AcceptSetDesktopSize=0 &
until [ -S /tmp/.X11-unix/X1 ]; do sleep 0.1; done
openbox &
websockify --web /usr/share/novnc 6080 localhost:5901 &

trap 'exit 0' TERM INT
while true; do
    java -jar /opt/haktoo.jar &
    wait $! || true
done
