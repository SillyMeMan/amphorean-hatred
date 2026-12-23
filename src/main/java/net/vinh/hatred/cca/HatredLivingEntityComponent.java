package net.vinh.hatred.cca;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.LivingEntity;

public class HatredLivingEntityComponent implements AutoSyncedComponent {
    private final LivingEntity entity;

    public boolean movementFrozen = false;
    public boolean rotationLocked = false;

    public boolean isInvulnerable = false;
    public boolean isPureInvulnerable = false;

    public HatredLivingEntityComponent(LivingEntity entity) {
        this.entity = entity;
    }

    @Override
    public void readData(ReadView readView) {
        movementFrozen = readView.getBoolean("movement_frozen", false);
        rotationLocked = readView.getBoolean("rotation_locked", false);

        isInvulnerable = readView.getBoolean("is_invulnerable", false);
        isPureInvulnerable = readView.getBoolean("is_pure_invulnerable", false);
    }

    @Override
    public void writeData(WriteView writeView) {
        writeView.putBoolean("movement_frozen", movementFrozen);
        writeView.putBoolean("rotation_locked", rotationLocked);

        writeView.putBoolean("is_invulnerable", isInvulnerable);
        writeView.putBoolean("is_pure_invulnerable", isPureInvulnerable);
    }
}
