package dev.suprimir.escudoarmadura;

import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.util.Config;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import dev.suprimir.escudoarmadura.componentes.Componentedeescudo;
import dev.suprimir.escudoarmadura.configuracion.ConfiguracionEscudo;
import dev.suprimir.escudoarmadura.sistemas.SistemaArmaduras;
import dev.suprimir.escudoarmadura.sistemas.SistemaDanioEscudo;
import dev.suprimir.escudoarmadura.sistemas.SistemaRegeneracionEscudo;
import dev.suprimir.escudoarmadura.sistemas.SistemaHudEscudo;
import dev.suprimir.escudoarmadura.sistemas.SistemaInicializacionArmaduras;

import javax.annotation.Nonnull;

public class EscudoArmaduraPlugin extends JavaPlugin {

    private final Config<ConfiguracionEscudo> config;

    private final Set<Ref<EntityStore>> jugadoresListos = ConcurrentHashMap.newKeySet();

    private ComponentType<EntityStore, Componentedeescudo> componenteEscudo;

    public EscudoArmaduraPlugin(@Nonnull JavaPluginInit init) {
        super(init);

        config = withConfig(
                "configuracion_escudo",
                ConfiguracionEscudo.CODEC
        );
    }

    @Override
    protected void setup() {

        config.save();

        componenteEscudo = getEntityStoreRegistry().registerComponent(
                Componentedeescudo.class,
                Componentedeescudo::new
        );

        getEntityStoreRegistry().registerSystem(
                new SistemaArmaduras(
                        this,
                        componenteEscudo
                )
        );

        getEntityStoreRegistry().registerSystem(
                new SistemaInicializacionArmaduras(
                        this,
                        componenteEscudo
                )
        );

        getEntityStoreRegistry().registerSystem(
                new SistemaDanioEscudo(
                        componenteEscudo
                )
        );

        getEntityStoreRegistry().registerSystem(
                new SistemaRegeneracionEscudo(
                        componenteEscudo,
                        this
                )
        );

        getEntityStoreRegistry().registerSystem(
                new SistemaHudEscudo(this, componenteEscudo)
        );

        getEventRegistry().registerGlobal(
                PlayerReadyEvent.class,
                evento -> jugadoresListos.add(evento.getPlayerRef())
        );
    }

    /** El HUD solo se agrega cuando el cliente ya terminó de cargar. */
    public boolean estaListo(Ref<EntityStore> ref) {
        return jugadoresListos.contains(ref);
    }

    public void marcarDesconectado(Ref<EntityStore> ref) {
        jugadoresListos.remove(ref);
    }

    public ComponentType<EntityStore, Componentedeescudo> getComponenteEscudo() {
        return componenteEscudo;
    }

    public ConfiguracionEscudo getConfiguracion() {
        return config.get();
    }
}
