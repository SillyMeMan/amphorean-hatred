package net.vinh.hatred.impl;

import net.vinh.hatred.api.ability.Ability;
import net.vinh.hatred.api.ability.Properties;

public class ExampleAbility extends Ability {
    public ExampleAbility() {
        super(Properties.builder(500, 30, Long.MAX_VALUE).build());
    }
}
