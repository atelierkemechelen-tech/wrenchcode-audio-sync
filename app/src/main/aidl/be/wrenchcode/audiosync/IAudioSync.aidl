package be.wrenchcode.audiosync;
interface IAudioSync {
 String start(int uid, int delayMs) = 0;
 void stop() = 1;
 void setDelay(int delayMs) = 2;
 String status() = 3;
 void heartbeat() = 4;
 void destroy() = 16777114;
}
