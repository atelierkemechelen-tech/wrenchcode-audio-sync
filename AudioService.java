package be.wrenchcode.audiosync;
import android.content.Context;
import android.media.*;
import android.os.*;
import java.lang.reflect.*;

// Experimental privileged route. No firmware changes, no capture-policy override.
public class AudioService extends IAudioSync.Stub {
 private final Context context;
 private volatile boolean running; private volatile int delay=2000;
 private volatile long lastHeartbeat; private volatile String message="Gereed";
 private Thread worker;
 public AudioService(Context context){this.context=context;}
 private static Object call(Object o,String name,Class<?>[] types,Object... args)throws Exception{return o.getClass().getMethod(name,types).invoke(o,args);}
 private static Class<?> cls(String s)throws Exception{return Class.forName("android.media.audiopolicy."+s);}
 private static Object builder(String s,Class<?>[] types,Object... args)throws Exception{return cls(s+"$Builder").getConstructor(types).newInstance(args);}
 private static final Class<?>[] NONE=new Class<?>[0];
 public synchronized String start(int uid,int ms){
  if(worker!=null&&worker.isAlive())return "Stop eerst de bestaande sessie.";
  if(uid<10000||uid==android.os.Process.myUid())return "Ongeldige app-UID";
  delay=Math.max(0,Math.min(5000,ms));lastHeartbeat=SystemClock.elapsedRealtime(); running=true;message="Route wordt getest";
  worker=new Thread(()->runAudio(uid),"AudioSync");worker.start();return message;
 }
 public void setDelay(int ms){delay=Math.max(0,Math.min(5000,ms));}
 public void heartbeat(){lastHeartbeat=SystemClock.elapsedRealtime();}
 public String status(){return message;}
 public void stop(){running=false;}
 public void destroy(){stop();android.os.Process.killProcess(android.os.Process.myPid());}
 private void runAudio(int uid){
  AudioManager am=null; Object policy=null; AudioRecord rec=null; AudioTrack track=null; boolean registered=false; String result="Gestopt";
  try{
   am=(AudioManager)context.getSystemService(Context.AUDIO_SERVICE);
   AudioDeviceInfo bt=null;for(AudioDeviceInfo d:am.getDevices(AudioManager.GET_DEVICES_OUTPUTS))if(d.getType()==AudioDeviceInfo.TYPE_BLUETOOTH_A2DP||d.getType()==26||d.getType()==27||d.getType()==30){bt=d;break;}
   if(bt==null)throw new IllegalStateException("Geen Bluetooth-media-uitgang gevonden");
   int rate=48000; AudioFormat fmt=new AudioFormat.Builder().setSampleRate(rate).setEncoding(AudioFormat.ENCODING_PCM_16BIT).setChannelMask(AudioFormat.CHANNEL_OUT_STEREO).build();
   Object rb=builder("AudioMixingRule",NONE);
   int matchUid=cls("AudioMixingRule").getField("RULE_MATCH_UID").getInt(null);
   call(rb,"addMixRule",new Class[]{int.class,Object.class},matchUid,Integer.valueOf(uid));
   int matchUsage=cls("AudioMixingRule").getField("RULE_MATCH_ATTRIBUTE_USAGE").getInt(null);
   call(rb,"addRule",new Class[]{AudioAttributes.class,int.class},new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build(),matchUsage);
   Object rule=call(rb,"build",NONE);
   Object mb=builder("AudioMix",new Class[]{cls("AudioMixingRule")},rule);
   call(mb,"setFormat",new Class[]{AudioFormat.class},fmt);
   call(mb,"setRouteFlags",new Class[]{int.class},cls("AudioMix").getField("ROUTE_FLAG_LOOP_BACK").getInt(null));
   Object mix=call(mb,"build",NONE);
   Object pb=builder("AudioPolicy",new Class[]{Context.class},context);
   call(pb,"addMix",new Class[]{cls("AudioMix")},mix);policy=call(pb,"build",NONE);
   int code=(Integer)AudioManager.class.getMethod("registerAudioPolicy",cls("AudioPolicy")).invoke(am,policy);
   if(code!=0)throw new IllegalStateException("AudioPolicy geweigerd: "+code);registered=true;
   rec=(AudioRecord)call(policy,"createAudioRecordSink",new Class[]{cls("AudioMix")},mix);
   if(rec==null||rec.getState()!=AudioRecord.STATE_INITIALIZED)throw new IllegalStateException("Loopback niet beschikbaar");
   int min=AudioTrack.getMinBufferSize(rate,AudioFormat.CHANNEL_OUT_STEREO,AudioFormat.ENCODING_PCM_16BIT);
   track=new AudioTrack.Builder().setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).setContentType(AudioAttributes.CONTENT_TYPE_MUSIC).build()).setAudioFormat(fmt).setBufferSizeInBytes(Math.max(4096,min)).setTransferMode(AudioTrack.MODE_STREAM).build();
   if(!track.setPreferredDevice(bt))throw new IllegalStateException("Bluetooth-route geweigerd");
   rec.startRecording();track.play();DelayBuffer buffer=new DelayBuffer(rate);short[] block=new short[960];long frames=0;message="Loopback actief; controleer hoorbaar resultaat";
   while(running&&SystemClock.elapsedRealtime()-lastHeartbeat<12000){
    int n=rec.read(block,0,block.length,AudioRecord.READ_NON_BLOCKING);if(n<0)throw new IllegalStateException("AudioRecord: "+n);
    if(n==0){Thread.sleep(5);continue;}
    buffer.process(block,n,delay);int p=0;while(p<n&&running&&SystemClock.elapsedRealtime()-lastHeartbeat<12000){int w=track.write(block,p,n-p,AudioTrack.WRITE_NON_BLOCKING);if(w<0)throw new IllegalStateException("AudioTrack: "+w);if(w==0){Thread.sleep(5);continue;}p+=w;}
    frames+=n/2;AudioDeviceInfo actual=track.getRoutedDevice();if(actual!=null&&actual.getId()!=bt.getId())throw new IllegalStateException("Bluetooth-route gewijzigd");
    message="Loopback actief | "+delay+" ms | frames: "+frames+" | test op dubbele audio";
   }
  }catch(Throwable e){Throwable cause=e instanceof InvocationTargetException&&e.getCause()!=null?e.getCause():e;result="FOUT: "+cause;}
  finally{running=false;if(rec!=null){try{rec.stop();}catch(Exception ignored){}try{rec.release();}catch(Exception ignored){}}if(track!=null){try{track.pause();track.flush();}catch(Exception ignored){}try{track.release();}catch(Exception ignored){}}if(registered){try{AudioManager.class.getMethod("unregisterAudioPolicy",cls("AudioPolicy")).invoke(am,policy);}catch(Throwable e){message="Route-opruiming mislukt; herstart service";android.os.Process.killProcess(android.os.Process.myPid());}}message=result;}
 }
}
