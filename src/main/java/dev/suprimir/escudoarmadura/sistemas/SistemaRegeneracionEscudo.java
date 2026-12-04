package dev.suprimir.escudoarmadura.sistemas;

import com.hypixel.hytale.component.ArchetypeChunk;
import com.hypixel.hytale.component.CommandBuffer;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.system.tick.EntityTickingSystem;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import dev.suprimir.escudoarmadura.EscudoArmaduraPlugin;
import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;

import javax.annotation.Nonnull;

public class SistemaRegeneracionEscudo
        extends EntityTickingSystem<EntityStore> {

    private final ComponentType<
            EntityStore,
            Componentedeescudo
            > componenteEscudo;

    private final EscudoArmaduraPlugin plugin;

    private final Query<EntityStore> query;
    public SistemaRegeneracionEscudo(
            ComponentType<EntityStore, Componentedeescudo> componenteEscudo,
            EscudoArmaduraPlugin plugin
    ) {
        this.componenteEscudo = componenteEscudo;
        this.plugin = plugin;

        this.query = Query.and(
                Player.getComponentType(),
                componenteEscudo
        );
    }

    @Override
    public void tick(
            float dt,
            int index,
            @Nonnull ArchetypeChunk<EntityStore> chunk,
            @Nonnull Store<EntityStore> store,
            @Nonnull CommandBuffer<EntityStore> commandBuffer
    ) {

        Componentedeescudo shield =
                chunk.getComponent(
                        index,
                        componenteEscudo
                );

        if (shield == null) {
            return;
        }

        float maxShield =
                shield.getMaxShield();

        float currentShield =
                shield.getCurrentShield();

        if (maxShield <= 0.0f) {
            return;
        }

        if (currentShield >= maxShield) {
            return;
        }

        var configuracion =
                plugin.getConfiguracion();

        float demora =
                configuracion.getDemoraRegeneracionSegundos();

        float regeneracion =
                configuracion.getRegeneracionPorSegundo();

        long ultimoDanio =
                shield.getLastDamageTime();

        /*
         * Si todavía no ha recibido ningún daño,
         * no necesitamos esperar.
         */
        if (ultimoDanio > 0L) {

            long tiempoTranscurrido =
                    System.currentTimeMillis()
                            - ultimoDanio;

            long demoraMilisegundos =
                    (long) (demora * 1000.0f);

            if (tiempoTranscurrido < demoraMilisegundos) {
                return;
            }

        }

        /*
         * Regenerar según el tiempo real transcurrido.
         *
         * dt está expresado en segundos.
         */
        float cantidadRegenerada =
                regeneracion * dt;

        shield.setCurrentShield(
                Math.min(
                        maxShield,
                        currentShield + cantidadRegenerada
                )
        );

    }

    @Override
    public boolean isParallel(
            int archetypeChunkSize,
            int taskCount
    ) {
        return false;
    }

    @Nonnull
    @Override
    public Query<EntityStore> getQuery() {
        return query;
    }
}
