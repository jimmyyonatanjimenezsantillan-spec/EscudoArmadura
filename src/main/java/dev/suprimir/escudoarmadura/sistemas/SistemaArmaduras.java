package dev.suprimir.escudoarmadura.sistemas;

import com.hypixel.hytale.component.Archetype;
import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.EntityEventSystem;

import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.ecs.InventoryChangeEvent;
import com.hypixel.hytale.server.core.inventory.InventoryComponent;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import dev.suprimir.escudoarmadura.EscudoArmaduraPlugin;
import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;

import javax.annotation.Nonnull;

public class SistemaArmaduras
        extends EntityEventSystem<EntityStore, InventoryChangeEvent> {

    private final EscudoArmaduraPlugin plugin;

    private final ComponentType<
            EntityStore,
            Componentedeescudo
            > componenteEscudo;

    public SistemaArmaduras(
            EscudoArmaduraPlugin plugin,
            ComponentType<EntityStore, Componentedeescudo> componenteEscudo
    ) {
        super(InventoryChangeEvent.class);

        this.plugin = plugin;
        this.componenteEscudo = componenteEscudo;
    }

    @Override
    public void handle(
            int index,
            @Nonnull ArchetypeChunk<EntityStore> chunk,
            @Nonnull Store<EntityStore> store,
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull InventoryChangeEvent event
    ) {

        // Solo procesar cambios del inventario de armadura.
        if (event.getComponentType()
                != InventoryComponent.Armor.getComponentType()) {
            return;
        }

        Player player = chunk.getComponent(
                index,
                Player.getComponentType()
        );

        if (player == null) {
            return;
        }

        ItemContainer armorContainer = event.getItemContainer();

        float maxShield = 0.0f;

        var configuracion = plugin.getConfiguracion();
        maxShield = calcularEscudoMaximo(
                armorContainer,
                configuracion,
                obtenerVidaMaxima(chunk, index)
        );

        Ref<EntityStore> ref =
                chunk.getReferenceTo(index);

        Componentedeescudo shield =
                commandBuffer.ensureAndGetComponent(
                        ref,
                        componenteEscudo
                );

        float escudoAnterior =
                shield.getCurrentShield();

        float maximoAnterior =
                shield.getMaxShield();

        shield.setMaxShield(maxShield);

        /*
         * Al equipar armadura por primera vez llenamos el escudo.
         *
         * En cambios posteriores conservamos el escudo actual
         * siempre que no supere el nuevo máximo.
         */
        if (maximoAnterior <= 0.0f && maxShield > 0.0f) {

            shield.setCurrentShield(maxShield);

        } else {

            shield.setCurrentShield(
                    Math.min(
                            escudoAnterior,
                            maxShield
                    )
            );
        }

        plugin.getLogger().atInfo().log(
                "Escudo recalculado: " +
                        shield.getCurrentShield() +
                        "/" +
                        shield.getMaxShield()
        );

    }

    /** Vida máxima del jugador, o 0 si no se puede leer. */
    public static float obtenerVidaMaxima(
            @Nonnull ArchetypeChunk<EntityStore> chunk,
            int index
    ) {
        var stats = chunk.getComponent(
                index,
                com.hypixel.hytale.server.core.modules.entitystats.EntityStatMap.getComponentType()
        );
        if (stats == null) {
            return 0.0f;
        }
        var vida = stats.get(
                com.hypixel.hytale.server.core.modules.entitystats.asset.DefaultEntityStatTypes.getHealth()
        );
        return vida == null ? 0.0f : vida.getMax();
    }

    /** Suma de armaduras limitada a una fracción de la vida máxima. */
    public static float calcularEscudoMaximo(
            @Nonnull ItemContainer armorContainer,
            @Nonnull dev.suprimir.escudoarmadura.configuracion.ConfiguracionEscudo configuracion,
            float vidaMaxima
    ) {
        float suma = calcularEscudoMaximo(armorContainer, configuracion);
        if (vidaMaxima <= 0.0f) {
            return suma;
        }
        return Math.min(suma, vidaMaxima * configuracion.getFraccionMaximaDeVida());
    }

    public static float calcularEscudoMaximo(
            @Nonnull ItemContainer armorContainer,
            @Nonnull dev.suprimir.escudoarmadura.configuracion.ConfiguracionEscudo configuracion
    ) {
        float maxShield = 0.0f;

        for (short slot = 0;
             slot < armorContainer.getCapacity();
             slot++) {

            var itemStack = armorContainer.getItemStack(slot);

            if (itemStack == null || itemStack.isEmpty()) {
                continue;
            }

            var item = itemStack.getItem();

            if (item == null || item.getArmor() == null) {
                continue;
            }

            maxShield += configuracion.obtenerEscudoParaArmadura(
                    itemStack.getItemId(),
                    item.getItemLevel()
            );
        }

        return maxShield;
    }

    @Override
    public Query<EntityStore> getQuery() {
        return Archetype.empty();
    }
}
