package dev.suprimir.escudoarmadura.sistemas;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent.Armor;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import dev.suprimir.escudoarmadura.EscudoArmaduraPlugin;
import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;

import javax.annotation.Nonnull;

public final class SistemaInicializacionArmaduras
        extends EntityTickingSystem<EntityStore> {

    private final EscudoArmaduraPlugin plugin;
    private final ComponentType<EntityStore, Componentedeescudo> componenteEscudo;
    private final Query<EntityStore> query;

    public SistemaInicializacionArmaduras(
            EscudoArmaduraPlugin plugin,
            ComponentType<EntityStore, Componentedeescudo> componenteEscudo
    ) {
        this.plugin = plugin;
        this.componenteEscudo = componenteEscudo;
        this.query = Player.getComponentType();
    }

    @Override
    public void tick(
            float dt,
            int index,
            @Nonnull ArchetypeChunk<EntityStore> chunk,
            @Nonnull Store<EntityStore> store,
            @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {
        Armor armor = chunk.getComponent(
                index,
                InventoryComponent.Armor.getComponentType()
        );

        if (armor == null) {
            return;
        }

        ItemContainer container = armor.getInventory();
        if (container == null) {
            return;
        }

        float maximoCalculado = SistemaArmaduras.calcularEscudoMaximo(
                container,
                plugin.getConfiguracion(),
                SistemaArmaduras.obtenerVidaMaxima(chunk, index)
        );

        Ref<EntityStore> ref = chunk.getReferenceTo(index);
        Componentedeescudo escudo = commandBuffer.ensureAndGetComponent(
                ref,
                componenteEscudo
        );
        float maximoAnterior = escudo.getMaxShield();
        float actualAnterior = escudo.getCurrentShield();

        escudo.setMaxShield(maximoCalculado);

        if (maximoAnterior <= 0.0f && maximoCalculado > 0.0f) {
            escudo.setCurrentShield(maximoCalculado);
        } else {
            escudo.setCurrentShield(
                    Math.min(actualAnterior, maximoCalculado)
            );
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
