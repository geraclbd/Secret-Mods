import com.theunseen.compat.voicechat.*;
public class NoVoice {
    public static void main(String[] args){
        net.minecraftforge.fml.ModList.loaded=false;
        java.util.UUID id=java.util.UUID.randomUUID();
        VoiceConsent.grant(id,new Object());
        VoicechatCompat.onPlayerLogout(id);
        VoicechatCompat.shutdownIfLoaded();
        assert !VoiceConsent.hasAny() && !VoicechatCompat.isVoicechatLoaded();
        System.out.println("PASS optional bridge without any voice API classes on test classpath");
    }
}
