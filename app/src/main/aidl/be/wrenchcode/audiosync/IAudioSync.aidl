package be.wrenchcode.audiosync;
interface IAudioSync {
 String start(int uid, int delayMs);
 void stop();
 void setDelay(int delayMs);
 String status();
 void heartbeat();
 void destroy() = 16777114;
}
