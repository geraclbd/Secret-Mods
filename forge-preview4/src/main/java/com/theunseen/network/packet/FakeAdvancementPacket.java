package com.theunseen.network.packet;

import com.theunseen.network.ClientPacketBridge;
import net.minecraft.network.PacketBuffer;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

import java.util.function.Supplier;

public class FakeAdvancementPacket {

    private static final int MAX_COMPONENT_CHARS = 256;

    public final ITextComponent title;
    public final ITextComponent description;

    public FakeAdvancementPacket(ITextComponent title, ITextComponent description) {
        this.title = sanitizeComponent(title);
        this.description = sanitizeComponent(description);
    }

    private static ITextComponent sanitizeComponent(ITextComponent comp) {
        if (comp == null) {
            return StringTextComponent.EMPTY;
        }
        String plain = comp.getString();
        if (plain != null && plain.length() > MAX_COMPONENT_CHARS) {
            return new StringTextComponent(plain.substring(0, MAX_COMPONENT_CHARS));
        }
        return comp;
    }

    public FakeAdvancementPacket(String titleKey, String descriptionKey) {
        this(
                (titleKey != null && !titleKey.isEmpty()) ? new TranslationTextComponent(titleKey) : StringTextComponent.EMPTY,
                (descriptionKey != null && !descriptionKey.isEmpty()) ? new TranslationTextComponent(descriptionKey) : StringTextComponent.EMPTY
        );
    }

    public static void encode(FakeAdvancementPacket msg, PacketBuffer buf) {
        buf.writeComponent(sanitizeComponent(msg.title));
        buf.writeComponent(sanitizeComponent(msg.description));
    }

    public static FakeAdvancementPacket decode(PacketBuffer buf) {
        ITextComponent title;
        ITextComponent description;
        try {
            title = sanitizeComponent(buf.readComponent());
        } catch (Throwable t) {
            title = StringTextComponent.EMPTY;
        }
        try {
            description = sanitizeComponent(buf.readComponent());
        } catch (Throwable t) {
            description = StringTextComponent.EMPTY;
        }
        return new FakeAdvancementPacket(title, description);
    }

    public static void handle(FakeAdvancementPacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        if (ctx.getDirection() != NetworkDirection.PLAY_TO_CLIENT || ctx.getSender() != null) {
            ctx.setPacketHandled(true);
            return;
        }
        ctx.enqueueWork(() -> {
            if (ctx.getDirection().getReceptionSide().isClient()) {
                ClientPacketBridge.dispatchFakeAdvancement(msg);
            }
        });
        ctx.setPacketHandled(true);
    }
}
