package dev.suprimir.escudoarmadura.componentes;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import javax.annotation.Nullable;

public class Componentedeescudo implements Component<EntityStore> {

    private float maxShield;
    private float currentShield;
    private long lastDamageTime;

    public Componentedeescudo() {
        this(0.0f, 0.0f);
    }

    public Componentedeescudo(float maxShield, float currentShield) {
        this.maxShield = maxShield;
        this.currentShield = currentShield;
        this.lastDamageTime = 0L;
    }

    public Componentedeescudo(Componentedeescudo other) {
        this.maxShield = other.maxShield;
        this.currentShield = other.currentShield;
        this.lastDamageTime = other.lastDamageTime;
    }

    public float getMaxShield() {
        return maxShield;
    }

    public float getCurrentShield() {
        return currentShield;
    }

    public long getLastDamageTime() {
        return lastDamageTime;
    }

    public void setMaxShield(float maxShield) {
        this.maxShield = Math.max(0.0f, maxShield);
        this.currentShield = Math.min(this.currentShield, this.maxShield);
    }

    public void setCurrentShield(float currentShield) {
        this.currentShield = Math.max(
                0.0f,
                Math.min(currentShield, this.maxShield)
        );
    }

    public void setLastDamageTime(long lastDamageTime) {
        this.lastDamageTime = lastDamageTime;
    }

    @Nullable
    @Override
    public Component<EntityStore> clone() {
        return new Componentedeescudo(this);
    }
}