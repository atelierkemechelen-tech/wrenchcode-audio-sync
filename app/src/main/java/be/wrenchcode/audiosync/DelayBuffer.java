package be.wrenchcode.audiosync;
public final class DelayBuffer {
 private final short[] ring; private final int rate; private int pos;
 public DelayBuffer(int rate) { this.rate=rate; ring=new short[(rate*5+1)*2]; }
 public void process(short[] samples,int count,int ms) {
  int offset=(int)((long)rate*Math.max(0,Math.min(5000,ms))/1000)*2;
  for(int i=0;i<count;i++){ short v=samples[i]; ring[pos]=v; samples[i]=ring[(pos-offset+ring.length)%ring.length]; pos=(pos+1)%ring.length; }
 }
}
