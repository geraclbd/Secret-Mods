import com.theunseen.compat.voicechat.*;
import com.theunseen.config.ModConfig;
import com.theunseen.horror.VoiceNoiseDispatcher;
import de.maxhenkel.voicechat.api.events.*;
public class VoiceCheck {
    public static void main(String[] args) {
        FakeMic f=new FakeMic();
        f.send(f.a);
        assert f.reads==0 && f.decodes==0;
        ModConfig.enabled=true;
        f.send(f.a); f.send(f.b);
        assert f.reads==0 && f.decodes==0;
        System.out.println("PASS no consent, two players: no packet reads or decodes");
        long first=VoiceConsent.grant(f.a.getUUID(),f.a);
        assert first==VoiceConsent.grant(f.a.getUUID(),f.a);
        f.send(f.a); f.send(f.b);
        assert f.reads==1 && f.decodes==1 && f.lastSamples[0]==0 && f.lastSamples[1]==0;
        assert f.server.tasks.size()==1;
        VoicechatCompat.onPlayerLogout(f.a.getUUID());
        assert f.closes==1;
        f.send(f.a);
        assert f.reads==1;
        assert VoiceConsent.grant(f.a.getUUID(),f.a)!=first;
        f.server.drain();
        assert VoiceNoiseDispatcher.events==0;
        System.out.println("PASS revoked decoder closed, PCM cleared, queued event discarded after re-grant");
        f.send(f.a); f.send(f.b);
        f.server.drain();
        assert VoiceNoiseDispatcher.events==1 && f.decodes==2;
        f.events.fire(PlayerDisconnectedEvent.class,()->f.a.getUUID());
        assert !VoiceConsent.hasAny() && f.closes==2;
        f.send(f.a); assert f.reads==2;
        System.out.println("PASS consent isolated per connection and cleared on disconnect");
        VoiceConsent.grant(f.b.getUUID(),f.b); f.send(f.b);
        ModConfig.enabled=false; VoicechatCompat.disableIfNeeded();
        f.server.drain();
        assert !VoiceConsent.hasAny() && f.closes==3 && VoiceNoiseDispatcher.events==1;
        ModConfig.enabled=true; f.send(f.b); assert f.decodes==3;
        VoiceConsent.grant(f.b.getUUID(),f.b); f.send(f.b);
        f.events.fire(VoicechatServerStoppedEvent.class,new VoicechatServerStoppedEvent(){});
        f.server.drain();
        assert !VoiceConsent.hasAny() && f.closes==4 && VoiceNoiseDispatcher.events==1;
        System.out.println("PASS no stale events after server opt-out or session shutdown");
    }
}
