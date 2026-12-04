package dev.suprimir.escudoarmadura.sistemas;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.SystemGroup;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.modules.entity.damage.Damage;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageEventSystem;
import com.hypixel.hytale.server.core.modules.entity.damage.DamageModule;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SistemaDanioEscudo extends DamageEventSystem {

    private final ComponentType<
            EntityStore,
            Componentedeescudo
            > componenteEscudo;

    private final Query<EntityStore> query;

    public SistemaDanioEscudo(
            ComponentType<EntityStore, Componentedeescudo> componenteEscudo
    ) {
        this.componenteEscudo = componenteEscudo;

        this.query = Query.and(
                Player.getComponentType(),
                componenteEscudo
        );
    }

    @Override
    public void handle(
            int index,
            @Nonnull ArchetypeChunk<EntityStore> chunk,
            @Nonnull Store<EntityStore> store,
            @Nonnull CommandBuffer<EntityStore> commandBuffer,
            @Nonnull Damage damage
    ) {

        if (damage.isCancelled()) {
            return;
        }

        float cantidadDanio = damage.getAmount();

        if (cantidadDanio <= 0.0f) {
            return;
        }

        Componentedeescudo shield =
                chunk.getComponent(
                        index,
                        componenteEscudo
                );

        if (shield == null) {
            return;
        }

        float escudoActual =
                shield.getCurrentShield();

        if (escudoActual <= 0.0f) {
            return;
        }

        /*
         * El escudo absorbe primero todo el daño posible.
         */
        float danioAbsorbido =
                Math.min(
                        escudoActual,
                        cantidadDanio
                );

        float danioRestante =
                cantidadDanio - danioAbsorbido;

        shield.setCurrentShield(
                escudoActual - danioAbsorbido
        );

        // Registrar el momento exacto del último golpe.
        shield.setLastDamageTime(
                System.currentTimeMillis()
        );

        /*
         * Si el escudo absorbió todo:
         * cancelamos el daño.
         */
        if (danioRestante <= 0.0f) {

            damage.setAmount(0.0f);
            damage.setCancelled(true);

            return;
        }

        /*
         * Si el escudo se rompió, solamente el daño restante
         * continúa hacia la vida.
         */
        damage.setAmount(danioRestante);
    }

    @Nullable
    @Override
    public SystemGroup<EntityStore> getGroup() {
        return DamageModule.get().getFilterDamageGroup();
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return query;
    }
}
