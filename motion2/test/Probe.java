import com.theunseen.data.HorrorWorldData;
import com.theunseen.config.ModConfig;
import com.theunseen.horror.VoiceNoiseDispatcher;
public class Probe {
 public static void main(String[] args) {
    for(long age:new long[]{0L,100L,1000L}){
      HorrorWorldData d=new HorrorWorldData();
      d.advanceProgressionTime(age*24000,age*24000);
      assert d.getEffectiveProgressionTicks(age*24000)==0;
      System.out.println("PASS fresh Motion2 campaign, age "+age);
      d.advanceProgressionTime(24000000,age*24000+1);
      System.out.println("Motion2 unconditional tick, elapsed="+d.getEffectiveProgressionTicks(0));
    }
    ModConfig.enabled=true;
    FakeMic m=new FakeMic();
    m.send(m.a);m.send(m.b);m.server.drain();
    System.out.println("Motion2 enabled server without individual opt-in: packet reads="+m.reads+" decodes="+m.decodes+" dispatched="+VoiceNoiseDispatcher.events);
    assert m.decodes==2 && VoiceNoiseDispatcher.events==2;
 }
}
