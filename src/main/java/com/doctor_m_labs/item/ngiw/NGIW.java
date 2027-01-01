package com.doctor_m_labs.item.ngiw;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public abstract class NGIW extends Item implements SwitchableItem {
    public static final String NGIW_TAG = "NGIW";
    public static final String ENERGY_KEY = "energy";
    public static final String MAX_ENERGY_BASE_KEY = "max_energy_base";
    public static final String CORE_ACTIVE_KEY = "core_active";
    public static final String CORE_COOLDOWN_KEY = "core_cooldown";
    public static final String CORE_MAX_COOLDOWN_KEY = "core_max_cooldown";
    public static final String SKILL_COOLDOWN_KEY = "skill_cooldown";
    public static final String MODULES_KEY = "modules";
    public static final String KIT_MODULE_KEY = "kit";
    public static final String SPECIAL_MODULE_KEY = "special";
    public static final String REGULAR_MODULES_KEY = "regular";

    public static final int BASE_ENERGY_REGEN = 4;
    public static final int CORE_ENERGY_COST = 20;
    public static final int BLOCK_ENERGY_COST = 80;
    public static final int DEFAULT_CORE_COOLDOWN_SEC = 240;

    public static final float NGIWH_SKILL_DAMAGE = 120f;
    public static final double NGIWH_SKILL_RADIUS = 6.0;
    public static final int NGIWH_SKILL_COST = 2000;
    public static final int NGIWH_SKILL_COOLDOWN = 15 * 20;

    public static final double NGIWA_SKILL_RADIUS = 8.0;
    public static final float NGIWA_SKILL_DAMAGE = 12f;
    public static final int NGIWA_SKILL_COST = 400;
    public static final int NGIWA_SKILL_COOLDOWN = 20 * 20;

    public static final double NGIWL_SKILL_DASH = 6.0;
    public static final int NGIWL_SKILL_COST = 200;
    public static final int NGIWL_SKILL_COOLDOWN = 1 * 20;

    private static final Identifier CORE_DAMAGE_ID =
            Identifier.fromNamespaceAndPath("doctor_m", "core_damage");
    private static final Identifier CORE_SPEED_ID =
            Identifier.fromNamespaceAndPath("doctor_m", "core_speed");
    private static final Identifier ATCL_DAMAGE_ID =
            Identifier.fromNamespaceAndPath("doctor_m", "atcl_damage");
    private static final Identifier ATCL_SPEED_ID =
            Identifier.fromNamespaceAndPath("doctor_m", "atcl_speed");

    protected final String variantId;
    protected final float baseDamage;
    protected final float baseAttackSpeed;
    protected final int maxEnergy;
    protected final float blockDamageReduction;
    protected final String descriptionKey;

    public NGIW(Properties properties, String variantId, float baseDamage, float baseAttackSpeed,
                int maxEnergy, float blockDamageReduction, String descriptionKey) {
        super(properties
                .stacksTo(1)
                .attributes(buildModifiers(baseDamage, baseAttackSpeed)));
        this.variantId = variantId;
        this.baseDamage = baseDamage;
        this.baseAttackSpeed = baseAttackSpeed;
        this.maxEnergy = maxEnergy;
        this.blockDamageReduction = blockDamageReduction;
        this.descriptionKey = descriptionKey;
    }

    protected static ItemStack createSwitchedStack(ItemStack from, Item target) {
        if (target == null) return ItemStack.EMPTY;
        if (from.getItem() == target) return from;

        ItemStack newStack = new ItemStack(target);
        CustomData data = from.get(DataComponents.CUSTOM_DATA);
        if (data != null) {
            newStack.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copyTag()));
        }
        return newStack;
    }

    // ========== 属性修饰符构建 ==========

    private static ItemAttributeModifiers buildModifiers(float baseDamage, float baseAttackSpeed) {
        return ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(
                                Item.BASE_ATTACK_DAMAGE_ID,
                                baseDamage - 1.0f,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .add(Attributes.ATTACK_SPEED,
                        new AttributeModifier(
                                Item.BASE_ATTACK_SPEED_ID,
                                baseAttackSpeed - 4.0f,
                                AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build();
    }

    // ========== CUSTOM_DATA 读写 ==========

    private CompoundTag getRootTag(ItemStack stack) {
        CustomData custom = stack.get(DataComponents.CUSTOM_DATA);
        return custom != null ? custom.copyTag() : new CompoundTag();
    }

    private void writeRootTag(ItemStack stack, CompoundTag root) {
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
    }

    public CompoundTag getOrCreateNGIWNbt(ItemStack stack) {
        CompoundTag root = getRootTag(stack);
        if (!root.contains(NGIW_TAG)) {
            root.put(NGIW_TAG, createDefaultNbt());
            writeRootTag(stack, root);
        }
        return root.getCompoundOrEmpty(NGIW_TAG);
    }

    private void updateNGIWNbt(ItemStack stack, Consumer<CompoundTag> mutator) {
        CompoundTag root = getRootTag(stack);
        CompoundTag ngiw = root.contains(NGIW_TAG)
                ? root.getCompoundOrEmpty(NGIW_TAG)
                : createDefaultNbt();
        mutator.accept(ngiw);
        root.put(NGIW_TAG, ngiw);
        writeRootTag(stack, root);
    }

    private CompoundTag createDefaultNbt() {
        CompoundTag nbt = new CompoundTag();
        nbt.putInt(ENERGY_KEY, maxEnergy);
        nbt.putInt(MAX_ENERGY_BASE_KEY, maxEnergy);
        nbt.putBoolean(CORE_ACTIVE_KEY, false);
        nbt.putInt(CORE_COOLDOWN_KEY, 0);
        nbt.putInt(CORE_MAX_COOLDOWN_KEY, DEFAULT_CORE_COOLDOWN_SEC * 20);
        nbt.putInt(SKILL_COOLDOWN_KEY, 0);

        CompoundTag modules = new CompoundTag();
        modules.putString(KIT_MODULE_KEY, "");
        modules.putString(SPECIAL_MODULE_KEY, "");
        modules.put(REGULAR_MODULES_KEY, new ListTag());
        nbt.put(MODULES_KEY, modules);
        return nbt;
    }

    // ========== 基础 getter/setter ==========

    public int getEnergy(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getIntOr(ENERGY_KEY, 0);
    }

    public void setEnergy(ItemStack stack, int value) {
        updateNGIWNbt(stack, ngiw -> ngiw.putInt(ENERGY_KEY,
                Math.min(Math.max(value, 0), ngiw.getIntOr(MAX_ENERGY_BASE_KEY, 0))));
    }

    public void addEnergy(ItemStack stack, int amount) {
        setEnergy(stack, getEnergy(stack) + amount);
    }

    public int getMaxEnergy(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getIntOr(MAX_ENERGY_BASE_KEY, 0);
    }

    public float getEnergyCostPerDamage() {
        return 30.0f;
    }

    public boolean isCoreActive(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getBooleanOr(CORE_ACTIVE_KEY, false);
    }

    public void setCoreActive(ItemStack stack, boolean active) {
        updateNGIWNbt(stack, ngiw -> ngiw.putBoolean(CORE_ACTIVE_KEY, active));
    }

    public int getCoreCooldown(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getIntOr(CORE_COOLDOWN_KEY, 0);
    }

    public void setCoreCooldown(ItemStack stack, int ticks) {
        updateNGIWNbt(stack, ngiw -> ngiw.putInt(CORE_COOLDOWN_KEY, Math.max(ticks, 0)));
    }

    public int getMaxCoreCooldownTicks(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getIntOr(CORE_MAX_COOLDOWN_KEY, 0);
    }

    public int getCurrentCoreCooldown(ItemStack stack) {
        String specialModule = getOrCreateNGIWNbt(stack)
                .getStringOr("atcl_special_module", "");
        if (specialModule.equals("doctor_m_labs:atcl_cooling_module")) {
            return 600;
        }
        return getMaxCoreCooldownTicks(stack);
    }

    public int getSkillCooldown(ItemStack stack) {
        return getOrCreateNGIWNbt(stack).getIntOr(SKILL_COOLDOWN_KEY, 0);
    }

    public void setSkillCooldown(ItemStack stack, int ticks) {
        updateNGIWNbt(stack, ngiw -> ngiw.putInt(SKILL_COOLDOWN_KEY, Math.max(ticks, 0)));
    }

    public float getBlockDamageReduction() {
        return this.blockDamageReduction;
    }

    // ========== 运行时属性修饰符 ==========

    public void applyCoreAttributes(ServerPlayer player) {
        AttributeInstance damageAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damageAttr != null && damageAttr.getModifier(CORE_DAMAGE_ID) == null) {
            damageAttr.addPermanentModifier(new AttributeModifier(
                    CORE_DAMAGE_ID, 6.0, AttributeModifier.Operation.ADD_VALUE
            ));
        }
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null && speedAttr.getModifier(CORE_SPEED_ID) == null) {
            speedAttr.addPermanentModifier(new AttributeModifier(
                    CORE_SPEED_ID, 0.4, AttributeModifier.Operation.ADD_MULTIPLIED_BASE
            ));
        }
    }

    public void removeCoreAttributes(ServerPlayer player) {
        AttributeInstance damageAttr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (damageAttr != null) damageAttr.removeModifier(CORE_DAMAGE_ID);
        AttributeInstance speedAttr = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speedAttr != null) speedAttr.removeModifier(CORE_SPEED_ID);
    }

    public void applyAtclDamageAttribute(ServerPlayer player, int extraDamage) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) return;
        AttributeModifier mod = attr.getModifier(ATCL_DAMAGE_ID);
        if (extraDamage > 0) {
            if (mod == null || Math.abs(mod.amount() - extraDamage) > 0.001) {
                if (mod != null) attr.removeModifier(ATCL_DAMAGE_ID);
                attr.addPermanentModifier(new AttributeModifier(
                        ATCL_DAMAGE_ID, extraDamage, AttributeModifier.Operation.ADD_VALUE
                ));
            }
        } else if (mod != null) {
            attr.removeModifier(ATCL_DAMAGE_ID);
        }
    }

    public void removeAtclDamageAttribute(ServerPlayer player) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr != null) attr.removeModifier(ATCL_DAMAGE_ID);
    }

    public void applyAtclAttackSpeedAttribute(ServerPlayer player, double extraSpeed) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attr == null) return;
        AttributeModifier mod = attr.getModifier(ATCL_SPEED_ID);
        if (extraSpeed > 0) {
            if (mod == null || Math.abs(mod.amount() - extraSpeed) > 0.001) {
                if (mod != null) attr.removeModifier(ATCL_SPEED_ID);
                attr.addPermanentModifier(new AttributeModifier(
                        ATCL_SPEED_ID, extraSpeed, AttributeModifier.Operation.ADD_VALUE
                ));
            }
        } else if (mod != null) {
            attr.removeModifier(ATCL_SPEED_ID);
        }
    }

    public void removeAtclAttackSpeedAttribute(ServerPlayer player) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_SPEED);
        if (attr != null) attr.removeModifier(ATCL_SPEED_ID);
    }

    // ========== 技能、核心与切换 ==========

    public void onSkillPressed(ServerPlayer player, ItemStack stack) {
    }

    public ItemStack getSwitchedItem(ServerPlayer player, ItemStack currentStack, int sector) {
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack onSwitchI(ServerPlayer player, ItemStack stack) {
        return null;
    }

    @Override
    public ItemStack onSwitchU(ServerPlayer player, ItemStack stack) {
        return null;
    }

    public void onCorePressed(ServerPlayer player, ItemStack stack) {
        if (getCoreCooldown(stack) > 0) return;
        if (isCoreActive(stack)) {
            setCoreActive(stack, false);
            setCoreCooldown(stack, getCurrentCoreCooldown(stack));
            removeCoreAttributes(player);
        } else {
            int minEnergy = CORE_ENERGY_COST * 40;
            if (getEnergy(stack) < minEnergy) {
                player.sendSystemMessage(
                        Component.translatable("message.doctor_m.ngiw.core_low_energy")
                                .withStyle(ChatFormatting.RED),
                        true);
                return;
            }
            setCoreActive(stack, true);
            applyCoreAttributes(player);
        }
    }

    // ========== inventoryTick ==========

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        if (!(entity instanceof ServerPlayer player)) return;

        boolean isMainHand = slot == EquipmentSlot.MAINHAND;
        boolean isOffHand = slot == EquipmentSlot.OFFHAND;
        if (!isMainHand && !isOffHand) {
            if (isCoreActive(stack)) {
                setCoreActive(stack, false);
                setCoreCooldown(stack, getCurrentCoreCooldown(stack));
                removeCoreAttributes(player);
            }
            removeAtclDamageAttribute(player);
            removeAtclAttackSpeedAttribute(player);
            return;
        }
        if (player.containerMenu instanceof com.doctor_m_labs.menu.ATCLModificationSystemMenu) {
            player.containerMenu.broadcastChanges();
        }

        boolean isBlocking = player.isShiftKeyDown() &&
                (player.getMainHandItem() == stack || player.getOffhandItem() == stack);

        updateActionBar(player, stack, isBlocking);

        int atclDamage = getOrCreateNGIWNbt(stack).getIntOr("atcl_extra_damage", 0);
        double atclSpeed = getOrCreateNGIWNbt(stack).getDoubleOr("atcl_extra_speed", 0.0);

        if (isMainHand) {
            applyAtclDamageAttribute(player, atclDamage);
            applyAtclAttackSpeedAttribute(player, atclSpeed);
        } else if (isOffHand) {
            removeAtclDamageAttribute(player);
            removeAtclAttackSpeedAttribute(player);
        }

        if (isCoreActive(stack)) {
            spawnCoreParticles(player);
        }

        if (level.getGameTime() % 20 != 0L) return;

        int skillCd = getSkillCooldown(stack);
        if (skillCd > 0) setSkillCooldown(stack, Math.max(skillCd - 20, 0));
        int coreCd = getCoreCooldown(stack);
        if (coreCd > 0) setCoreCooldown(stack, Math.max(coreCd - 20, 0));

        if (!isCoreActive(stack) && !isBlocking) {
            int extraRegen = getOrCreateNGIWNbt(stack).getIntOr("atcl_extra_regen", 0);
            addEnergy(stack, (BASE_ENERGY_REGEN + extraRegen) * 20);
        }

        if (isMainHand && isCoreActive(stack)) {
            int cost = CORE_ENERGY_COST * 20;
            if (getEnergy(stack) < cost) {
                setCoreActive(stack, false);
                setCoreCooldown(stack, getCurrentCoreCooldown(stack));
                removeCoreAttributes(player);
            } else {
                addEnergy(stack, -cost);
                applyCoreAttributes(player);
            }
        } else if (isMainHand && !isCoreActive(stack)) {
            removeCoreAttributes(player);
        }

        if (!level.isClientSide() && player.containerMenu instanceof com.doctor_m_labs.menu.ATCLModificationSystemMenu) {
            player.containerMenu.broadcastChanges();
        }
    }

    private void updateActionBar(ServerPlayer player, ItemStack stack, boolean isBlocking) {
        int energy = getEnergy(stack);
        int maxE = getMaxEnergy(stack);
        int coreCd = getCoreCooldown(stack);
        int skillCd = getSkillCooldown(stack);

        int filled = Math.min(Math.max((int) ((energy / (float) maxE) * 20), 0), 20);
        StringBuilder barBuilder = new StringBuilder("§a");
        for (int i = 0; i < filled; i++) barBuilder.append("█");
        barBuilder.append("§7");
        for (int i = 0; i < 20 - filled; i++) barBuilder.append("░");
        String bar = barBuilder.toString();

        Component coreText;
        if (isCoreActive(stack)) {
            coreText = Component.translatable("message.doctor_m.ngiw.core.active");
        } else if (coreCd > 0) {
            coreText = Component.translatable("message.doctor_m.ngiw.core.cooldown", coreCd / 20);
        } else {
            coreText = Component.translatable("message.doctor_m.ngiw.core.ready");
        }

        Component skillText;
        if (skillCd > 0) {
            skillText = Component.translatable("message.doctor_m.ngiw.skill.cooldown", skillCd / 20);
        } else {
            skillText = Component.translatable("message.doctor_m.ngiw.skill.ready");
        }

        Component blockText = isBlocking
                ? Component.translatable("message.doctor_m.ngiw.blocking")
                : Component.literal("");

        Component message = Component.literal("")
                .append(Component.translatable("message.doctor_m.ngiw.prefix"))
                .append(Component.literal(variantId + " "))
                .append(Component.literal(bar + " "))
                .append(Component.translatable("message.doctor_m.ngiw.energy_format", energy, maxE))
                .append(Component.literal("  "))
                .append(coreText)
                .append(Component.literal("  "))
                .append(skillText)
                .append(blockText);

        player.sendSystemMessage(message, true);
    }

    private void spawnCoreParticles(ServerPlayer player) {
        ServerLevel world = player.level();
        world.sendParticles(
                net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME,
                player.getX(), player.getY() + 0.1, player.getZ(),
                2, 0.3, 0.0, 0.3, 0.01
        );
        if (player.tickCount % 5 == 0) {
            world.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.END_ROD,
                    player.getX(), player.getY() + 1.5, player.getZ(),
                    1, 0.2, 0.2, 0.2, 0.01
            );
        }
    }

    // ========== Tooltip ==========

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.title", variantId));
        tooltip.accept(Component.literal(""));
        tooltip.accept(Component.translatable(descriptionKey).withStyle(ChatFormatting.GRAY));
        tooltip.accept(Component.literal(""));
        tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.damage", (int) baseDamage));
        tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.attack_speed", baseAttackSpeed));
        tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.max_energy", maxEnergy));
        tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.block_reduction",
                (int) (blockDamageReduction * 100)));

        CompoundTag modules = getOrCreateNGIWNbt(stack).getCompoundOrEmpty(MODULES_KEY);
        String kit = modules.getStringOr(KIT_MODULE_KEY, "");
        if (!kit.isEmpty()) tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.kit", kit));
        String special = modules.getStringOr(SPECIAL_MODULE_KEY, "");
        if (!special.isEmpty()) tooltip.accept(Component.translatable("tooltip.doctor_m.ngiw.special", special));

        tooltip.accept(Component.translatable(
                "message.doctor_m.ngiw." + variantId.toLowerCase().replace("-", "_") + "_detail"));

        tooltip.accept(Component.translatable("message.doctor_m.tip.not_done"));
    }

    // ========== 模块读写 ==========

    public String getKitModule(ItemStack stack) {
        return getOrCreateNGIWNbt(stack)
                .getCompoundOrEmpty(MODULES_KEY)
                .getStringOr(KIT_MODULE_KEY, "");
    }

    public void setKitModule(ItemStack stack, String id) {
        updateNGIWNbt(stack, ngiw -> {
            CompoundTag modules = ngiw.getCompoundOrEmpty(MODULES_KEY);
            modules.putString(KIT_MODULE_KEY, id);
            ngiw.put(MODULES_KEY, modules);
        });
    }

    public String getSpecialModule(ItemStack stack) {
        return getOrCreateNGIWNbt(stack)
                .getCompoundOrEmpty(MODULES_KEY)
                .getStringOr(SPECIAL_MODULE_KEY, "");
    }

    public void setSpecialModule(ItemStack stack, String id) {
        updateNGIWNbt(stack, ngiw -> {
            CompoundTag modules = ngiw.getCompoundOrEmpty(MODULES_KEY);
            modules.putString(SPECIAL_MODULE_KEY, id);
            ngiw.put(MODULES_KEY, modules);
        });
    }

    public List<String> getRegularModules(ItemStack stack) {
        ListTag list = getOrCreateNGIWNbt(stack)
                .getCompoundOrEmpty(MODULES_KEY)
                .getListOrEmpty(REGULAR_MODULES_KEY);
        List<String> result = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            result.add(list.getString(i).orElse(""));
        }
        return result;
    }

    public boolean addRegularModule(ItemStack stack, String id) {
        CompoundTag root = getRootTag(stack);
        CompoundTag ngiw = root.contains(NGIW_TAG)
                ? root.getCompoundOrEmpty(NGIW_TAG)
                : createDefaultNbt();
        CompoundTag modules = ngiw.getCompoundOrEmpty(MODULES_KEY);
        ListTag list = modules.getListOrEmpty(REGULAR_MODULES_KEY);
        if (list.size() >= 4) return false;
        ListTag newList = new ListTag();
        for (int i = 0; i < list.size(); i++) {
            newList.add(StringTag.valueOf(list.getString(i).orElse("")));
        }
        newList.add(StringTag.valueOf(id));
        modules.put(REGULAR_MODULES_KEY, newList);
        ngiw.put(MODULES_KEY, modules);
        root.put(NGIW_TAG, ngiw);
        writeRootTag(stack, root);
        return true;
    }

    public float getBaseDamage() {
        return baseDamage;
    }

    public float getBaseAttackSpeed() {
        return baseAttackSpeed;
    }

    // ========== 击杀事件 ==========

    public void writeNGIWNbt(ItemStack stack, CompoundTag ngiw) {
        CompoundTag root = getRootTag(stack);
        root.put(NGIW_TAG, ngiw);
        writeRootTag(stack, root);
    }

    public static void registerKillEvents() {
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.AFTER_DEATH.register(
                (entity, damageSource) -> {
                    if (damageSource.getEntity() instanceof ServerPlayer player) {
                        ItemStack stack = player.getMainHandItem();
                        if (stack.getItem() instanceof NGIW ngiw) {
                            String specialModule = ngiw.getOrCreateNGIWNbt(stack)
                                    .getStringOr("atcl_special_module", "");

                            if (specialModule.equals("doctor_m_labs:atcl_high_land_module")
                                    && ngiw.isCoreActive(stack)) {
                                ngiw.addEnergy(stack, 80);
                                player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                                        net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_CHIME,
                                        net.minecraft.sounds.SoundSource.PLAYERS, 1.0f, 1.5f);
                                player.level().addParticle(
                                        net.minecraft.core.particles.ParticleTypes.ENCHANT,
                                        entity.getX(), entity.getY() + 1.0, entity.getZ(),
                                        0.0, 0.5, 0.0);
                            }
                        }
                    }
                });
    }
}