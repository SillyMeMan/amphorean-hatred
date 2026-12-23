package net.vinh.hatred.cca;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.player.PlayerEntity;

public class HatredPlayerComponent implements AutoSyncedComponent {
    private final PlayerEntity player;

    public boolean inventoryFrozen = false;

    public HatredPlayerComponent(PlayerEntity player) {
        this.player = player;
    }

    @Override
    public void readData(ReadView readView) {
        this.inventoryFrozen = readView.getBoolean("inventory_frozen", false);
    }

    @Override
    public void writeData(WriteView writeView) {
        writeView.putBoolean("inventory_frozen", this.inventoryFrozen);
    }
}
