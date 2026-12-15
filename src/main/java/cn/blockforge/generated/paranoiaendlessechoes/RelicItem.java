package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class RelicItem extends Item implements ICurioItem {
    final RelicKind kind;
    RelicItem(RelicKind kind) {
        super(new Properties().stacksTo(1).rarity(Rarity.RARE));
        this.kind = kind;
    }
}
