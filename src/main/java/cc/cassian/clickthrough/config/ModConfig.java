package cc.cassian.clickthrough.config;

import folk.sisby.kaleido.api.WrappedConfig;
import folk.sisby.kaleido.lib.quiltconfig.api.annotations.DisplayName;
import folk.sisby.kaleido.lib.quiltconfig.api.values.ValueList;

public class ModConfig extends WrappedConfig {

    //General settings
    public boolean isActive = true;
    @DisplayName("Only Containers")
    public boolean onlycontainers = true;
    @DisplayName("Sneak to Dye")
    public boolean sneaktodye = false;
    public boolean displayActiveTextAsTitle = true;
    public ValueList<String> containers = ValueList.create("minecraft:ender_chest", "minecraft:vault", "minecraft:composter", "minecraft:respawn_anchor", "minecraft:jukebox", "minecraft:decorated_pot", "minecraft:chiseled_bookshelf", "minecraft:beacon", "minecraft:stonecutter", "minecraft:grindstone", "minecraft:crafting_table");



}