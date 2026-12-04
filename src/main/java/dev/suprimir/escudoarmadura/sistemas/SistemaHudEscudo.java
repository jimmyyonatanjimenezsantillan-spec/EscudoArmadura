package dev.suprimir.escudoarmadura.sistemas;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import dev.suprimir.escudoarmadura.HudEscudo;
import dev.suprimir.escudoarmadura.EscudoArmaduraPlugin;
import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;

import javax.annotation.Nonnull;

public final class SistemaHudEscudo extends EntityTickingSystem<EntityStore> {

    private final ComponentType<EntityStore, Componentedeescudo> componenteEscudo;
    private final Query<EntityStore> query;
    private final EscudoArmaduraPlugin plugin;
    private boolean avisoPlayerRefNoDisponible;

    public SistemaHudEscudo(EscudoArmaduraPlugin plugin,
                            ComponentType<EntityStore, Componentedeescudo> componenteEscudo) {
        this.plugin = plugin;
        this.componenteEscudo = componenteEscudo;
        this.query = Query.and(Player.getComponentType(), componenteEscudo);
    }

    @Override
    public void tick(float dt,
                     int index,
                     @Nonnull ArchetypeChunk<EntityStore> chunk,
                     @Nonnull Store<EntityStore> store,
                     @Nonnull CommandBuffer<EntityStore> commandBuffer) {
        Player player = chunk.getComponent(index, Player.getComponentType());
        PlayerRef playerRef = chunk.getComponent(index, PlayerRef.getComponentType());
        Componentedeescudo escudo = chunk.getComponent(index, componenteEscudo);
        if (player == null || escudo == null) {
            return;
        }

        if (playerRef == null || !playerRef.isValid()) {
            if (!avisoPlayerRefNoDisponible) {
                plugin.getLogger().atWarning().log("[HUD Escudo] No se agrega el HUD: PlayerRef no está disponible/ válido.");
                avisoPlayerRefNoDisponible = true;
            }
            return;
        }

        if (!plugin.estaListo(chunk.getReferenceTo(index))) {
            return;
        }

        HudManager hudManager = player.getHudManager();
        if (hudManager == null) {
            plugin.getLogger().atWarning().log("[HUD Escudo] No se agrega el HUD para "
                    + playerRef.getUsername() + ": HudManager no está disponible.");
            return;
        }

        CustomUIHud hudActual = hudManager.getCustomHud(HudEscudo.KEY);
        float maximo = escudo.getMaxShield();
        if (maximo <= 0.0f) {
            if (hudActual != null) {
                plugin.getLogger().atInfo().log("[HUD Escudo] Se retira la clave " + HudEscudo.KEY
                        + " del jugador " + playerRef.getUsername() + " (" + playerRef.getUuid()
                        + ") porque el escudo máximo es " + maximo);
                hudManager.removeCustomHud(playerRef, HudEscudo.KEY);
                plugin.getLogger().atInfo().log("[HUD Escudo] Estado después de retirar: "
                        + (hudManager.getCustomHud(HudEscudo.KEY) == null ? "sin capa" : "la clave aún está registrada"));
            }
            return;
        }

        float valorVisible = Math.max(0.0f, Math.min(1.0f,
                escudo.getCurrentShield() / maximo));

        if (hudActual instanceof HudEscudo hudEscudo) {
            hudEscudo.actualizarValorEscudo(valorVisible, dt);
            return;
        }

        if (hudActual != null) {
            plugin.getLogger().atWarning().log("[HUD Escudo] La clave " + HudEscudo.KEY
                    + " ya contiene " + hudActual.getClass().getName() + "; addCustomHud la reemplazará para "
                    + playerRef.getUsername() + " (" + playerRef.getUuid() + ").");
        }

        HudEscudo hudNuevo = new HudEscudo(playerRef, plugin);
        plugin.getLogger().atInfo().log("[HUD Escudo] Llamando HudManager.addCustomHud() para jugador "
                + playerRef.getUsername() + " (" + playerRef.getUuid() + "), clave " + HudEscudo.KEY
                + ", HudManager disponible: " + (hudManager != null));
        hudManager.addCustomHud(playerRef, hudNuevo);
        hudNuevo.actualizarValorEscudo(valorVisible, 0.0f);

        CustomUIHud hudRegistrado = hudManager.getCustomHud(HudEscudo.KEY);
        if (hudRegistrado == hudNuevo) {
            plugin.getLogger().atInfo().log("[HUD Escudo] Capa registrada: clave " + HudEscudo.KEY
                    + ", jugador " + playerRef.getUsername() + " (" + playerRef.getUuid() + ").");
        } else {
            plugin.getLogger().atWarning().log("[HUD Escudo] addCustomHud() retornó, pero la clave "
                    + HudEscudo.KEY + " no apunta a la instancia recién creada para " + playerRef.getUsername()
                    + " (" + playerRef.getUuid() + ").");
        }
    }

    @Override
    public boolean isParallel(int archetypeChunkSize, int taskCount) {
        return false;
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return query;
    }
}
