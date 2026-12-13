package com.blockscepter;

import com.blockscepter.effect.ModStatusEffects;
import com.blockscepter.item.ModItems;
import com.blockscepter.tags.ModBlockTags;
import com.mojang.authlib.GameProfile;
import net.minecraft.advancements.*;
import net.minecraft.commands.functions.CommandFunction;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.ServerFunctionManager;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEventListener;
import net.minecraft.world.level.gameevent.PositionSource;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSources;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.item.component.ResolvableProfile;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;

public class Util {

    public static void registerConstants(){}

    public static final ResourceLocation USELESS_ID = ResourceLocation.withDefaultNamespace("textures/block/stone.png");
    public static final Set<Holder<MobEffect>> NEGATIVE_EFFECTS = new HashSet<>();
    static{
        NEGATIVE_EFFECTS.add(MobEffects.HARM);
        NEGATIVE_EFFECTS.add(MobEffects.POISON);
        NEGATIVE_EFFECTS.add(MobEffects.DARKNESS);
        NEGATIVE_EFFECTS.add(MobEffects.MOVEMENT_SLOWDOWN);
        NEGATIVE_EFFECTS.add(MobEffects.BLINDNESS);
        NEGATIVE_EFFECTS.add(MobEffects.CONFUSION);
        NEGATIVE_EFFECTS.add(MobEffects.HUNGER);
        NEGATIVE_EFFECTS.add(MobEffects.WEAKNESS);
        NEGATIVE_EFFECTS.add(MobEffects.WITHER);
        NEGATIVE_EFFECTS.add(MobEffects.UNLUCK);
        NEGATIVE_EFFECTS.add(MobEffects.DIG_SLOWDOWN);
        NEGATIVE_EFFECTS.add(MobEffects.LEVITATION);
    }
    public static final Set<Holder<MobEffect>> POSITIVE_EFFECTS = new HashSet<>();
    static{
        POSITIVE_EFFECTS.add(MobEffects.MOVEMENT_SPEED);
        POSITIVE_EFFECTS.add(MobEffects.DIG_SPEED);
        POSITIVE_EFFECTS.add(MobEffects.DAMAGE_BOOST);
        POSITIVE_EFFECTS.add(MobEffects.JUMP);
        POSITIVE_EFFECTS.add(MobEffects.HEAL);
        POSITIVE_EFFECTS.add(MobEffects.REGENERATION);
        POSITIVE_EFFECTS.add(MobEffects.DAMAGE_RESISTANCE);
        POSITIVE_EFFECTS.add(MobEffects.FIRE_RESISTANCE);
        POSITIVE_EFFECTS.add(MobEffects.WATER_BREATHING);
//        POSITIVE_EFFECTS.add(MobEffects.INVISIBILITY);
        POSITIVE_EFFECTS.add(MobEffects.NIGHT_VISION);
        POSITIVE_EFFECTS.add(MobEffects.HEALTH_BOOST);
        POSITIVE_EFFECTS.add(MobEffects.ABSORPTION);
        POSITIVE_EFFECTS.add(MobEffects.SATURATION);
        POSITIVE_EFFECTS.add(MobEffects.LUCK);
        POSITIVE_EFFECTS.add(MobEffects.SLOW_FALLING);
        POSITIVE_EFFECTS.add(MobEffects.CONDUIT_POWER);
        POSITIVE_EFFECTS.add(MobEffects.DOLPHINS_GRACE);
        POSITIVE_EFFECTS.add(MobEffects.HERO_OF_THE_VILLAGE);
        POSITIVE_EFFECTS.add(ModStatusEffects.ARMOR);
        POSITIVE_EFFECTS.add(ModStatusEffects.BLESSING);
    }

    public static final Map<Item,Double> WEAPON_BONUS_DAMAGE = new HashMap<>();
    static {
        WEAPON_BONUS_DAMAGE.put(Items.WOODEN_SWORD,3D);
        WEAPON_BONUS_DAMAGE.put(Items.STONE_SWORD,4D);
        WEAPON_BONUS_DAMAGE.put(Items.IRON_SWORD,5D);
        WEAPON_BONUS_DAMAGE.put(Items.GOLDEN_SWORD,3D);
        WEAPON_BONUS_DAMAGE.put(Items.DIAMOND_SWORD,6D);
        WEAPON_BONUS_DAMAGE.put(Items.NETHERITE_SWORD,7D);
        WEAPON_BONUS_DAMAGE.put(ModItems.NETHERITE_SPEAR,25D);
    }

    public static final ItemStack HEROBRINE_HEAD = new ItemStack(Items.PLAYER_HEAD);
    static {
        GameProfile profile = new GameProfile(UUID.fromString("d6894c30-15e9-4bba-a9b2-9f071a46e6b3"), "MHF_Herobrine");
        HEROBRINE_HEAD.set(net.minecraft.core.component.DataComponents.PROFILE, new ResolvableProfile(profile));
    }

    public static void playSound(Player player, SoundEvent sound){
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null,player.getX(),player.getY(),player.getZ(),sound, SoundSource.PLAYERS);
    }
    public static void playSound(Player player,Holder<SoundEvent> sound){
        if(player.level().isClientSide)return;
        ServerLevel world = (ServerLevel) player.level();
        world.playSound(null,player.getX(),player.getY(),player.getZ(),sound,SoundSource.PLAYERS,1,1);
    }

    public static ResourceLocation idOf(String path){
        return ResourceLocation.fromNamespaceAndPath(BlockScepter.MOD_ID,path);
    }

    public static void tell(Player player, Object text){
        if(player==null){
            BlockScepter.LOGGER.warn("Null Pointer To Listener!");
            return;
        }
        player.displayClientMessage(Component.literal(text.toString()), false);
    }

    public static float getPitchDeg(Vec3 rotation){
        Vec3 norRotation = rotation.normalize();
        return (float) (-180.0D/Math.PI * Math.asin(norRotation.y));
    }
    public static float getYawDeg(Vec3 rotation){
        Vec3 dir = rotation.normalize();
        double dHorizon = Math.sqrt(dir.x*dir.x + dir.z*dir.z);
        if(dHorizon < 1e-9)return 0;
        if(dir.x>0){ return (float) (-180.0D/Math.PI * Math.acos(dir.z/dHorizon));}
        else {return (float) (180.0D/Math.PI * Math.acos(dir.z/dHorizon));}
    }

    public static Vec3 rotVecFromDeg(float pitch,float yaw){
        float pitchRad = (float) (pitch * Math.PI/180);
        float yawRad = (float) (yaw * Math.PI/180);
        return new Vec3(
                - Math.sin(yawRad) * Math.cos(pitchRad),
                - Math.sin(pitchRad),
                Math.cos(pitchRad) * Math.cos(yawRad)
        );
    }
    public static Vec3 rotVecFromRad(float pitch,float yaw){
        return new Vec3(
                - Math.sin(yaw) * Math.cos(pitch),
                - Math.sin(pitch),
                Math.cos(pitch) * Math.cos(yaw)
        );
    }

    public static void executeFunction(Entity user, String functionPath, boolean isOutput){
        //function path should NOT contain "function/" ".mcfunction" or "blockscepter:"
        MinecraftServer server = user.getServer();
        if(server==null) return;
        boolean wasOutput = server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).get();
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(isOutput,server);

        ServerFunctionManager functionManager = server.getFunctions();
        ResourceLocation functionId = ResourceLocation.tryParse(functionPath);
        CommandSourceStack commandSource = user.createCommandSourceStack().withPermission(4).withEntity(user);

        try{
            Optional<CommandFunction<CommandSourceStack>> function = functionManager.get(functionId);
            if(function.isPresent()){
                functionManager.execute(function.get(),commandSource);
            }else{
                if(user instanceof Player player){
                    Util.tell(player,"function: \""+functionId.toString()+"\" cannot be found.");
                }
            }
        } catch (Exception e){
            user.sendSystemMessage(Component.literal("执行函数时出错: " + e.getMessage()));
        }
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(wasOutput,server);
    }
    public static void executeFunction(Entity user, String functionPath){
        executeFunction(user,functionPath,false);
    }

    public static void executeCommand(Entity user,String command,boolean isOutput){
        if(user.level().isClientSide)return;
        MinecraftServer server = user.getServer();
        if(server==null)return;

        boolean wasOutput = server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).get();
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(isOutput,server);

        CommandSourceStack source = user.createCommandSourceStack();
        server.getCommands().performPrefixedCommand(source,command);
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(wasOutput,server);
    }
    public static void executeCommand(Entity user,String command){
        executeCommand(user,command,false);
    }
    public static void executeCommand(MinecraftServer server, String command,boolean isOutput){
        if(server==null)return;

        boolean wasOutput = server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).get();
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(isOutput,server);

        CommandSourceStack source = server.createCommandSourceStack();
        server.getCommands().performPrefixedCommand(source,command);
        server.getGameRules().getRule(GameRules.RULE_SENDCOMMANDFEEDBACK).set(wasOutput,server);
    }
    public static void executeCommand(MinecraftServer server, String command){
        executeCommand(server, command,false);
    }


    public static void setPosAndV(Entity projectile, Entity shooter, double d, double v){
        projectile.setPos(shooter.getEyePosition().add(shooter.getLookAngle().scale(d)));
        projectile.setDeltaMovement(shooter.getLookAngle().scale(v));
    }

    public static BlockPos blockPosFromVec(Vec3 pos){
        return new BlockPos(Mth.floor(pos.x),Mth.floor(pos.y),Mth.floor(pos.z));
    }

    public static Vec3 vecFromBlockPos(BlockPos blockPos){
        return new Vec3((double)blockPos.getX(), (double)blockPos.getY(), (double) blockPos.getZ());
    }

    public static BlockPos getStaringBlock(Entity entity,float range){
        Vec3 pos = entity.getEyePosition();
        BlockPos staringPos = blockPosFromVec(pos);
        for(float i=0;i<range;i+=0.2F){
            staringPos = blockPosFromVec(pos.add(entity.getLookAngle().scale(i)));
            if(!entity.level().getBlockState(staringPos).is(ModBlockTags.AIR))break;
        }
        return staringPos;
    }

    /**
     * 1.21.1 的 {@link Entity#pick(double, float, boolean)} 只做方块射线（内部调
     * {@code Level#clip} 返回 BlockHitResult，那个 boolean 是 includeFluids 而非"包含实体"），
     * 因此对准实体也只会返回方块。服务端没有内置的含实体射线 API，所以这里自行实现：
     * 先用方块射线限定射程（避免隔墙命中），再对射线段做 ray-AABB 相交，返回最近命中的实体。
     *
     * @param shooter     射线发出者（自身会被自动排除）
     * @param maxDistance 最大射程
     * @param tickDelta   插值帧
     * @param filter      实体过滤条件
     * @return 命中的最近实体，未命中返回 null
     */
    public static Entity raycastEntity(Entity shooter, double maxDistance, float tickDelta, Predicate<Entity> filter){
        Level world = shooter.level();
        Vec3 start = shooter.getEyePosition(tickDelta);
        Vec3 rotation = shooter.getLookAngle();
        double rotationLength = rotation.length();
        if(rotationLength < 1.0E-8)return null;
        Vec3 direction = rotation.scale(1.0 / rotationLength);

        //用方块射线限定实际射程，避免穿墙命中远处的实体
        double reach = maxDistance;
        HitResult blockHit = shooter.pick(maxDistance, tickDelta, false);
        if(blockHit != null && blockHit.getType() == HitResult.Type.BLOCK){
            double blockDistance = start.distanceTo(blockHit.getLocation());
            if(blockDistance < reach)reach = blockDistance;
        }
        Vec3 end = start.add(direction.scale(reach));

        Entity closest = null;
        double closestT = Double.MAX_VALUE;
        double[] tOut = new double[1];
        //射线段的轴对齐包围盒内的实体才可能命中，再逐一做精确 ray-AABB 相交
        for(Entity entity : world.getEntities(shooter, new AABB(start, end), filter)){
            if(!entity.isAlive() || entity.isSpectator())continue;
            if(rayBoxIntersection(start, end, entity.getBoundingBox(), tOut)){
                double t = tOut[0];
                if(t >= 0 && t < closestT){
                    closestT = t;
                    closest = entity;
                }
            }
        }
        return closest;
    }

    /**
     * 射线段 start->end 与轴对齐包围盒 box 的相交检测（slab 方法）。
     * 命中时把入射参数 t（0~1，0 为 start）写入 tOut 并返回 true。
     */
    private static boolean rayBoxIntersection(Vec3 start, Vec3 end, AABB box, double[] tOut){
        double tMin = 0.0;
        double tMax = 1.0;
        double[] origin = {start.x, start.y, start.z};
        double[] delta = {end.x - start.x, end.y - start.y, end.z - start.z};
        double[] mins = {box.minX, box.minY, box.minZ};
        double[] maxs = {box.maxX, box.maxY, box.maxZ};
        for(int axis = 0; axis < 3; axis++){
            double s = origin[axis];
            double d = delta[axis];
            if(Math.abs(d) < 1.0E-8){
                //与该轴平行：若起点不在 slab 内则不相交
                if(s < mins[axis] || s > maxs[axis])return false;
            }else{
                double t1 = (mins[axis] - s) / d;
                double t2 = (maxs[axis] - s) / d;
                if(t1 > t2){
                    double temp = t1;
                    t1 = t2;
                    t2 = temp;
                }
                tMin = Math.max(tMin, t1);
                tMax = Math.min(tMax, t2);
                if(tMin > tMax)return false;
            }
        }
        tOut[0] = tMin;
        return true;
    }

    /** {@link #raycastEntity(Entity, double, float, Predicate)} 的默认过滤重载（命中任意实体）。 */
    public static Entity raycastEntity(Entity shooter, double maxDistance, float tickDelta){
        return raycastEntity(shooter, maxDistance, tickDelta, entity -> true);
    }

    public static List<Entity> getNearEntitiesInCube(Entity entity, double size, Predicate<Entity> predicate){
        AABB box = new AABB(
                entity.getX()-size/2,entity.getY()-size/2,entity.getZ()-size/2,
                entity.getX()+size/2,entity.getY()+size/2,entity.getZ()+size/2);
        return entity.level().getEntities(entity,box,predicate);
    }
    public static List<Entity> getNearEntitiesInCube(Entity entity, double size){
        return getNearEntitiesInCube(entity,size,entity1 -> true);
    }
    public static List<Entity> getNearEntitiesInBall(Entity entity, double radius, Predicate<Entity> predicate){
        return getNearEntitiesInCube(entity,2*radius,entity1 -> predicate.test(entity1) && entity1.distanceTo(entity) <= radius);
    }
    public static List<Entity> getNearEntitiesInBall(Entity entity, double radius){
        return getNearEntitiesInBall(entity,radius,entity1 -> true);
    }


    public static void clearNegativeEffect(LivingEntity entity){
        // 与 Fabric 端对齐：遍历身上激活的效果，移除非有益效果。
        // （不再盲扫 NEGATIVE_EFFECTS 集合逐个 removeEffect——效果不在身上时
        // NeoForge 的 MobEffectEvent.Remove 会拿到 null 实例，可能 NPE 崩服；
        // 遍历激活效果天然只移除真实存在的，也没有空事件的浪费。）
        Collection<MobEffectInstance> effects = entity.getActiveEffects();
        if(effects.isEmpty()) return;
        for(MobEffectInstance effect : effects){
            if(!effect.getEffect().value().isBeneficial()){
                entity.removeEffect(effect.getEffect());
            }
        }
    }


    public static AABB Box(Vec3 pos,double rx,double ry,double rz){
        return new AABB(pos.x-rx,pos.y-ry,pos.z-rz,pos.x+rx,pos.y+ry,pos.z+rz);
    }

    public static void triggerAdvancement(ServerPlayer player, ResourceLocation advancementID, String criteriaName){
        if(player.level().isClientSide)return;
        MinecraftServer server = player.getServer();
        if(server==null)return;
        // 1.21.1 Mojang 映射：ServerAdvancementManager.get(id) 直接给出 AdvancementHolder（可为 null）
        AdvancementHolder advancementEntry = server.getAdvancements().get(advancementID);
        if(advancementEntry==null)return;
        PlayerAdvancements tracker = player.getAdvancements();
        AdvancementProgress advancementProgress = tracker.getOrStartProgress(advancementEntry);
        boolean hasCriteria = StreamSupport.stream(advancementProgress.getRemainingCriteria().spliterator(),false)
                .anyMatch(name -> name.equals(criteriaName));
        if(!advancementProgress.isDone() && hasCriteria) {
            tracker.award(advancementEntry,criteriaName);   // Yarn grantCriterion -> Mojang award
        }
    }

    /** 1.21.1 没有 getInterpolatedPos：用渲染插值字段 xo/yo/zo 手动 lerp。 */
    public static Vec3 lerpedPos(Entity entity, float partialTick){
        return new Vec3(
                Mth.lerp(partialTick, entity.xo, entity.getX()),
                Mth.lerp(partialTick, entity.yo, entity.getY()),
                Mth.lerp(partialTick, entity.zo, entity.getZ())
        );
    }

    public static float calculateDamage(LivingEntity source,ItemStack itemStack,LivingEntity target, boolean isCriticalHit){
        ServerLevel world = (ServerLevel) source.level();
        double damage = source.getAttributeValue(Attributes.ATTACK_DAMAGE);
        damage+=WEAPON_BONUS_DAMAGE.getOrDefault(itemStack.getItem(),0D);
        if(isCriticalHit) damage*=1.5;
        damage = EnchantmentHelper.modifyDamage(
                (ServerLevel) source.level(),itemStack, target, world.damageSources().generic(),(float)damage
        );
        return (float)damage;
    }

    public static BlockPos getHighestBlock(Level world, BlockPos pos){
        for(int z=-64;z<300;z++){
            if(!world.getBlockState(pos.above(z)).is(Blocks.AIR))return pos.above(z);
        }
        return pos;
    }

    public static String uuidToIntArrayString(UUID uuid){
        StringBuilder stringBuilder = new StringBuilder();
        int[] uuidIntArray = UUIDUtil.uuidToIntArray(uuid);
        stringBuilder.append("[I;").append(uuidIntArray[0]).append(",").append(uuidIntArray[1]).append(",").append(uuidIntArray[2])
                .append(",").append(uuidIntArray[3]).append("]");
        return stringBuilder.toString();
    }

    public static Vec3 absVecFromRelativeVec(Vec3 origin, Vec3 rotationVec, Vec3 relativeVec){
        return relativeVec
                .xRot(-(float) getPitchDeg(rotationVec) * Mth.DEG_TO_RAD)
                .yRot(-(float) getYawDeg(rotationVec) * Mth.DEG_TO_RAD)
                .add(origin);
    }

    public static Vec3 frontOfEyes(Entity entity, double distance){
        return entity.getEyePosition().add(entity.getLookAngle().scale(distance));
    }

    public static Holder<Enchantment> getEnchantmentEntry(ResourceKey<Enchantment> key, Level world){
        Registry<Enchantment> enchantmentRegistry = world.registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        if(enchantmentRegistry!=null) {
            Optional<Holder.Reference<Enchantment>> enchantmentReference = enchantmentRegistry.getHolder(key);
            if (enchantmentReference.isPresent()) {
                return enchantmentReference.get();
            }
        }
        return null;
    }
    public static void enchantItemStack(ItemStack item, ResourceKey<Enchantment> enchantment, int level, Level world){
        item.enchant(getEnchantmentEntry(enchantment, world),level);
    }
    public static Entity getEntityByUuid(Level world,UUID uuid){
        if(world.isClientSide){
            // 1.21.1 客户端无公开的全实体按 UUID 查询接口；所有调用方查找的都是玩家
            for(Player player : world.players()){
                if(player.getUUID().equals(uuid))
                    return player;
            }
            return null;
        }else {
            ServerLevel serverWorld = (ServerLevel) world;
            return serverWorld.getEntity(uuid);
        }
    }
    public static boolean isBlockTouchBall(BlockPos blockPos, Vec3 center, double r){
        Vec3 relativeBlockCenter = blockPos.getCenter().subtract(center);
        Vec3 nearestVertex = new Vec3(nearestCoordination(relativeBlockCenter.x),nearestCoordination(relativeBlockCenter.y),nearestCoordination(relativeBlockCenter.z));
        return nearestVertex.length()<=r;
    }
    private static double nearestCoordination(double x) {
        if (x > 0.5) {
            return x - 0.5;
        } else if (x >= -0.5) {
            return 0;
        } else {
            return x + 0.5;
        }
    }

    public static void logStackTrace(){
        try{
            throw new Exception("This is a test exception");
        } catch (Exception e) {
            BlockScepter.LOGGER.error("Test Exception",e);
        }
    }

    public static void log(String message){
        BlockScepter.LOGGER.info(message);
    }

    public static void testSpeed(Runnable runnable){
        long startTime = System.nanoTime();
        runnable.run();
        long endTime = System.nanoTime();
        BlockScepter.LOGGER.info("Test Speed: "+(endTime-startTime)/1.0e6+"ms");
    }

}
