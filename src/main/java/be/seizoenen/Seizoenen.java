package be.seizoenen;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

@Mod(Seizoenen.ID)
public class Seizoenen {
    public static final String ID = "seizoenen";

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(ID);
    static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(ID);
    static final DeferredRegister<BlockEntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, ID);

    public static final DeferredBlock<StoveBlock> KACHEL = BLOCKS.register("kachel", () -> new StoveBlock(
            BlockBehaviour.Properties.of().strength(3.5f).requiresCorrectToolForDrops()
                    .lightLevel(s -> s.getValue(StoveBlock.LIT) ? 13 : 0)));
    public static final DeferredBlock<net.minecraft.world.level.block.Block> SCHOUW = BLOCKS.registerSimpleBlock(
            "schouw", BlockBehaviour.Properties.of().strength(2f).sound(SoundType.STONE)
                    .requiresCorrectToolForDrops());

    public static final DeferredBlock<LeafPileBlock> BLADERHOOP = BLOCKS.register("bladerhoop",
            () -> new LeafPileBlock(BlockBehaviour.Properties.of().strength(0.1f).replaceable()
                    .sound(SoundType.GRASS).noOcclusion()));

    public static final DeferredBlock<WoodStackBlock> HOUTSTAPEL = BLOCKS.register("houtstapel",
            () -> new WoodStackBlock(BlockBehaviour.Properties.of().strength(1.5f).sound(SoundType.WOOD)));
    static final DeferredItem<BlockItem> HOUTSTAPEL_ITEM = ITEMS.registerSimpleBlockItem(HOUTSTAPEL);
    public static final DeferredItem<net.minecraft.world.item.Item> DROOG_HOUT = ITEMS.registerSimpleItem("droog_hout");
    static final DeferredItem<BrushItem> BORSTEL = ITEMS.register("schouwborstel",
            () -> new BrushItem(new net.minecraft.world.item.Item.Properties().durability(16)));
    public static final Supplier<BlockEntityType<WoodStackBlockEntity>> HOUTSTAPEL_BE = ENTITIES.register("houtstapel",
            () -> BlockEntityType.Builder.of(WoodStackBlockEntity::new, HOUTSTAPEL.get()).build(null));

    public static final DeferredBlock<LighthouseBlock> VUURTORENLAMP = BLOCKS.register("vuurtorenlamp",
            () -> new LighthouseBlock(BlockBehaviour.Properties.of().strength(1f).sound(SoundType.GLASS)
                    .lightLevel(s -> 15)));
    static final DeferredItem<BlockItem> VUURTORENLAMP_ITEM = ITEMS.registerSimpleBlockItem(VUURTORENLAMP);
    public static final Supplier<BlockEntityType<LighthouseBlockEntity>> VUURTOREN_BE = ENTITIES.register("vuurtorenlamp",
            () -> BlockEntityType.Builder.of(LighthouseBlockEntity::new, VUURTORENLAMP.get()).build(null));

    static final DeferredItem<BlockItem> KACHEL_ITEM = ITEMS.registerSimpleBlockItem(KACHEL);
    static final DeferredItem<BlockItem> SCHOUW_ITEM = ITEMS.registerSimpleBlockItem(SCHOUW);

    public static final Supplier<BlockEntityType<StoveBlockEntity>> KACHEL_BE = ENTITIES.register("kachel",
            () -> BlockEntityType.Builder.of(StoveBlockEntity::new, KACHEL.get()).build(null));

    public Seizoenen(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        modBus.addListener((BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                e.accept(KACHEL_ITEM.get());
                e.accept(SCHOUW_ITEM.get());
                e.accept(HOUTSTAPEL_ITEM.get());
                e.accept(DROOG_HOUT.get());
                e.accept(BORSTEL.get());
                e.accept(VUURTORENLAMP_ITEM.get());
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> Climate.tickPlayer(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> Piles.tick(e.getLevel()));
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> Weather.tick(e.getLevel()));
        NeoForge.EVENT_BUS.addListener((LevelTickEvent.Post e) -> Sea.tick(e.getLevel()));
        if (FMLEnvironment.dist == Dist.CLIENT) ClientColors.init(modBus);
    }
}
