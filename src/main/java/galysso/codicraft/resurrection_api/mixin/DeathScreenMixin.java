package galysso.codicraft.resurrection_api.mixin;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.network.packet.c2s.play.ClientStatusC2SPacket;
import net.minecraft.client.gui.widget.ButtonWidget.PressAction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DeathScreen.class)
public abstract class DeathScreenMixin extends Screen {

    protected DeathScreenMixin(Text title) { super(title); }

    @Inject(method = "init", at = @At("TAIL"))
    private void addResurrectionButton(CallbackInfo ci) {
        //if (!ResurrectionClient.hasOffer) return;

        // Bouton simple en bas de l’écran (à côté du bouton "Réapparaître")
        int w = 200, h = 20;
        int x = (this.width - w) / 2;
        int y = this.height / 4 + 48;

        ButtonWidget accept = ButtonWidget.builder(Text.of("Accepter la résurrection"), (PressAction) btn -> {
            MinecraftClient mc = MinecraftClient.getInstance();

            // 1) informer le serveur qu’on accepte
            ClientPlayNetworking.send(ResurrectionMod.ACCEPT, net.minecraft.network.PacketByteBufs.empty());

            // 2) envoyer le paquet vanilla pour effectuer le respawn
            /*if (mc.getNetworkHandler() != null) {
                mc.getNetworkHandler().sendPacket(new ClientStatusC2SPacket(ClientStatusC2SPacket.Mode.PERFORM_RESPAWN));
            }*/

            // 3) on consomme l’offre côté client
            //ResurrectionClient.hasOffer = false;
        }).dimensions(x, y, w, h).build();

        this.addDrawableChild(accept);
    }
}
