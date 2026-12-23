package net.vinh.hatred.cca;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.world.World;
import net.vinh.hatred.internal.scheduler.WorldScheduler;

public class HatredWorldComponent implements AutoSyncedComponent {
    private final World world;

    private WorldScheduler scheduler;

    public HatredWorldComponent(World world) {
        this.world = world;
    }

    public WorldScheduler getScheduler() {
        if(scheduler == null) {
            this.scheduler = new WorldScheduler();
        }

        return scheduler;
    }

    @Override
    public void readData(ReadView readView) {

    }

    @Override
    public void writeData(WriteView writeView) {

    }
}
