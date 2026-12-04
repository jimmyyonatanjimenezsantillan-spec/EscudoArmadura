package dev.suprimir.escudoarmadura;

import com.hypixel.hytale.server.core.entity.entities.player.hud.CustomUIHud;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import dev.suprimir.escudoarmadura.EscudoArmaduraPlugin;

import javax.annotation.Nonnull;

public final class HudEscudo extends CustomUIHud {

    public static final String KEY = "dev.suprimir.escudoarmadura.shield";
    private final EscudoArmaduraPlugin plugin;
    private float ultimoValorEnviado = Float.NaN;
    private int ultimoEstado = 0;

    public HudEscudo(@Nonnull PlayerRef playerRef, @Nonnull EscudoArmaduraPlugin plugin) {
        super(playerRef, KEY);
        this.plugin = plugin;
        plugin.getLogger().atInfo().log("[HUD Escudo] Creado para jugador "
                + playerRef.getUsername() + " (" + playerRef.getUuid() + "), clave " + KEY);
    }

    @Override
    protected void build(@Nonnull UICommandBuilder commandBuilder) {
        plugin.getLogger().atInfo().log("[HUD Escudo] build(): ejecutando append(\"HudEscudo.ui\") para "
                + getPlayerRef().getUsername() + " (" + getPlayerRef().getUuid() + ")");
        commandBuilder.append("HudEscudo.ui");
        plugin.getLogger().atInfo().log("[HUD Escudo] append(\"HudEscudo.ui\") agregado al UICommandBuilder para "
                + getPlayerRef().getUsername() + " (" + getPlayerRef().getUuid() + ")");
    }

    private static final int FRAMES = 40;
    private float suavizado = Float.NaN;

    public void actualizarValorEscudo(float valor, float dt) {
        float objetivo = Math.max(0.0f, Math.min(1.0f, valor));
        dt = Math.max(0.0f, Math.min(dt, 0.1f));
        if (Float.isNaN(suavizado)) {
            suavizado = objetivo;
        } else {
            // Suavizado exponencial: el golpe y la regeneración se deslizan entre frames.
            float paso = objetivo - suavizado;
            suavizado += paso * Math.min(1.0f, 6.0f * dt);
            if (Math.abs(objetivo - suavizado) < 0.004f) {
                suavizado = objetivo;
            }
        }

        int frame = Math.round(suavizado * FRAMES);
        if (frame == ultimoEstado) {
            return;
        }

        UICommandBuilder commandBuilder = new UICommandBuilder();
        commandBuilder.set(String.format("#F%02d.Visible", ultimoEstado), false);
        commandBuilder.set(String.format("#F%02d.Visible", frame), true);
        update(false, commandBuilder);
        ultimoEstado = frame;
    }
}