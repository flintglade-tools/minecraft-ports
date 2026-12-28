package trimsexpanded;

import java.util.Map;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Everything else is data. An item only works as a trim material if it says which one it is, and that takes code. */
public class TrimsExpanded implements ModInitializer {
    public static final Map<Item, String> MATERIALS = Map.ofEntries(
            Map.entry(Items.POISONOUS_POTATO, "amberpotato"), Map.entry(Items.ARMADILLO_SCUTE, "armadillo"), Map.entry(Items.BREEZE_ROD, "breeze"),
            Map.entry(Items.POPPED_CHORUS_FRUIT, "chorus"), Map.entry(Items.COAL, "coal"), Map.entry(Items.DRAGON_BREATH, "dragon"),
            Map.entry(Items.ECHO_SHARD, "echo"), Map.entry(Items.ENDER_PEARL, "ender"), Map.entry(Items.FIRE_CHARGE, "flame"),
            Map.entry(Items.GLOWSTONE_DUST, "glowstone"), Map.entry(Items.LEATHER, "leather"), Map.entry(Items.NETHER_BRICK, "netherbrick"),
            Map.entry(Items.PRISMARINE_SHARD, "prismarine"), Map.entry(Items.RABBIT_HIDE, "rabbit"), Map.entry(Items.ENCHANTED_GOLDEN_APPLE, "rainbow"),
            Map.entry(Items.SLIME_BALL, "slime"));

    @Override
    public void onInitialize() {
        // A client on a server without the mod doesn't have these materials, so a missing one is skipped
        DefaultItemComponentEvents.MODIFY.register(items -> MATERIALS.forEach((item, name) -> items.modify(i -> i == item, (components, registries, i) ->
                registries.lookup(Registries.TRIM_MATERIAL).flatMap(r -> r.get(ResourceKey.create(Registries.TRIM_MATERIAL, Identifier.fromNamespaceAndPath("trimsexpanded", name))))
                        .ifPresent(material -> components.set(DataComponents.PROVIDES_TRIM_MATERIAL, material)))));
    }
}
