import com.theunseen.compat.voicechat.UnseenVoicechatPlugin;
import de.maxhenkel.voicechat.api.*;
import de.maxhenkel.voicechat.api.events.*;
import de.maxhenkel.voicechat.api.opus.OpusDecoder;
import de.maxhenkel.voicechat.api.packets.MicrophonePacket;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;

// Synthetic numbers only. The test never opens a microphone or calls a real codec.
final class FakeMic {
    final MinecraftServer server = new MinecraftServer();
    final ServerPlayerEntity a = new ServerPlayerEntity(server), b = new ServerPlayerEntity(server);
    final EventRegistration events = new EventRegistration();
    int reads, decodes, closes;
    short[] lastSamples;
    FakeMic() {
        UnseenVoicechatPlugin plugin = new UnseenVoicechatPlugin();
        plugin.initialize(() -> new OpusDecoder(){
            boolean closed;
            public short[] decode(byte[] fake){
                assert !closed;
                decodes++;
                lastSamples = new short[]{30000, -30000};
                return lastSamples;
            }
            public boolean isClosed(){return closed;}
            public void close(){assert !closed;closed=true;closes++;}
        });
        plugin.registerEvents(events);
    }
    void send(final ServerPlayerEntity p) {
        events.fire(MicrophonePacketEvent.class,new MicrophonePacketEvent(){
            public VoicechatConnection getSenderConnection(){return () -> () -> p;}
            public MicrophonePacket getPacket(){
                reads++;
                return new MicrophonePacket(){
                    public boolean isWhispering(){return false;}
                    public byte[] getOpusEncodedData(){return new byte[]{0};}
                };
            }
        });
    }
}
