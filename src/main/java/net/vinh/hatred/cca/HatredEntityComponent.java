package net.vinh.hatred.cca;

import net.minecraft.storage.ReadView;
import net.minecraft.storage.WriteView;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import net.vinh.hatred.internal.ability.CooldownEntry;
import net.vinh.hatred.internal.scheduler.EntityScheduler;

import java.util.HashMap;
import java.util.Map;

public class HatredEntityComponent implements AutoSyncedComponent {
    private final Entity entity;

    private EntityScheduler scheduler;
    private final Map<Identifier, CooldownEntry> cooldowns = new HashMap<>();

    public boolean isUsingAbility = false;
    public boolean noStun = false;

    public HatredEntityComponent(Entity entity) {
        this.entity = entity;
    }

    public EntityScheduler getScheduler() {
        if(scheduler == null) {
            this.scheduler = new EntityScheduler();
        }

        return scheduler;
    }

    public Map<Identifier, CooldownEntry> getCooldowns() {
        return cooldowns;
    }

    @Override
    public void readData(ReadView readView) {
        cooldowns.clear();

        ReadView cooldownView = readView.getReadView("cooldowns");

        for (String key : cooldownView.keys()) {
            Identifier id = Identifier.tryParse(key);

            if (id == null) {
                continue;
            }

            ReadView sub = cooldownView.getReadView(key);
            cooldowns.put(id, new CooldownEntry(sub.getLong("ready", 0L)));
        }
    }

    @Override
    public void writeData(WriteView writeView) {
        WriteView cooldownView = writeView.get("cooldowns");

        for (var entry : cooldowns.entrySet()) {
            WriteView sub = cooldownView.get(entry.getKey().toString());
            sub.putLong("ready", entry.getValue().readyTick);
        }
    }
}
