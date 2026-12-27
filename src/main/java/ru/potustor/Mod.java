package ru.potustor;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;

public class Mod implements ModInitializer {
    public static Item PHONE;
    private static int ticks;

    @Override
    public void onInitialize() {
        RegistryKey<Item> key = RegistryKey.of(RegistryKeys.ITEM, Identifier.of("potustor", "phone"));
        PHONE = Registry.register(Registries.ITEM, key, new PhoneItem(new Item.Settings().registryKey(key).maxCount(1)));
        ItemGroupEvents.modifyEntriesEvent(ItemGroups.TOOLS).register(e -> e.add(PHONE));

        PayloadTypeRegistry.playC2S().register(Action.ID, Action.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(Action.ID, (payload, context) -> handle(context.player(), payload.id()));

        // ночью иногда происходит странное
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (++ticks % 2400 != 0) return;
            for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
                ServerWorld w = p.getServerWorld();
                if (!w.isNight() || w.random.nextInt(3) != 0) continue;
                scare(p);
                say(p, "§8Неизвестный номер: §7я стою у тебя за спиной...");
            }
        });
    }

    private static void say(ServerPlayerEntity p, String s) {
        p.sendMessage(Text.literal(s), false);
    }

    private static void scare(ServerPlayerEntity p) {
        p.getServerWorld().playSound(null, p.getBlockPos(), SoundEvents.AMBIENT_CAVE.value(), SoundCategory.AMBIENT, 1f, 0.7f);
        p.addStatusEffect(new StatusEffectInstance(StatusEffects.DARKNESS, 160));
    }

    private static void spawn(ServerPlayerEntity p, EntityType<? extends MobEntity> type, String name) {
        BlockPos pos = p.getBlockPos().offset(p.getHorizontalFacing().getOpposite(), 4);
        MobEntity mob = type.spawn(p.getServerWorld(), pos, SpawnReason.EVENT);
        if (mob != null) mob.setCustomName(Text.literal(name));
    }

    private static boolean pay(ServerPlayerEntity p, int price) {
        var inv = p.getInventory();
        if (inv.count(Items.EMERALD) < price) {
            say(p, "§cДаркнет: нужно изумрудов: " + price);
            return false;
        }
        for (int i = 0; i < inv.size() && price > 0; i++) {
            ItemStack s = inv.getStack(i);
            if (!s.isOf(Items.EMERALD)) continue;
            int take = Math.min(price, s.getCount());
            s.decrement(take);
            price -= take;
        }
        return true;
    }

    private static void handle(ServerPlayerEntity p, int id) {
        if (!p.getInventory().contains(new ItemStack(PHONE))) return;
        switch (id) {
            case 0 -> { // вызов духа
                scare(p);
                spawn(p, EntityType.VEX, "Призрак");
                say(p, "§5Дух пришёл на зов...");
            }
            case 1 -> { // 3 часа ночи
                p.getServerWorld().setTimeOfDay(21000);
                scare(p);
                spawn(p, EntityType.ZOMBIE, "Тень");
                say(p, "§4На часах 3:00. Ты не один.");
            }
            case 2 -> { // легенда
                String[] legends = {
                    "Говорят, в пещерах кто-то повторяет твои шаги.",
                    "Если в 3:00 обернуться, увидишь высокого человека.",
                    "В заброшенной шахте до сих пор горит чей-то факел."};
                say(p, "§7Легенда: " + legends[p.getRandom().nextInt(legends.length)]);
            }
            case 3 -> { if (pay(p, 3)) p.giveItemStack(new ItemStack(Items.SOUL_LANTERN, 4)); }
            case 4 -> {
                if (pay(p, 5)) p.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 6000));
            }
            case 5 -> { // загадочная посылка
                if (!pay(p, 8)) return;
                if (p.getRandom().nextBoolean()) {
                    p.giveItemStack(new ItemStack(Items.DIAMOND, 2));
                    say(p, "§aВ посылке алмазы.");
                } else {
                    scare(p);
                    spawn(p, EntityType.ENDERMAN, "Курьер");
                    say(p, "§4Курьер решил вручить посылку лично.");
                }
            }
            default -> { }
        }
    }
}
