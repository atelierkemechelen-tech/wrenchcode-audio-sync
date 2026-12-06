import be.wrenchcode.audiosync.DelayBuffer;
public class DelayBufferTest {
 public static void main(String[] args){for(int ms:new int[]{0,10,2000,5000}){DelayBuffer b=new DelayBuffer(48000);int offset=48*ms*2;short[] a=new short[offset+4];a[0]=123;a[1]=-456;b.process(a,a.length,ms);for(int i=0;i<a.length;i++){short expected=(short)(i==offset?123:i==offset+1?-456:0);if(a[i]!=expected)throw new AssertionError(ms+" / "+i);}System.out.println("PASS "+ms+" ms stereo");}}
}
