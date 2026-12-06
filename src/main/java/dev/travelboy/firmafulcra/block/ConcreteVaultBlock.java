package dev.travelboy.firmafulcra.block;

import net.minecraft.world.level.block.Block;

import dev.travelboy.firmafulcra.kind.Kind;
import dev.travelboy.firmafulcra.kind.KindPart;

/**
 * Cured Roman concrete (opus caementicium). Made only by pouring concrete into formwork and letting it cure;
 * it needs no posts and is listed in TFC's support data with the widest reach of any single block.
 */
public class ConcreteVaultBlock extends Block implements KindPart {
    public ConcreteVaultBlock(Properties properties) {
        super(properties);
    }

    @Override
    public Kind kind() {
        return Kind.ROMAN_CONCRETE;
    }
}
