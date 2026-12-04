package dev.suprimir.escudoarmadura.configuracion;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.codec.codecs.map.MapCodec;

import java.util.HashMap;
import java.util.Map;

public class ConfiguracionEscudo {

    public static final BuilderCodec<ConfiguracionEscudo> CODEC =
            BuilderCodec.builder(
                            ConfiguracionEscudo.class,
                            ConfiguracionEscudo::new
                    )

                    .append(
                            new KeyedCodec<>(
                                    "EscudoPorArmadura",
                                    new MapCodec<>(Codec.FLOAT, HashMap::new, false)
                            ),
                            (config, valor) -> config.escudoPorArmadura = valor,
                            config -> config.escudoPorArmadura
                    )
                    .add()

                    .append(
                            new KeyedCodec<>(
                                    "DemoraRegeneracionSegundos",
                                    Codec.FLOAT
                            ),
                            (config, valor) -> config.demoraRegeneracionSegundos = valor,
                            config -> config.demoraRegeneracionSegundos
                    )
                    .add()

                    .append(
                            new KeyedCodec<>(
                                    "RegeneracionPorSegundo",
                                    Codec.FLOAT
                            ),
                            (config, valor) -> config.regeneracionPorSegundo = valor,
                            config -> config.regeneracionPorSegundo
                    )
                    .add()

                    .append(
                            new KeyedCodec<>(
                                    "UsarNivelComoRespaldo",
                                    Codec.BOOLEAN
                            ),
                            (config, valor) -> config.usarNivelComoRespaldo = valor,
                            config -> config.usarNivelComoRespaldo
                    )
                    .add()

                    .append(
                            new KeyedCodec<>(
                                    "FraccionMaximaDeVida",
                                    Codec.FLOAT
                            ),
                            (config, valor) -> config.fraccionMaximaDeVida = valor,
                            config -> config.fraccionMaximaDeVida
                    )
                    .add()

                    .build();

    private Map<String, Float> escudoPorArmadura;

    private float fraccionMaximaDeVida = 0.30f;

    private float demoraRegeneracionSegundos;

    private float regeneracionPorSegundo;

    private boolean usarNivelComoRespaldo;

    public ConfiguracionEscudo() {

        escudoPorArmadura = new HashMap<>();

        escudoPorArmadura.put("Armor_Cobalt_Head", 35.0f);
        escudoPorArmadura.put("Armor_Adamantite_Chest", 40.0f);
        escudoPorArmadura.put("Armor_Cloth_Wool_Hands", 10.0f);
        escudoPorArmadura.put("Armor_Iron_Legs", 20.0f);

        demoraRegeneracionSegundos = 5.0f;

        regeneracionPorSegundo = 10.0f;

        usarNivelComoRespaldo = true;
    }

    public Map<String, Float> getEscudoPorArmadura() {
        return escudoPorArmadura;
    }

    public float getDemoraRegeneracionSegundos() {
        return demoraRegeneracionSegundos;
    }

    public float getRegeneracionPorSegundo() {
        return regeneracionPorSegundo;
    }

    public float getFraccionMaximaDeVida() {
        return fraccionMaximaDeVida > 0.0f ? fraccionMaximaDeVida : 0.30f;
    }

    public boolean isUsarNivelComoRespaldo() {
        return usarNivelComoRespaldo;
    }

    public float obtenerEscudoParaArmadura(
            String itemId,
            float itemLevel
    ) {
        if (itemId == null || itemId.isBlank()) {
            return usarNivelComoRespaldo
                    ? Math.max(0.0f, itemLevel)
                    : 0.0f;
        }

        Float valorConfigurado = escudoPorArmadura == null
                ? null
                : escudoPorArmadura.get(itemId.trim());

        if (valorConfigurado != null) {
            return Math.max(0.0f, valorConfigurado);
        }

        if (usarNivelComoRespaldo) {
            return Math.max(0.0f, itemLevel);
        }

        return 0.0f;
    }
}