package net.vinh.hatred.impl;

import cyou.rimuru.rimulib.api.CastApi;
import cyou.rimuru.rimulib.skill.SkillSet;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import net.vinh.hatred.AmphoreanHatred;
import org.jetbrains.annotations.ApiStatus;

@ApiStatus.Internal
public class TestItem extends Item {
    public TestItem(Settings settings) {
        super(settings);
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if(world.isClient()) return TypedActionResult.pass(user.getMainHandStack());

        AmphoreanHatred.LOGGER.info(SkillSet.all("the_shooting_star_demo").toString());

        return TypedActionResult.success(user.getMainHandStack());
    }
}
