import com.theunseen.data.HorrorWorldData;
import com.theunseen.config.ModConfig;
import com.theunseen.horror.VoiceNoiseDispatcher;
public class LegacyCheck {
    public static void main(String[] args) {
        for(long age:new long[]{0L,100L,1000L}) {
            HorrorWorldData d=new HorrorWorldData();
            d.advanceProgressionTime(age*24000,age*24000);
            long day=d.getEffectiveProgressionTicks(age*24000)/24000+1;
            System.out.println((day==1?"PASS":"FAIL")+" baseline normal mode: age="+age+" actual="+day+" expected=1");
            assert day==age+1;
        }
        ModConfig.enabled=true;
        FakeMic f=new FakeMic();
        f.send(f.a);
        f.server.drain();
        assert f.decodes==1 && VoiceNoiseDispatcher.events==1;
        System.out.println("FAIL baseline enabled server, no player consent, synthetic decodes=1 events=1 expected=0");
    }
}
