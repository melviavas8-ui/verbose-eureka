package daamky.ua.api.module.impl.misc.basefinder;

import daamky.ua.utils.string.chat.ChatMessage;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Vec3i;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BaseFinderEngine {
    private static final int PROBE_INTERVAL = 200;
    private static final int RADIUS_DEBOUNCE = 40;
    private static final float DIG_PITCH = 17.0f;
    private static final float PILLAR_PITCH = 90.0f;
    private static float digPitch = 17.0f;
    private static boolean enabled;
    private static Direction facing;
    private static int anchorX;
    private static int anchorY;
    private static int anchorZ;
    private static int lateral;
    private static int bypassSide;
    private static int workTicks;
    private static int scanTicks;
    private static int breakTicks;
    private static int breakFails;
    private static int breakStall;
    private static boolean inSoft;
    private static int softLateral;
    private static int softBypass;
    private static Direction softFacing;
    private static BlockPos lastStand;
    private static boolean displacedFromGravel;
    private static int probeWait;
    private static int stuckTicks;
    private static int oreBefore;
    private static BlockPos breaking;
    private static BlockPos pitchDownBlock;
    private static int pitchMissTicks;
    private static BlockPos placePos;
    private static BlockPos placeAgainst;
    private static Direction placeSide;
    private static int placeTicks;
    private static BlockPos goal;
    private static int goalLateral;
    private static boolean goalChangesLateral;
    private static Phase phase;
    private static final Set<BlockPos> region;
    private static BlockPos lastRegionAlert;
    private static String lastRegionScoreLabel;
    private static boolean silkWarned;
    private static boolean foodWarned;
    private static int eatSlot;
    private static int pickSlot;
    private static int foodSourceSlot;
    private static boolean eatSwapped;
    private static boolean wasUsing;
    private static int eatPause;
    private static boolean eatClicked;
    private static long eatReleaseAt;
    private static int offhandCooldown;
    private static int noFoodCooldown;
    private static BlockPos bridgePos;
    private static BlockPos bridgeAgainst;
    private static Direction bridgeSide;
    private static int bridgeTicks;
    private static int bridgePace;
    private static int bridgePickSlot;
    private static int bridgeSource;
    private static boolean bridgeSwapped;
    private static boolean bridgePillar;
    private static int pillarFromY;
    private static int upWait;
    private static BlockPos standLock;
    private static BlockPos ceilingTarget;
    private static float ceilingYaw;
    private static float ceilingPitch;
    private static boolean ceilingHeld;
    private static boolean standSession;
    private static boolean cruising;

    public static boolean isEnabled() {
        return enabled;
    }

    private BaseFinderEngine() {
    }

    public static void toggle(Minecraft client) {
        if (enabled) {
            BaseFinderEngine.stop(client, "\u0421\u0442\u043e\u043f");
            return;
        }
        if (client.player == null || client.level == null) {
            return;
        }
        if (!BaseFinderEngine.hasPickaxe(client)) {
            BaseFinderEngine.say("\u041d\u0435\u0442\u0443 \u043a\u0438\u0440\u043a\u0438");
            return;
        }
        BaseFinderEngine.ensurePickaxe(client);
        if (BaseFinderEngine.countOre(client) <= 0) {
            BaseFinderEngine.say("\u041d\u0435\u0442\u0443 \u0440\u0443\u0434\u044b");
            return;
        }
        if (BaseFinderEngine.lowDurability(client.player.getMainHandItem())) {
            BaseFinderEngine.warnDurability(client);
            return;
        }
        enabled = true;
        BaseFinderCam.reset();
        digPitch = 17.0f;
        facing = BaseFinderEngine.cardinal(client.player.getYRot());
        anchorX = client.player.getBlockX();
        anchorY = client.player.getBlockY();
        anchorZ = client.player.getBlockZ();
        lateral = 0;
        bypassSide = 0;
        workTicks = 0;
        scanTicks = 0;
        breakTicks = 0;
        breakStall = 0;
        inSoft = false;
        softLateral = 0;
        softBypass = 0;
        softFacing = facing;
        lastStand = client.player.blockPosition().immutable();
        displacedFromGravel = false;
        probeWait = 0;
        eatPause = 0;
        eatClicked = false;
        eatReleaseAt = 0L;
        stuckTicks = 0;
        breaking = null;
        BaseFinderEngine.clearPitchDown();
        placePos = null;
        placeAgainst = null;
        placeSide = null;
        placeTicks = 0;
        bridgePos = null;
        bridgeAgainst = null;
        bridgeSide = null;
        bridgeTicks = 0;
        bridgePace = 0;
        bridgePickSlot = -1;
        bridgeSource = -1;
        bridgeSwapped = false;
        bridgePillar = false;
        pillarFromY = Integer.MIN_VALUE;
        upWait = 0;
        standLock = null;
        BaseFinderEngine.clearCeiling();
        standSession = false;
        cruising = false;
        goal = null;
        region.clear();
        silkWarned = false;
        foodWarned = false;
        phase = Phase.ALIGN;
        BaseFinderEngine.say("\u041a\u043e\u043f\u0430\u044e \u043d\u0430 " + BaseFinderEngine.facingName(facing));
        if (!BaseFinderEngine.hasSilkTouch(client.player.getMainHandItem())) {
            silkWarned = true;
            BaseFinderEngine.say("\u041d\u0430 \u043a\u0438\u0440\u043a\u0435 \u043d\u0435\u0442 \u0448\u0451\u043b\u043a\u043e\u0432\u043e\u0433\u043e \u043a\u0430\u0441\u0430\u043d\u0438\u044f, \u0431\u043b\u043e\u043a \u0440\u0443\u0434\u044b \u043c\u043e\u0436\u0435\u0442 \u043d\u0435 \u0432\u0435\u0440\u043d\u0443\u0442\u044c\u0441\u044f");
        }
    }

    public static void tick(Minecraft client) {
        ItemStack pick;
        if (!enabled || client.player == null || client.level == null || client.gameMode == null) {
            return;
        }
        BaseFinderEngine.releaseKeys(client);
        if (client.screen != null) {
            return;
        }
        if (client.player.getHealth() <= (float)BaseFinderConfig.leaveHp) {
            BaseFinderEngine.stop(client, null);
            if (client.player.connection != null) {
                client.player.connection.sendCommand("hub");
            }
            return;
        }
        if (phase == Phase.PLACE || phase == Phase.PLACE_WAIT) {
            if (offhandCooldown > 0) {
                --offhandCooldown;
            }
        } else if (phase != Phase.EAT && phase != Phase.BRIDGE && !BaseFinderEngine.ensurePickaxe(client)) {
            BaseFinderEngine.stop(client, "\u041d\u0435\u0442\u0443 \u043a\u0438\u0440\u043a\u0438");
            return;
        }
        if (phase != Phase.EAT) {
            BaseFinderEngine.ensureOffhand(client);
        }
        if (!(pick = BaseFinderEngine.heldPickaxe(client)).isEmpty() && BaseFinderEngine.lowDurability(pick)) {
            BaseFinderEngine.warnDurability(client);
            BaseFinderEngine.stop(client, null);
            return;
        }
        if (phase == Phase.EAT) {
            BaseFinderEngine.tickEat(client);
            return;
        }
        if (phase == Phase.DIG && BaseFinderEngine.beginDrink(client)) {
            return;
        }
        if (BaseFinderEngine.needsFood(client) && phase == Phase.DIG && BaseFinderEngine.beginEat(client)) {
            return;
        }
        switch (phase.ordinal()) {
            case 0: {
                BaseFinderEngine.tickAlign(client);
                break;
            }
            case 1: {
                BaseFinderEngine.tickLane(client);
                break;
            }
            case 2: {
                BaseFinderEngine.tickPlace(client);
                break;
            }
            case 3: {
                BaseFinderEngine.tickPlaceWait(client);
                break;
            }
            case 4: {
                BaseFinderEngine.tickPickup(client);
                break;
            }
            case 6: {
                BaseFinderEngine.tickSpan(client);
                break;
            }
        }
    }

    private static void tickAlign(Minecraft client) {
        float targetYaw = BaseFinderEngine.yawOf(facing);
        BaseFinderEngine.glance(client, targetYaw, 17.0f, 7.0f);
        float yawDelta = Math.abs(Mth.wrapDegrees((float)(targetYaw - client.player.getYRot())));
        float pitchDelta = Math.abs(17.0f - client.player.getXRot());
        if (yawDelta < 1.5f && pitchDelta < 1.5f) {
            phase = Phase.DIG;
        }
    }

    private static void tickLane(Minecraft client) {
        boolean straight;
        BlockPos dry;
        BlockPos feet;
        if (BaseFinderEngine.countOre(client) <= 0) {
            BaseFinderEngine.stop(client, "\u041d\u0435\u0442\u0443 \u0440\u0443\u0434\u044b");
            return;
        }
        if (++scanTicks >= 20) {
            scanTicks = 0;
            BaseFinderScan.scan(client);
        }
        ++workTicks;
        BaseFinderEngine.noteStand(client);
        if (BaseFinderEngine.guardSoft(client)) {
            return;
        }
        if (workTicks >= 200) {
            workTicks = 0;
            BlockPos here = client.player.blockPosition();
            if (here.getY() != BaseFinderEngine.tunnelY() || !client.player.onGround()) {
                workTicks = 180;
            } else if (BaseFinderEngine.startProbe(client)) {
                BaseFinderEngine.rememberLane();
                return;
            }
        }
        if (BaseFinderEngine.wet(client, feet = client.player.blockPosition()) && (dry = BaseFinderEngine.drySide(client, feet)) != null) {
            goal = dry;
            goalChangesLateral = true;
            BaseFinderEngine.clearPitchDown();
            breaking = null;
            client.gameMode.stopDestroyBlock();
            BaseFinderEngine.walk(client, dry);
            BaseFinderEngine.rememberLane();
            return;
        }
        if (feet.getY() < BaseFinderEngine.tunnelY() || BaseFinderEngine.climbingPlace(client, feet)) {
            standSession = false;
            BaseFinderEngine.stepUp(client, feet);
            BaseFinderEngine.rememberLane();
            return;
        }
        BaseFinderEngine.clearCeiling();
        if (feet.getY() > BaseFinderEngine.tunnelY()) {
            BaseFinderEngine.stepDown(client, feet);
            BaseFinderEngine.rememberLane();
            return;
        }
        if (goal != null && BaseFinderEngine.wet(client, goal)) {
            goal = null;
            breaking = null;
            client.gameMode.stopDestroyBlock();
        }
        if (goal != null && !inSoft && BaseFinderEngine.arrived(client, goal)) {
            if (goalChangesLateral) {
                lateral = goalLateral;
            }
            goal = null;
            goalChangesLateral = false;
            breaking = null;
            BaseFinderEngine.clearPitchDown();
            breakTicks = 0;
            breakFails = 0;
        }
        if (goal == null) {
            goal = BaseFinderEngine.choose(client, feet);
            if (goal == null) {
                if (++stuckTicks % 100 == 1) {
                    BaseFinderEngine.say("\u0418\u0449\u0443 \u043e\u0431\u0445\u043e\u0434");
                }
                BaseFinderEngine.rememberLane();
                return;
            }
            stuckTicks = 0;
        }
        BlockPos face = feet.relative(facing);
        BlockPos faceUp = face.above();
        boolean faceSoft = BaseFinderEngine.soft(client.level.getBlockState(face)) || BaseFinderEngine.soft(client.level.getBlockState(faceUp));
        boolean bothFlush = !faceSoft && !BaseFinderEngine.passable(client, face) && !BaseFinderEngine.passable(client, face.above());
        boolean frontSolid = !faceSoft && (!BaseFinderEngine.passable(client, face) || !BaseFinderEngine.passable(client, face.above()));
        boolean bl = straight = BaseFinderEngine.straightAhead(feet, goal) || goal.equals((Object)face);
        if (straight && (bothFlush || standSession)) {
            standSession = true;
            if (BaseFinderEngine.nearestReachable(client, feet) == null) {
                standSession = false;
            } else {
                BaseFinderEngine.standLane(client, feet);
                BaseFinderEngine.rememberLane();
                return;
            }
        }
        if (straight && frontSolid) {
            BaseFinderEngine.columnWork(client, face, faceUp);
            BaseFinderEngine.rememberLane();
            return;
        }
        BlockPos lower = goal;
        BlockPos upper = goal.above();
        if (!BaseFinderEngine.passable(client, lower) || !BaseFinderEngine.passable(client, upper)) {
            if (BaseFinderEngine.soft(client.level.getBlockState(lower)) || BaseFinderEngine.soft(client.level.getBlockState(upper))) {
                BaseFinderEngine.clearPitchDown();
                goal = null;
                breaking = null;
                breakTicks = 0;
                client.gameMode.stopDestroyBlock();
                BaseFinderEngine.rememberLane();
                return;
            }
            if (BaseFinderEngine.straightAhead(feet, lower)) {
                BaseFinderEngine.walk(client, goal);
            } else {
                BaseFinderEngine.clearPitchDown();
                BaseFinderEngine.mine(client, !BaseFinderEngine.passable(client, lower) ? lower : upper, true);
            }
            BaseFinderEngine.rememberLane();
            return;
        }
        if (BaseFinderEngine.straightAhead(feet, goal) && BaseFinderEngine.needsFloor(client, goal)) {
            if (!BaseFinderEngine.startSpan(client, goal.below())) {
                BaseFinderEngine.holdLane(client);
            }
            BaseFinderEngine.rememberLane();
            return;
        }
        BaseFinderEngine.clearPitchDown();
        BaseFinderEngine.walk(client, goal);
        BaseFinderEngine.rememberLane();
    }

    private static BlockPos choose(Minecraft client, BlockPos feet) {
        BlockPos up;
        BlockPos around;
        BlockPos ahead;
        int desiredPerp;
        Direction right = facing.getClockWise();
        int n = desiredPerp = facing.getAxis() == Direction.Axis.Z ? anchorX + right.getStepX() * lateral : anchorZ + right.getStepZ() * lateral;
        if (facing.getAxis() == Direction.Axis.Z && feet.getX() != desiredPerp) {
            goalChangesLateral = false;
            return feet.offset(Integer.signum(desiredPerp - feet.getX()), 0, 0);
        }
        if (facing.getAxis() == Direction.Axis.X && feet.getZ() != desiredPerp) {
            goalChangesLateral = false;
            return feet.offset(0, 0, Integer.signum(desiredPerp - feet.getZ()));
        }
        if (lateral != 0) {
            Direction home = lateral > 0 ? right.getOpposite() : right;
            BlockPos back = feet.relative(home);
            BlockPos laneAhead = back.relative(facing);
            if (!BaseFinderEngine.bad(client, back, true) && !BaseFinderEngine.bad(client, laneAhead, true)) {
                goalLateral = lateral - Integer.signum(lateral);
                goalChangesLateral = true;
                if (goalLateral == 0) {
                    bypassSide = 0;
                }
                return back;
            }
        }
        if (!BaseFinderEngine.bad(client, ahead = feet.relative(facing), true)) {
            if (lateral == 0) {
                bypassSide = 0;
            }
            goalChangesLateral = false;
            return ahead;
        }
        if (BaseFinderEngine.wet(client, ahead) && (around = BaseFinderEngine.aroundFluid(client, feet)) != null) {
            return around;
        }
        if (bypassSide == 0) {
            if (!BaseFinderEngine.bad(client, feet.relative(right), false)) {
                bypassSide = 1;
            } else if (!BaseFinderEngine.bad(client, feet.relative(right.getOpposite()), false)) {
                bypassSide = -1;
            }
        }
        if (bypassSide != 0) {
            Direction side = bypassSide > 0 ? right : right.getOpposite();
            BlockPos step = feet.relative(side);
            if (BaseFinderEngine.bad(client, step, false)) {
                side = (bypassSide = -bypassSide) > 0 ? right : right.getOpposite();
                step = feet.relative(side);
            }
            if (!BaseFinderEngine.bad(client, step, false)) {
                goalLateral = lateral + bypassSide;
                goalChangesLateral = true;
                return step;
            }
        }
        if (!BaseFinderEngine.bad(client, up = feet.above(), true) && !BaseFinderEngine.wet(client, up)) {
            goalChangesLateral = false;
            return up;
        }
        return null;
    }

    private static int tunnelY() {
        Integer set = BaseFinderConfig.digHeight;
        return set != null ? set : anchorY;
    }

    private static boolean fluid(BlockState state) {
        return !state.getFluidState().isEmpty();
    }

    private static boolean wet(Minecraft client, BlockPos feet) {
        return BaseFinderEngine.fluid(client.level.getBlockState(feet)) || BaseFinderEngine.fluid(client.level.getBlockState(feet.above())) || BaseFinderEngine.fluid(client.level.getBlockState(feet.below()));
    }

    private static BlockPos drySide(Minecraft client, BlockPos feet) {
        Direction right = facing.getClockWise();
        BlockPos best = null;
        int bestDist = Integer.MAX_VALUE;
        block0: for (int sign : new int[]{1, -1}) {
            Direction side = sign > 0 ? right : right.getOpposite();
            for (int dist = 1; dist <= 8; ++dist) {
                BlockPos step;
                boolean blocked = false;
                for (int i = 1; i <= dist; ++i) {
                    BlockPos step2 = feet.relative(side, i);
                    if (!BaseFinderEngine.wet(client, step2) && !BaseFinderEngine.blockedRegion(client, step2) && !BaseFinderEngine.blockedRegion(client, step2.above())) continue;
                    blocked = true;
                    break;
                }
                if (blocked || BaseFinderEngine.bad(client, step = feet.relative(side, dist), false)) continue;
                if (dist >= bestDist) continue block0;
                bestDist = dist;
                best = feet.relative(side);
                bypassSide = sign;
                goalLateral = lateral + sign;
                continue block0;
            }
        }
        return best;
    }

    private static BlockPos aroundFluid(Minecraft client, BlockPos feet) {
        Direction right = facing.getClockWise();
        int first = bypassSide == 0 ? 1 : bypassSide;
        int second = -first;
        for (int sign : new int[]{first, second}) {
            Direction side = sign > 0 ? right : right.getOpposite();
            BlockPos step = feet.relative(side);
            if (BaseFinderEngine.wet(client, step) || BaseFinderEngine.bad(client, step, false)) continue;
            bypassSide = sign;
            goalLateral = lateral + sign;
            goalChangesLateral = true;
            return step;
        }
        return null;
    }

    private static boolean bad(Minecraft client, BlockPos feet, boolean airFloorOk) {
        BlockPos up = feet.above();
        BlockState lower = client.level.getBlockState(feet);
        BlockState upper = client.level.getBlockState(up);
        if (BaseFinderEngine.blockedRegion(client, feet) || BaseFinderEngine.blockedRegion(client, up)) {
            return true;
        }
        if (BaseFinderEngine.soft(lower) || BaseFinderEngine.soft(upper)) {
            return true;
        }
        BlockState floor = client.level.getBlockState(feet.below());
        if (!floor.getFluidState().isEmpty()) {
            return true;
        }
        return !airFloorOk && floor.isAir();
    }

    private static boolean blockedRegion(Minecraft client, BlockPos pos) {
        return region.contains(pos) && !client.level.getBlockState(pos).isAir();
    }

    private static void noteStand(Minecraft client) {
        BlockPos now = client.player.blockPosition().immutable();
        displacedFromGravel = false;
        if (lastStand != null && !lastStand.equals((Object)now) && (BaseFinderEngine.loose(client.level.getBlockState(lastStand)) || BaseFinderEngine.loose(client.level.getBlockState(lastStand.above())))) {
            displacedFromGravel = true;
        }
        lastStand = now;
    }

    private static void rememberLane() {
        if (inSoft) {
            return;
        }
        softLateral = lateral;
        softBypass = bypassSide;
        softFacing = facing;
    }

    private static boolean guardSoft(Minecraft client) {
        boolean buried = BaseFinderEngine.buriedNow(client);
        if (!buried && !inSoft) {
            return false;
        }
        if (!inSoft) {
            inSoft = true;
        }
        lateral = softLateral;
        bypassSide = softBypass;
        facing = softFacing;
        if (buried) {
            BaseFinderEngine.retreat(client);
            return true;
        }
        goal = null;
        goalChangesLateral = false;
        breaking = null;
        BaseFinderEngine.clearPitchDown();
        breakTicks = 0;
        breakStall = 0;
        breakFails = 0;
        client.gameMode.stopDestroyBlock();
        inSoft = false;
        client.options.keyDown.setDown(false);
        client.options.keyLeft.setDown(false);
        client.options.keyRight.setDown(false);
        return false;
    }

    private static boolean buriedNow(Minecraft client) {
        return displacedFromGravel || BaseFinderEngine.playerInSoft(client) || BaseFinderEngine.ceilingWillFall(client, client.player.blockPosition()) || BaseFinderEngine.fallingOnPlayer(client);
    }

    private static boolean playerInSoft(Minecraft client) {
        AABB body = client.player.getBoundingBox();
        AABB sense = new AABB(body.minX + 0.02, body.minY + 0.05, body.minZ + 0.02, body.maxX - 0.02, body.maxY + 0.15, body.maxZ - 0.02);
        int minX = Mth.floor((double)sense.minX);
        int maxX = Mth.floor((double)sense.maxX);
        int minY = Mth.floor((double)body.minY);
        int maxY = Mth.floor((double)sense.maxY);
        int minZ = Mth.floor((double)sense.minZ);
        int maxZ = Mth.floor((double)sense.maxZ);
        for (int x = minX; x <= maxX; ++x) {
            for (int y = minY; y <= maxY; ++y) {
                for (int z = minZ; z <= maxZ; ++z) {
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!BaseFinderEngine.loose(client.level.getBlockState(pos)) || !new AABB(pos).intersects(sense)) continue;
                    return true;
                }
            }
        }
        BlockPos feet = client.player.blockPosition();
        if (BaseFinderEngine.loose(client.level.getBlockState(feet)) || BaseFinderEngine.loose(client.level.getBlockState(feet.above()))) {
            return true;
        }
        BlockPos eye = BlockPos.containing((double)client.player.getX(), (double)client.player.getEyeY(), (double)client.player.getZ());
        return BaseFinderEngine.loose(client.level.getBlockState(eye));
    }

    private static boolean ceilingWillFall(Minecraft client, BlockPos feet) {
        return BaseFinderEngine.willFall(client, feet.above(2)) || BaseFinderEngine.willFall(client, feet.above(3));
    }

    private static boolean willFall(Minecraft client, BlockPos pos) {
        if (!BaseFinderEngine.loose(client.level.getBlockState(pos))) {
            return false;
        }
        BlockState under = client.level.getBlockState(pos.below());
        return under.isAir() || !under.getFluidState().isEmpty();
    }

    private static boolean fallingOnPlayer(Minecraft client) {
        return BaseFinderEngine.fallingThreat(client, BaseFinderEngine.overheadBox(client));
    }

    private static AABB overheadBox(Minecraft client) {
        AABB body = client.player.getBoundingBox();
        return new AABB(body.minX + 0.05, body.minY, body.minZ + 0.05, body.maxX - 0.05, body.maxY + 2.5, body.maxZ - 0.05);
    }

    private static boolean fallingThreat(Minecraft client, AABB area) {
        AABB search = area.inflate(0.05);
        for (FallingBlockEntity falling : client.level.getEntitiesOfClass(FallingBlockEntity.class, search, entity -> BaseFinderEngine.loose(entity.getBlockState()))) {
            if (!falling.getBoundingBox().intersects(search)) continue;
            return true;
        }
        return false;
    }

    private static boolean onLane(Minecraft client) {
        BlockPos feet = client.player.blockPosition();
        BlockPos lane = BaseFinderEngine.laneFeet(client);
        return feet.getX() == lane.getX() && feet.getZ() == lane.getZ();
    }

    private static BlockPos laneFeet(Minecraft client) {
        int y = client.player.getBlockY();
        Direction right = facing.getClockWise();
        if (facing.getAxis() == Direction.Axis.Z) {
            return new BlockPos(anchorX + right.getStepX() * lateral, y, client.player.getBlockZ());
        }
        return new BlockPos(client.player.getBlockX(), y, anchorZ + right.getStepZ() * lateral);
    }

    private static void retreat(Minecraft client) {
        goal = null;
        goalChangesLateral = false;
        breaking = null;
        BaseFinderEngine.clearPitchDown();
        breakTicks = 0;
        breakStall = 0;
        breakFails = 0;
        client.gameMode.stopDestroyBlock();
        client.options.keyAttack.setDown(false);
        client.options.keyUp.setDown(false);
        client.options.keyJump.setDown(false);
        client.options.keyLeft.setDown(false);
        client.options.keyRight.setDown(false);
        float yaw = BaseFinderEngine.yawOf(facing);
        BaseFinderEngine.glance(client, yaw, 0.0f, 10.0f);
        if (Math.abs(Mth.wrapDegrees((float)(yaw - client.player.getYRot()))) >= 35.0f) {
            return;
        }
        if (!BaseFinderEngine.onLane(client)) {
            BaseFinderEngine.strafeToLane(client);
        }
        if (!BaseFinderEngine.softBehind(client)) {
            client.options.keyDown.setDown(true);
        }
    }

    private static boolean softBehind(Minecraft client) {
        BlockPos behind = client.player.blockPosition().relative(facing.getOpposite());
        return BaseFinderEngine.soft(client.level.getBlockState(behind)) || BaseFinderEngine.soft(client.level.getBlockState(behind.above()));
    }

    private static void strafeToLane(Minecraft client) {
        int current;
        Direction right = facing.getClockWise();
        int desired = facing.getAxis() == Direction.Axis.Z ? anchorX + right.getStepX() * lateral : anchorZ + right.getStepZ() * lateral;
        int sign = Integer.signum(desired - (current = facing.getAxis() == Direction.Axis.Z ? client.player.getBlockX() : client.player.getBlockZ()));
        if (sign == 0) {
            return;
        }
        double rightSign = facing.getAxis() == Direction.Axis.Z ? (double)right.getStepX() : (double)right.getStepZ();
        boolean pressRight = (double)sign * rightSign > 0.0;
        Direction move = pressRight ? right : right.getOpposite();
        BlockPos step = client.player.blockPosition().relative(move);
        if (BaseFinderEngine.soft(client.level.getBlockState(step)) || BaseFinderEngine.soft(client.level.getBlockState(step.above()))) {
            return;
        }
        if (pressRight) {
            client.options.keyRight.setDown(true);
        } else {
            client.options.keyLeft.setDown(true);
        }
    }

    private static boolean loose(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.SAND || block == Blocks.RED_SAND || block == Blocks.GRAVEL;
    }

    private static boolean soft(BlockState state) {
        return BaseFinderEngine.loose(state) || !state.getFluidState().isEmpty();
    }

    private static boolean mushroom(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.RED_MUSHROOM || block == Blocks.BROWN_MUSHROOM;
    }

    private static boolean passable(Minecraft client, BlockPos pos) {
        BlockState state = client.level.getBlockState(pos);
        if (BaseFinderEngine.soft(state) || BaseFinderEngine.mushroom(state)) {
            return false;
        }
        return state.getCollisionShape((BlockGetter)client.level, pos).isEmpty();
    }

    private static void clearCap(Minecraft client, BlockPos pos) {
        float yaw = BaseFinderEngine.yawOf(facing);
        float pitch = BaseFinderEngine.angles(client, BaseFinderEngine.stablePoint(client, pos))[1];
        BaseFinderEngine.glance(client, yaw, pitch, 12.0f);
        BaseFinderEngine.keepLine(client, false);
        client.gameMode.startDestroyBlock(pos, facing.getOpposite());
        client.player.swing(InteractionHand.MAIN_HAND);
    }

    private static void clearPitchDown() {
        pitchDownBlock = null;
        pitchMissTicks = 0;
        digPitch = 17.0f;
    }

    private static void standLane(Minecraft client, BlockPos feet) {
        BlockPos target;
        BlockPos foot;
        if (!BaseFinderEngine.inDigStance(client, feet)) {
            BaseFinderEngine.holdStance(client, feet);
        }
        if (BaseFinderEngine.mushroom(client.level.getBlockState(foot = feet.relative(facing)))) {
            BaseFinderEngine.clearCap(client, foot);
            return;
        }
        BlockPos head = feet.relative(facing).above();
        if (BaseFinderEngine.mushroom(client.level.getBlockState(head))) {
            BaseFinderEngine.clearCap(client, head);
            return;
        }
        boolean headSolid = !BaseFinderEngine.passable(client, head) && !BaseFinderEngine.soft(client.level.getBlockState(head));
        BlockPos targetPos = target = headSolid ? head : BaseFinderEngine.nearestReachable(client, feet);
        if (target == null) {
            return;
        }
        float yaw = BaseFinderEngine.yawOf(facing);
        float pitch = BaseFinderEngine.angles(client, BaseFinderEngine.stablePoint(client, target))[1];
        BaseFinderEngine.glance(client, yaw, pitch, 12.0f);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null) {
            return;
        }
        BlockPos hitPos = hit.getBlockPos();
        if (headSolid) {
            if (hitPos.equals((Object)head) || hitPos.equals((Object)feet.relative(facing))) {
                BaseFinderEngine.clearFront(client, hitPos);
            }
            return;
        }
        if (hitPos.equals((Object)target) || BaseFinderEngine.laneColumn(feet, hitPos)) {
            BaseFinderEngine.clearFront(client, hitPos);
        }
    }

    private static BlockPos nearestReachable(Minecraft client, BlockPos feet) {
        Vec3 eye = client.player.getEyePosition();
        for (int dist = 1; dist <= 4; ++dist) {
            BlockPos lower = feet.relative(facing, dist);
            BlockPos upper = lower.above();
            if (BaseFinderEngine.reachableSolid(client, eye, lower)) {
                return lower;
            }
            if (!BaseFinderEngine.reachableSolid(client, eye, upper)) continue;
            return upper;
        }
        return null;
    }

    private static boolean reachableSolid(Minecraft client, Vec3 eye, BlockPos pos) {
        if (pos.getY() < BaseFinderEngine.tunnelY() || BaseFinderEngine.passable(client, pos) || BaseFinderEngine.soft(client.level.getBlockState(pos))) {
            return false;
        }
        return eye.distanceToSqr(Vec3.atCenterOf((Vec3i)pos)) <= 20.25;
    }

    private static boolean inDigStance(Minecraft client, BlockPos feet) {
        double along = BaseFinderEngine.stanceAlong(client, feet);
        double side = BaseFinderEngine.stanceSide(client, feet);
        return along > 0.12 && along < 0.28 && Math.abs(side) < 0.08;
    }

    private static void holdStance(Minecraft client, BlockPos feet) {
        double side = BaseFinderEngine.stanceSide(client, feet);
        if (side > 0.08) {
            client.options.keyLeft.setDown(true);
        } else if (side < -0.08) {
            client.options.keyRight.setDown(true);
        }
        double along = BaseFinderEngine.stanceAlong(client, feet);
        if (along < 0.12) {
            BlockPos front = client.player.blockPosition().relative(facing);
            if (BaseFinderEngine.passable(client, front) && BaseFinderEngine.passable(client, front.above())) {
                client.options.keyUp.setDown(true);
            }
        } else if (along > 0.28) {
            client.options.keyDown.setDown(true);
        }
    }

    private static double stanceAlong(Minecraft client, BlockPos feet) {
        double ox = client.player.getX() - ((double)feet.getX() + 0.5);
        double oz = client.player.getZ() - ((double)feet.getZ() + 0.5);
        return ox * (double)facing.getStepX() + oz * (double)facing.getStepZ();
    }

    private static double stanceSide(Minecraft client, BlockPos feet) {
        double ox = client.player.getX() - ((double)feet.getX() + 0.5);
        double oz = client.player.getZ() - ((double)feet.getZ() + 0.5);
        Direction right = facing.getClockWise();
        return ox * (double)right.getStepX() + oz * (double)right.getStepZ();
    }

    private static void columnWork(Minecraft client, BlockPos lower, BlockPos upper) {
        boolean high;
        float yaw = BaseFinderEngine.yawOf(facing);
        if (BaseFinderEngine.mushroom(client.level.getBlockState(lower))) {
            BaseFinderEngine.clearCap(client, lower);
            return;
        }
        if (BaseFinderEngine.mushroom(client.level.getBlockState(upper))) {
            BaseFinderEngine.clearCap(client, upper);
            return;
        }
        boolean low = !BaseFinderEngine.passable(client, lower);
        boolean bl = high = !BaseFinderEngine.passable(client, upper);
        if (!low && !high) {
            BaseFinderEngine.clearPitchDown();
            BaseFinderEngine.holdLane(client);
            BaseFinderEngine.keepLine(client, true);
            return;
        }
        BlockHitResult ahead = BaseFinderEngine.rayAt(client, yaw, 17.0f);
        BlockPos aimed = ahead == null ? null : ahead.getBlockPos();
        BlockHitResult live = BaseFinderEngine.ray(client);
        double standSpeed = Math.hypot(client.player.getDeltaMovement().x, client.player.getDeltaMovement().z);
        if (high && client.player.onGround() && standSpeed < 0.08 && (aimed == null || !upper.equals((Object)aimed))) {
            float pitch = BaseFinderEngine.angles(client, BaseFinderEngine.stablePoint(client, upper))[1];
            BaseFinderEngine.glance(client, yaw, pitch, 12.0f);
            BaseFinderEngine.keepLine(client, false);
            BlockHitResult hit = BaseFinderEngine.ray(client);
            if (hit != null && (upper.equals((Object)hit.getBlockPos()) || low && lower.equals((Object)hit.getBlockPos()))) {
                BaseFinderEngine.clearFront(client, hit.getBlockPos());
            }
            return;
        }
        if (low && lower.equals((Object)aimed) && live != null && lower.equals((Object)live.getBlockPos())) {
            BaseFinderEngine.clearPitchDown();
            BaseFinderEngine.holdLane(client);
            BaseFinderEngine.keepLine(client, true);
            BaseFinderEngine.clearFront(client, lower);
            return;
        }
        if (high && upper.equals((Object)aimed) && live != null && upper.equals((Object)live.getBlockPos())) {
            BaseFinderEngine.clearPitchDown();
            BaseFinderEngine.holdLane(client);
            BaseFinderEngine.keepLine(client, true);
            BaseFinderEngine.clearFront(client, upper);
            return;
        }
        if (low && lower.equals((Object)aimed) || high && upper.equals((Object)aimed)) {
            BaseFinderEngine.clearPitchDown();
            BaseFinderEngine.holdLane(client);
            BaseFinderEngine.keepLine(client, true);
            return;
        }
        BlockPos target = low ? lower : upper;
        pitchDownBlock = target.immutable();
        float pitch = BaseFinderEngine.angles(client, BaseFinderEngine.stablePoint(client, target))[1];
        BaseFinderEngine.glance(client, yaw, pitch, 12.0f);
        BaseFinderEngine.keepLine(client, false);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit != null && (hit.getBlockPos().equals((Object)lower) || hit.getBlockPos().equals((Object)upper))) {
            BaseFinderEngine.clearFront(client, hit.getBlockPos());
        }
    }

    private static void clearFront(Minecraft client, BlockPos pos) {
        if (pos.getY() < BaseFinderEngine.tunnelY()) {
            client.gameMode.stopDestroyBlock();
            breaking = null;
            return;
        }
        if (breaking == null || !breaking.equals((Object)pos)) {
            if (breaking != null) {
                client.gameMode.stopDestroyBlock();
            }
            breaking = pos.immutable();
            breakTicks = 0;
            breakFails = 0;
        }
        client.options.keyAttack.setDown(true);
        if (client.level.getBlockState(pos).isAir()) {
            return;
        }
        int crack = client.gameMode.getDestroyStage();
        if (crack >= 0) {
            breakStall = 0;
            breakFails = 0;
            return;
        }
        if (++breakStall < 35) {
            return;
        }
        breakStall = 0;
        client.gameMode.stopDestroyBlock();
        if (++breakFails >= 5) {
            BaseFinderEngine.markRegion(pos);
            breaking = null;
            BaseFinderEngine.clearPitchDown();
            goal = null;
            breakFails = 0;
        }
    }

    private static boolean laneBlock(Minecraft client, BlockHitResult hit) {
        if (hit == null || client.player == null) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        return BaseFinderEngine.laneColumn(client.player.blockPosition(), pos) && !BaseFinderEngine.passable(client, pos);
    }

    private static boolean solidColumnHit(Minecraft client, BlockHitResult hit, BlockPos lower, BlockPos upper) {
        if (hit == null) {
            return false;
        }
        BlockPos pos = hit.getBlockPos();
        if (!pos.equals((Object)lower) && !pos.equals((Object)upper)) {
            return false;
        }
        return !BaseFinderEngine.passable(client, pos);
    }

    private static void mine(Minecraft client, BlockPos pos, boolean regionAbort) {
        BlockPos feet;
        if (pos.getY() < BaseFinderEngine.tunnelY() || client.level.getBlockState(pos).isAir()) {
            return;
        }
        if (BaseFinderEngine.mushroom(client.level.getBlockState(pos))) {
            BaseFinderEngine.clearCap(client, pos);
            return;
        }
        if (breaking == null || !breaking.equals((Object)pos)) {
            breaking = pos.immutable();
            breakTicks = 0;
            breakFails = 0;
        }
        if (BaseFinderEngine.laneColumn(feet = client.player.blockPosition(), pos) || BaseFinderEngine.straightAhead(feet, pos)) {
            BaseFinderEngine.holdLane(client);
        } else {
            float[] angles = BaseFinderEngine.angles(client, BaseFinderEngine.stablePoint(client, pos));
            BaseFinderEngine.glance(client, angles[0], angles[1], 12.0f);
        }
        client.options.keyAttack.setDown(true);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)pos)) {
            breakStall = 0;
            if (regionAbort && client.player.horizontalCollision) {
                client.options.keyDown.setDown(true);
            }
            return;
        }
        if (!regionAbort || client.level.getBlockState(pos).isAir()) {
            return;
        }
        int crack = client.gameMode.getDestroyStage();
        if (crack >= 0) {
            breakStall = 0;
            breakFails = 0;
            return;
        }
        if (++breakStall < 35) {
            return;
        }
        breakStall = 0;
        client.gameMode.stopDestroyBlock();
        if (++breakFails >= 5) {
            BaseFinderEngine.markRegion(pos);
            breaking = null;
            goal = null;
            breakFails = 0;
        }
    }

    private static Vec3 stablePoint(Minecraft client, BlockPos pos) {
        BlockPos feet = client.player.blockPosition();
        int dx = pos.getX() - feet.getX();
        int dy = pos.getY() - feet.getY();
        int dz = pos.getZ() - feet.getZ();
        Direction face = dx != 0 && Math.abs(dx) >= Math.abs(dz) ? (dx > 0 ? Direction.WEST : Direction.EAST) : (dz != 0 ? (dz > 0 ? Direction.NORTH : Direction.SOUTH) : (dy > 0 ? Direction.DOWN : (dy < 0 ? Direction.UP : facing.getOpposite())));
        return new Vec3((double)pos.getX() + 0.5 + (double)face.getStepX() * 0.49, (double)pos.getY() + 0.5 + (double)face.getStepY() * 0.49, (double)pos.getZ() + 0.5 + (double)face.getStepZ() * 0.49);
    }

    private static BlockPos probeAir(Minecraft client, BlockPos feet) {
        BlockPos[] candidates;
        Direction back = facing.getOpposite();
        for (BlockPos candidate : candidates = new BlockPos[]{feet.relative(back), feet.relative(back, 2), feet.relative(facing)}) {
            if (candidate.equals((Object)feet) || candidate.equals((Object)feet.below()) || !BaseFinderEngine.supportedAir(client, candidate) || client.player.getBoundingBox().intersects(new AABB(candidate)) || !BaseFinderEngine.floorVisible(client, candidate)) continue;
            return candidate.immutable();
        }
        return null;
    }

    private static boolean supportedAir(Minecraft client, BlockPos pos) {
        BlockState here = client.level.getBlockState(pos);
        BlockState floor = client.level.getBlockState(pos.below());
        return here.isAir() && !floor.isAir() && floor.getFluidState().isEmpty();
    }

    private static boolean floorVisible(Minecraft client, BlockPos air) {
        BlockPos floor = air.below();
        if (!floor.relative(Direction.UP).equals((Object)air)) {
            return false;
        }
        Vec3 point = BaseFinderEngine.faceCenter(floor, Direction.UP);
        if (client.player.getEyePosition().distanceToSqr(point) > 20.25) {
            return false;
        }
        return BaseFinderEngine.seesFace(client, floor, Direction.UP, point);
    }

    private static void lockFloor(BlockPos air) {
        placePos = air.immutable();
        placeAgainst = air.below().immutable();
        placeSide = Direction.UP;
        placeTicks = 0;
    }

    private static boolean seesFace(Minecraft client, BlockPos block, Direction face, Vec3 point) {
        Vec3 eye = client.player.getEyePosition();
        Vec3 delta = point.subtract(eye);
        if (delta.lengthSqr() < 1.0E-4) {
            return true;
        }
        Vec3 end = eye.add(delta.normalize().scale(6.0));
        BlockHitResult hit = client.level.clip(new ClipContext(eye, end, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, (Entity)client.player));
        return hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals((Object)block) && hit.getDirection() == face;
    }

    private static Vec3 faceCenter(BlockPos block, Direction face) {
        double x = (double)block.getX() + 0.5;
        double y = (double)block.getY() + 0.5;
        double z = (double)block.getZ() + 0.5;
        double inset = 0.06;
        return switch (face) {
            default -> throw new MatchException(null, null);
            case Direction.UP -> new Vec3(x, (double)block.getY() + 1.0 - inset, z);
            case Direction.DOWN -> new Vec3(x, (double)block.getY() + inset, z);
            case Direction.NORTH -> new Vec3(x, y, (double)block.getZ() + inset);
            case Direction.SOUTH -> new Vec3(x, y, (double)block.getZ() + 1.0 - inset);
            case Direction.WEST -> new Vec3((double)block.getX() + inset, y, z);
            case Direction.EAST -> new Vec3((double)block.getX() + 1.0 - inset, y, z);
        };
    }

    private static void markRegion(BlockPos pos) {
        region.add(pos.immutable());
        region.add(pos.above().immutable());
        region.add(pos.below().immutable());
    }

    private static void walk(Minecraft client, BlockPos target) {
        Vec3 center = Vec3.atCenterOf((Vec3i)target);
        BlockPos feet = client.player.blockPosition();
        if (BaseFinderEngine.straightAhead(feet, target)) {
            BaseFinderEngine.holdLane(client);
            BlockHitResult hit = BaseFinderEngine.ray(client);
            float pitchGap = Math.abs(client.player.getXRot() - 17.0f);
            if (pitchGap < 4.0f && hit != null && hit.getBlockPos().getY() >= BaseFinderEngine.tunnelY() && BaseFinderEngine.laneColumn(feet, hit.getBlockPos()) && !BaseFinderEngine.passable(client, hit.getBlockPos())) {
                client.options.keyAttack.setDown(true);
            }
            BaseFinderEngine.keepLine(client, true);
        } else if (!goalChangesLateral) {
            BaseFinderEngine.glance(client, BaseFinderEngine.yawOf(facing), 17.0f, 12.0f);
            BaseFinderEngine.strafeToward(client, target);
        } else {
            float[] angles = BaseFinderEngine.angles(client, new Vec3(center.x, client.player.getEyeY(), center.z));
            BaseFinderEngine.glance(client, angles[0], 0.0f, 10.0f);
            if (Math.abs(Mth.wrapDegrees((float)(angles[0] - client.player.getYRot()))) > 25.0f) {
                return;
            }
            BlockHitResult live = BaseFinderEngine.ray(client);
            if (live != null && live.getBlockPos().getY() >= BaseFinderEngine.tunnelY() && !BaseFinderEngine.passable(client, live.getBlockPos())) {
                client.options.keyAttack.setDown(true);
            }
        }
        double dx = center.x - client.player.getX();
        double dz = center.z - client.player.getZ();
        if (!BaseFinderEngine.straightAhead(feet, target) && (dx * dx + dz * dz > 0.04 || client.player.getBlockY() != target.getY())) {
            client.options.keyUp.setDown(true);
            if (target.getY() < client.player.getBlockY()) {
                client.options.keyShift.setDown(true);
            }
        }
    }

    private static void holdLane(Minecraft client) {
        BaseFinderCam.hold(client.player, BaseFinderEngine.yawOf(facing), 17.0f);
    }

    private static void strafeToward(Minecraft client, BlockPos target) {
        Direction right = facing.getClockWise();
        int dx = target.getX() - client.player.getBlockX();
        int dz = target.getZ() - client.player.getBlockZ();
        int side = dx * right.getStepX() + dz * right.getStepZ();
        if (side > 0) {
            client.options.keyRight.setDown(true);
        } else if (side < 0) {
            client.options.keyLeft.setDown(true);
        }
    }

    private static boolean straightAhead(BlockPos feet, BlockPos target) {
        if (target.getY() != feet.getY()) {
            return false;
        }
        if (facing.getAxis() == Direction.Axis.X) {
            return target.getZ() == feet.getZ() && Integer.signum(target.getX() - feet.getX()) == facing.getStepX();
        }
        return target.getX() == feet.getX() && Integer.signum(target.getZ() - feet.getZ()) == facing.getStepZ();
    }

    private static boolean laneColumn(BlockPos feet, BlockPos pos) {
        if (pos.getY() != feet.getY() && pos.getY() != feet.getY() + 1) {
            return false;
        }
        if (facing.getAxis() == Direction.Axis.X) {
            return pos.getZ() == feet.getZ() && Integer.signum(pos.getX() - feet.getX()) == facing.getStepX();
        }
        return pos.getX() == feet.getX() && Integer.signum(pos.getZ() - feet.getZ()) == facing.getStepZ();
    }

    private static void keepLine(Minecraft client, boolean forward) {
        BlockPos feet = client.player.blockPosition();
        double ox = client.player.getX() - ((double)feet.getX() + 0.5);
        double oz = client.player.getZ() - ((double)feet.getZ() + 0.5);
        Direction right = facing.getClockWise();
        double side = ox * (double)right.getStepX() + oz * (double)right.getStepZ();
        if (side > 0.2) {
            client.options.keyLeft.setDown(true);
        } else if (side < -0.2) {
            client.options.keyRight.setDown(true);
        }
        if (forward) {
            client.options.keyUp.setDown(true);
        }
    }

    private static boolean arrived(Minecraft client, BlockPos target) {
        double dx = client.player.getX() - (double)target.getX();
        double dz = client.player.getZ() - (double)target.getZ();
        return client.player.getBlockX() == target.getX() && client.player.getBlockY() == target.getY() && client.player.getBlockZ() == target.getZ() && dx > 0.2 && dx < 0.8 && dz > 0.2 && dz < 0.8;
    }

    private static boolean startProbe(Minecraft client) {
        BaseFinderEngine.ensureOffhand(client);
        if (BaseFinderEngine.countOre(client) <= 0) {
            BaseFinderEngine.stop(client, "\u041d\u0435\u0442\u0443 \u0440\u0443\u0434\u044b");
            return true;
        }
        client.options.keyAttack.setDown(false);
        BlockPos spot = BaseFinderEngine.probeAir(client, client.player.blockPosition());
        if (spot == null) {
            workTicks = 160;
            placePos = null;
            placeAgainst = null;
            placeSide = null;
            placeTicks = 0;
            return false;
        }
        BaseFinderEngine.lockFloor(spot);
        oreBefore = BaseFinderEngine.countOre(client);
        phase = Phase.PLACE;
        probeWait = 0;
        client.gameMode.stopDestroyBlock();
        BaseFinderEngine.clearPitchDown();
        return true;
    }

    private static void tickPlace(Minecraft client) {
        client.options.keyAttack.setDown(false);
        if (client.player.getBlockY() != BaseFinderEngine.tunnelY()) {
            BaseFinderEngine.abortPlace(client);
            return;
        }
        if (placePos == null || placeAgainst == null || placeSide == null) {
            BaseFinderEngine.abortPlace(client);
            return;
        }
        if (++placeTicks > 30) {
            BaseFinderEngine.abortPlace(client);
            return;
        }
        if (placePos.equals((Object)client.player.blockPosition()) || client.player.getBoundingBox().intersects(new AABB(placePos))) {
            BaseFinderEngine.abortPlace(client);
            return;
        }
        if (!client.level.getBlockState(placePos).isAir() || !placeAgainst.relative(placeSide).equals((Object)placePos)) {
            BaseFinderEngine.abortPlace(client);
            return;
        }
        if (!client.player.getOffhandItem().is(BaseFinderEngine.oreItem())) {
            BaseFinderEngine.ensureOffhand(client);
            return;
        }
        Vec3 point = BaseFinderEngine.faceCenter(placeAgainst, placeSide);
        float[] angles = BaseFinderEngine.angles(client, point);
        BaseFinderEngine.glance(client, angles[0], angles[1], 12.0f);
        float yawGap = Math.abs(Mth.wrapDegrees((float)(angles[0] - client.player.getYRot())));
        float pitchGap = Math.abs(angles[1] - client.player.getXRot());
        if (yawGap > 1.2f || pitchGap > 1.2f) {
            return;
        }
        if (!BaseFinderEngine.seesFace(client, placeAgainst, placeSide, point)) {
            return;
        }
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)placeAgainst) || hit.getDirection() != placeSide) {
            return;
        }
        if (!hit.getBlockPos().relative(hit.getDirection()).equals((Object)placePos)) {
            return;
        }
        client.options.keyAttack.setDown(false);
        client.gameMode.useItemOn(client.player, InteractionHand.OFF_HAND, hit);
        client.player.swing(InteractionHand.OFF_HAND);
        phase = Phase.PLACE_WAIT;
        probeWait = 0;
        placeAgainst = null;
        placeSide = null;
        placeTicks = 0;
    }

    private static void abortPlace(Minecraft client) {
        placePos = null;
        placeAgainst = null;
        placeSide = null;
        placeTicks = 0;
        phase = Phase.DIG;
        BaseFinderEngine.glance(client, BaseFinderEngine.yawOf(facing), 17.0f, 12.0f);
    }

    private static void tickPlaceWait(Minecraft client) {
        if (++probeWait < 12) {
            return;
        }
        boolean placed = client.level.getBlockState(placePos).is(BaseFinderEngine.oreBlock());
        if (BaseFinderEngine.foreignRegion()) {
            BaseFinderEngine.alertRegion(client);
        }
        if (placed) {
            breaking = null;
            breakTicks = 0;
            phase = Phase.PICKUP;
            probeWait = 0;
            placeAgainst = null;
            placeSide = null;
            placeTicks = 0;
            return;
        }
        BaseFinderEngine.abortPlace(client);
    }

    private static void tickPickup(Minecraft client) {
        if (client.player.getBlockY() != BaseFinderEngine.tunnelY()) {
            placePos = null;
            phase = Phase.DIG;
            return;
        }
        if (placePos != null && !client.level.getBlockState(placePos).isAir()) {
            BaseFinderEngine.mine(client, placePos, false);
            if (++probeWait > 200) {
                BaseFinderEngine.say("\u0420\u0443\u0434\u0430 \u043d\u0435 \u0441\u043b\u043e\u043c\u0430\u043b\u0430\u0441\u044c");
                placePos = null;
                phase = Phase.DIG;
            }
            return;
        }
        ++probeWait;
        Item ore = BaseFinderEngine.oreItem();
        ItemEntity drop = BaseFinderEngine.nearestDrop(client, ore);
        if (BaseFinderEngine.countOre(client) >= oreBefore) {
            placePos = null;
            phase = Phase.DIG;
            return;
        }
        if (drop != null) {
            Vec3 pos = drop.position();
            float[] angles = BaseFinderEngine.angles(client, pos);
            BaseFinderEngine.glance(client, angles[0], angles[1], 12.0f);
            float yawGap = Math.abs(Mth.wrapDegrees((float)(angles[0] - client.player.getYRot())));
            if (client.player.distanceToSqr((Entity)drop) > 1.0 && yawGap < 20.0f) {
                client.options.keyUp.setDown(true);
            }
        }
        if (probeWait > 80) {
            BaseFinderEngine.say("\u0420\u0443\u0434\u0430 \u043d\u0435 \u043f\u043e\u0434\u043e\u0431\u0440\u0430\u043b\u0430\u0441\u044c");
            placePos = null;
            phase = Phase.DIG;
            if (BaseFinderEngine.countOre(client) <= 0) {
                BaseFinderEngine.stop(client, "\u041d\u0435\u0442\u0443 \u0440\u0443\u0434\u044b");
            }
        }
    }

    private static String regionPhrase() {
        String phrase = BaseFinderConfig.intersectPhrase;
        return phrase == null || phrase.isBlank() ? "\u0412\u0430\u0448 \u0440\u0435\u0433\u0438\u043e\u043d \u043f\u0435\u0440\u0435\u0441\u0435\u043a\u0430\u0435\u0442\u0441\u044f \u0441 \u0447\u0443\u0436\u0438\u043c" : phrase;
    }

    private static boolean foreignRegion() {
        return BaseFinderChat.hit(BaseFinderEngine.regionPhrase(), 2500L) || BaseFinderChat.hit("\u0437\u0434\u0435\u0441\u044c \u0443\u0436\u0435 \u043f\u0435\u0440\u0435\u0441\u0435\u043a\u0430\u0435\u0442\u0441\u044f", 2500L);
    }

    private static void alertRegion(Minecraft client) {
        BlockPos pos = client.player.blockPosition();
        String anarchy = BaseFinderScore.read(client);
        if (lastRegionAlert != null && lastRegionAlert.distSqr((Vec3i)pos) < 1600.0 && anarchy.equals(lastRegionScoreLabel)) {
            return;
        }
        lastRegionAlert = pos.immutable();
        lastRegionScoreLabel = anarchy;
        BaseFinderScan.notifyText("\u0420\u0435\u0433\u0438\u043e\u043d\n" + anarchy + "\n\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b: " + pos.getX() + " " + pos.getY() + " " + pos.getZ());
    }

    private static boolean needsFood(Minecraft client) {
        return client.player.getFoodData().getSaturationLevel() <= (float)BaseFinderConfig.eatSaturation;
    }

    private static boolean beginDrink(Minecraft client) {
        int slot = BaseFinderEngine.findPotion(client);
        if (slot < 0) {
            return false;
        }
        pickSlot = client.player.getInventory().getSelectedSlot();
        foodSourceSlot = slot;
        eatSwapped = false;
        if (slot >= 0 && slot < 9) {
            client.player.getInventory().setSelectedSlot(slot);
            eatSlot = slot;
        } else {
            BaseFinderEngine.moveToSelected(client, slot);
            eatSwapped = true;
            eatSlot = pickSlot;
            if (slot == 40) {
                foodSourceSlot = 45;
            }
            client.player.getInventory().setSelectedSlot(pickSlot);
        }
        phase = Phase.EAT;
        eatPause = 0;
        eatClicked = false;
        eatReleaseAt = 0L;
        BaseFinderEngine.clearPitchDown();
        wasUsing = false;
        probeWait = 0;
        workTicks = 0;
        client.gameMode.stopDestroyBlock();
        return true;
    }

    private static int findPotion(Minecraft client) {
        boolean wantSpeed;
        boolean wantInvis = Boolean.TRUE.equals(BaseFinderConfig.drinkInvis) && !BaseFinderEngine.hasFreshEffect(client, (Holder<MobEffect>)MobEffects.INVISIBILITY);
        boolean bl = wantSpeed = Boolean.TRUE.equals(BaseFinderConfig.drinkSpeed) && !BaseFinderEngine.hasFreshEffect(client, (Holder<MobEffect>)MobEffects.SPEED);
        if (!wantInvis && !wantSpeed) {
            return -1;
        }
        int speedSlot = -1;
        int offhand = 40;
        ItemStack off = client.player.getOffhandItem();
        if (wantInvis && BaseFinderEngine.potionHas(off, (Holder<MobEffect>)MobEffects.INVISIBILITY)) {
            return offhand;
        }
        if (wantSpeed && BaseFinderEngine.potionHas(off, (Holder<MobEffect>)MobEffects.SPEED)) {
            speedSlot = offhand;
        }
        for (int slot = 0; slot < 36; ++slot) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            if (wantInvis && BaseFinderEngine.potionHas(stack, (Holder<MobEffect>)MobEffects.INVISIBILITY)) {
                return slot;
            }
            if (!wantSpeed || speedSlot >= 0 || !BaseFinderEngine.potionHas(stack, (Holder<MobEffect>)MobEffects.SPEED)) continue;
            speedSlot = slot;
        }
        return wantSpeed ? speedSlot : -1;
    }

    private static boolean hasFreshEffect(Minecraft client, Holder<MobEffect> effect) {
        MobEffectInstance active = client.player.getEffect(effect);
        return active != null && active.getDuration() > 60;
    }

    private static boolean potionHas(ItemStack stack, Holder<MobEffect> effect) {
        if (stack.isEmpty() || !stack.is(Items.POTION)) {
            return false;
        }
        PotionContents contents = (PotionContents)stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return false;
        }
        for (MobEffectInstance instance : contents.getAllEffects()) {
            if (!instance.getEffect().is(effect)) continue;
            return true;
        }
        return false;
    }

    private static boolean beginEat(Minecraft client) {
        int slot = BaseFinderEngine.findFood(client);
        if (slot < 0) {
            if (!foodWarned && ++noFoodCooldown > 20) {
                foodWarned = true;
                BaseFinderEngine.say("\u041d\u0435\u0442\u0443 \u0435\u0434\u044b");
            }
            return false;
        }
        noFoodCooldown = 0;
        foodWarned = false;
        pickSlot = client.player.getInventory().getSelectedSlot();
        foodSourceSlot = slot;
        eatSwapped = false;
        if (slot >= 0 && slot < 9) {
            client.player.getInventory().setSelectedSlot(slot);
            eatSlot = slot;
        } else {
            BaseFinderEngine.moveToSelected(client, slot);
            eatSwapped = true;
            eatSlot = pickSlot;
            if (slot == 40) {
                foodSourceSlot = 45;
            }
            client.player.getInventory().setSelectedSlot(pickSlot);
        }
        phase = Phase.EAT;
        eatPause = 0;
        eatClicked = false;
        eatReleaseAt = 0L;
        BaseFinderEngine.clearPitchDown();
        wasUsing = false;
        probeWait = 0;
        workTicks = 0;
        client.gameMode.stopDestroyBlock();
        return true;
    }

    private static void tickEat(Minecraft client) {
        float yaw = BaseFinderEngine.yawOf(facing);
        if (!eatClicked) {
            BaseFinderEngine.glance(client, yaw, 90.0f, 12.0f);
            if (Math.abs(client.player.getXRot() - 90.0f) > 2.5f) {
                return;
            }
            client.player.getInventory().setSelectedSlot(eatSlot);
            client.options.keyUse.setDown(true);
            client.gameMode.useItem((Player)client.player, InteractionHand.MAIN_HAND);
            eatClicked = true;
            return;
        }
        if (eatReleaseAt == 0L) {
            BaseFinderEngine.glance(client, yaw, 90.0f, 12.0f);
            client.player.getInventory().setSelectedSlot(eatSlot);
            client.options.keyUse.setDown(true);
            boolean using = client.player.isUsingItem();
            if (using) {
                wasUsing = true;
                return;
            }
            if (!wasUsing && ++probeWait < 8) {
                client.gameMode.useItem((Player)client.player, InteractionHand.MAIN_HAND);
                return;
            }
            client.options.keyUse.setDown(false);
            eatReleaseAt = System.currentTimeMillis() + 60L;
            return;
        }
        client.options.keyUse.setDown(false);
        if (System.currentTimeMillis() < eatReleaseAt) {
            BaseFinderEngine.glance(client, yaw, 90.0f, 12.0f);
            return;
        }
        BaseFinderEngine.glance(client, yaw, 17.0f, 12.0f);
        if (Math.abs(client.player.getXRot() - 17.0f) > 2.5f) {
            return;
        }
        BaseFinderEngine.finishEat(client);
    }

    private static void finishEat(Minecraft client) {
        if (eatSwapped) {
            client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId, foodSourceSlot, pickSlot, ClickType.SWAP, (Player)client.player);
        }
        client.player.getInventory().setSelectedSlot(pickSlot);
        phase = Phase.DIG;
        wasUsing = false;
        eatClicked = false;
        eatReleaseAt = 0L;
        workTicks = 0;
    }

    private static int findFood(Minecraft client) {
        int offhand;
        boolean full = client.player.getFoodData().getFoodLevel() >= 20;
        int n = offhand = BaseFinderEngine.foodSlot(client.player.getOffhandItem(), full) ? 40 : -1;
        if (offhand >= 0 && !client.player.getOffhandItem().is(BaseFinderEngine.oreItem())) {
            return offhand;
        }
        for (int slot = 0; slot < 36; ++slot) {
            if (!BaseFinderEngine.foodSlot(client.player.getInventory().getItem(slot), full)) continue;
            return slot;
        }
        return offhand;
    }

    private static boolean foodSlot(ItemStack stack, boolean fullHunger) {
        if (stack.isEmpty() || stack.is(Items.CHORUS_FRUIT) || stack.is(BaseFinderEngine.oreItem())) {
            return false;
        }
        FoodProperties food = (FoodProperties)stack.get(DataComponents.FOOD);
        if (food == null) {
            return false;
        }
        return !fullHunger || food.canAlwaysEat();
    }

    private static boolean hasPickaxe(Minecraft client) {
        return BaseFinderEngine.findPickaxe(client) >= 0;
    }

    private static boolean ensurePickaxe(Minecraft client) {
        if (offhandCooldown > 0) {
            --offhandCooldown;
            return client.player.getMainHandItem().is(ItemTags.PICKAXES);
        }
        if (client.player.getMainHandItem().is(ItemTags.PICKAXES)) {
            return true;
        }
        int slot = BaseFinderEngine.findPickaxe(client);
        if (slot < 0) {
            return false;
        }
        BaseFinderEngine.moveToSelected(client, slot);
        offhandCooldown = 3;
        return true;
    }

    private static int findPickaxe(Minecraft client) {
        for (int slot = 0; slot < 36; ++slot) {
            if (!client.player.getInventory().getItem(slot).is(ItemTags.PICKAXES)) continue;
            return slot;
        }
        if (client.player.getOffhandItem().is(ItemTags.PICKAXES)) {
            return 40;
        }
        return -1;
    }

    private static void moveToSelected(Minecraft client, int slot) {
        int selected = client.player.getInventory().getSelectedSlot();
        if (slot == selected) {
            return;
        }
        if (slot >= 0 && slot < 9) {
            client.player.getInventory().setSelectedSlot(slot);
            return;
        }
        int handlerSlot = slot == 40 ? 45 : slot;
        client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId, handlerSlot, selected, ClickType.SWAP, (Player)client.player);
    }

    private static void ensureOffhand(Minecraft client) {
        if (offhandCooldown > 0) {
            return;
        }
        Item ore = BaseFinderEngine.oreItem();
        if (client.player.getOffhandItem().is(ore)) {
            return;
        }
        int slot = BaseFinderEngine.findOreSlot(client);
        if (slot < 0) {
            return;
        }
        if (slot == client.player.getInventory().getSelectedSlot() && client.player.getMainHandItem().is(ore)) {
            int other = BaseFinderEngine.findOreSlotExcept(client, slot);
            if (other < 0) {
                return;
            }
            slot = other;
        }
        int handlerSlot = slot < 9 ? 36 + slot : slot;
        client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId, handlerSlot, 40, ClickType.SWAP, (Player)client.player);
        offhandCooldown = 4;
    }

    private static int findOreSlot(Minecraft client) {
        return BaseFinderEngine.findOreSlotExcept(client, -1);
    }

    private static int findOreSlotExcept(Minecraft client, int skip) {
        Item ore = BaseFinderEngine.oreItem();
        for (int slot = 0; slot < 36; ++slot) {
            if (slot == skip || !client.player.getInventory().getItem(slot).is(ore)) continue;
            return slot;
        }
        return -1;
    }

    private static int countOre(Minecraft client) {
        Item ore = BaseFinderEngine.oreItem();
        int count = client.player.getOffhandItem().is(ore) ? client.player.getOffhandItem().getCount() : 0;
        for (int slot = 0; slot < 36; ++slot) {
            ItemStack stack = client.player.getInventory().getItem(slot);
            if (!stack.is(ore)) continue;
            count += stack.getCount();
        }
        return count;
    }

    private static Item oreItem() {
        return BaseFinderConfig.emerald ? Items.EMERALD_ORE : Items.DIAMOND_ORE;
    }

    private static Block oreBlock() {
        return BaseFinderConfig.emerald ? Blocks.EMERALD_ORE : Blocks.DIAMOND_ORE;
    }

    private static ItemEntity nearestDrop(Minecraft client, Item item) {
        AABB box = client.player.getBoundingBox().inflate(8.0);
        ItemEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (ItemEntity entity2 : client.level.getEntitiesOfClass(ItemEntity.class, box, entity -> entity.getItem().is(item))) {
            double distance = client.player.distanceToSqr((Entity)entity2);
            if (!(distance < bestDistance)) continue;
            bestDistance = distance;
            best = entity2;
        }
        return best;
    }

    private static boolean lowDurability(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) {
            return false;
        }
        int left = stack.getMaxDamage() - stack.getDamageValue();
        float percent = (float)left * 100.0f / (float)stack.getMaxDamage();
        return percent <= (float)BaseFinderConfig.durabilityPercent;
    }

    private static ItemStack heldPickaxe(Minecraft client) {
        ItemStack main = client.player.getMainHandItem();
        if (main.is(ItemTags.PICKAXES)) {
            return main;
        }
        int slot = BaseFinderEngine.findPickaxe(client);
        if (slot == 40) {
            return client.player.getOffhandItem();
        }
        if (slot >= 0) {
            return client.player.getInventory().getItem(slot);
        }
        return ItemStack.EMPTY;
    }

    private static boolean hasSilkTouch(ItemStack stack) {
        ItemEnchantments enchants = (ItemEnchantments)stack.get(DataComponents.ENCHANTMENTS);
        if (enchants == null) {
            return false;
        }
        for (Holder enchantment : enchants.keySet()) {
            if (!enchantment.is(Enchantments.SILK_TOUCH)) continue;
            return true;
        }
        return false;
    }

    private static void warnDurability(Minecraft client) {
        client.player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(), 1.0f, 1.2f);
        BaseFinderEngine.say("\u041a\u0438\u0440\u043a\u0430 \u0441 \u043c\u0430\u043b\u0435\u043d\u044c\u043a\u043e\u0439 \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c\u044e");
    }

    private static BlockHitResult ray(Minecraft client) {
        return BaseFinderEngine.rayAt(client, client.player.getYRot(), client.player.getXRot());
    }

    private static BlockHitResult rayAt(Minecraft client, float yaw, float pitch) {
        Vec3 end;
        Vec3 eye = client.player.getEyePosition();
        BlockHitResult hit = client.level.clip(new ClipContext(eye, end = eye.add(BaseFinderEngine.rotationVector(pitch, yaw).scale(5.0)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, (Entity)client.player));
        if (hit.getType() != HitResult.Type.BLOCK) {
            return null;
        }
        return hit;
    }

    private static Vec3 rotationVector(float pitch, float yaw) {
        float pitchRad = pitch * ((float)Math.PI / 180);
        float yawRad = -yaw * ((float)Math.PI / 180);
        float cosYaw = Mth.cos((double)yawRad);
        float sinYaw = Mth.sin((double)yawRad);
        float cosPitch = Mth.cos((double)pitchRad);
        float sinPitch = Mth.sin((double)pitchRad);
        return new Vec3((double)(sinYaw * cosPitch), (double)(-sinPitch), (double)(cosYaw * cosPitch));
    }

    private static float[] angles(Minecraft client, Vec3 target) {
        Vec3 eye = client.player.getEyePosition();
        double dx = target.x - eye.x;
        double dy = target.y - eye.y;
        double dz = target.z - eye.z;
        float yaw = (float)Math.toDegrees(Math.atan2(dz, dx)) - 90.0f;
        float pitch = (float)(-Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))));
        return new float[]{yaw, Mth.clamp((float)pitch, (float)-90.0f, (float)90.0f)};
    }

    private static void glance(Minecraft client, float targetYaw, float targetPitch, float step) {
        BaseFinderCam.look(client.player, targetYaw, targetPitch);
    }

    private static Direction cardinal(float yaw) {
        float wrapped = Mth.wrapDegrees((float)yaw);
        if (wrapped >= -45.0f && wrapped < 45.0f) {
            return Direction.SOUTH;
        }
        if (wrapped >= 45.0f && wrapped < 135.0f) {
            return Direction.WEST;
        }
        if (wrapped >= -135.0f && wrapped < -45.0f) {
            return Direction.EAST;
        }
        return Direction.NORTH;
    }

    private static float yawOf(Direction direction) {
        return switch (direction) {
            case Direction.SOUTH -> 0.0f;
            case Direction.WEST -> 90.0f;
            case Direction.EAST -> -90.0f;
            default -> 180.0f;
        };
    }

    private static String facingName(Direction direction) {
        return switch (direction) {
            case Direction.NORTH -> "\u0441\u0435\u0432\u0435\u0440";
            case Direction.SOUTH -> "\u044e\u0433";
            case Direction.WEST -> "\u0437\u0430\u043f\u0430\u0434";
            case Direction.EAST -> "\u0432\u043e\u0441\u0442\u043e\u043a";
            default -> direction.getSerializedName();
        };
    }

    private static boolean needsFloor(Minecraft client, BlockPos feetCell) {
        return client.level.getBlockState(feetCell.below()).isAir();
    }

    private static boolean climbingPlace(Minecraft client, BlockPos feet) {
        if (client.player.onGround() || feet.getY() > BaseFinderEngine.tunnelY()) {
            return false;
        }
        BlockPos hole = feet.below();
        return client.level.getBlockState(hole).getFluidState().isEmpty() && BaseFinderEngine.pillarSpace(client, hole) && BaseFinderEngine.solidSupport(client, hole.below());
    }

    private static void stepUp(Minecraft client, BlockPos feet) {
        BlockPos junk;
        goal = null;
        float yaw = BaseFinderEngine.yawOf(facing);
        if (!client.player.onGround()) {
            client.gameMode.stopDestroyBlock();
            breaking = null;
            BlockPos base = standLock != null ? standLock : client.player.blockPosition();
            BlockPos hole = new BlockPos(base.getX(), client.player.getBlockY() - 1, base.getZ());
            BaseFinderCam.hold(client.player, yaw, 90.0f);
            if (client.player.getBoundingBox().minY >= (double)hole.getY() + 1.0 && BaseFinderEngine.pillarSpace(client, hole) && BaseFinderEngine.solidSupport(client, hole.below())) {
                BaseFinderEngine.startStack(client, hole);
            }
            return;
        }
        feet = BaseFinderEngine.standOn(client);
        if (pillarFromY != Integer.MIN_VALUE && feet.getY() > pillarFromY) {
            pillarFromY = Integer.MIN_VALUE;
            upWait = 0;
        }
        if ((junk = BaseFinderEngine.clutterInWay(client, client.player.blockPosition())) != null) {
            BaseFinderEngine.clearClutter(client, junk, yaw);
            return;
        }
        if ((BaseFinderEngine.straddles(client) || !BaseFinderEngine.onBlockCenter(client, feet)) && BaseFinderEngine.centerOpen(client, feet)) {
            client.gameMode.stopDestroyBlock();
            breaking = null;
            BaseFinderCam.hold(client.player, yaw, 17.0f);
            BaseFinderEngine.moveToCenter(client, feet, true);
            if (BaseFinderEngine.straddles(client)) {
                BaseFinderEngine.nudgeTo(client, feet);
            }
            return;
        }
        BlockPos clog = BaseFinderEngine.ceilingAbove(client, feet);
        if (clog != null) {
            BaseFinderEngine.overheadWork(client, clog, yaw);
            return;
        }
        BaseFinderEngine.clearCeiling();
        client.gameMode.stopDestroyBlock();
        breaking = null;
        if (Math.hypot(client.player.getDeltaMovement().x, client.player.getDeltaMovement().z) > 0.03) {
            BaseFinderCam.hold(client.player, yaw, 17.0f);
            return;
        }
        if (pillarFromY == feet.getY()) {
            BlockPos roof = feet.above(2);
            if (!BaseFinderEngine.passable(client, roof) && !BaseFinderEngine.soft(client.level.getBlockState(roof))) {
                BaseFinderEngine.overheadWork(client, roof, yaw);
                return;
            }
            if (++upWait < 3) {
                BaseFinderCam.hold(client.player, yaw, 90.0f);
                return;
            }
            upWait = 0;
            pillarFromY = Integer.MIN_VALUE;
        }
        if (!BaseFinderEngine.solidSupport(client, feet.below())) {
            BaseFinderCam.hold(client.player, yaw, 17.0f);
            return;
        }
        BaseFinderCam.hold(client.player, yaw, 90.0f);
        if (client.player.getXRot() < 80.0f) {
            return;
        }
        pillarFromY = feet.getY();
        client.options.keyJump.setDown(true);
    }

    private static void stepDown(Minecraft client, BlockPos feet) {
        goal = null;
        float yaw = BaseFinderEngine.yawOf(facing);
        BaseFinderCam.hold(client.player, yaw, 90.0f);
        feet = BaseFinderEngine.standOn(client);
        if (BaseFinderEngine.straddles(client) || !BaseFinderEngine.onBlockCenter(client, feet)) {
            client.gameMode.stopDestroyBlock();
            breaking = null;
            if (client.player.onGround() || client.player.getDeltaMovement().y >= -0.08) {
                BaseFinderEngine.moveToCenter(client, feet);
                BaseFinderEngine.nudgeTo(client, feet);
            }
            return;
        }
        client.options.keyShift.setDown(true);
        if (client.player.getXRot() < 85.0f) {
            return;
        }
        BlockPos under = feet.below();
        if (under.getY() < BaseFinderEngine.tunnelY() || BaseFinderEngine.soft(client.level.getBlockState(under)) || !BaseFinderEngine.solidSupport(client, under.below())) {
            client.gameMode.stopDestroyBlock();
            breaking = null;
            return;
        }
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)under)) {
            return;
        }
        BaseFinderEngine.holdCarve(client, under);
    }

    private static BlockPos ceilingAbove(Minecraft client, BlockPos feet) {
        BlockPos head = feet.above();
        if (!BaseFinderEngine.passable(client, head) && !BaseFinderEngine.soft(client.level.getBlockState(head))) {
            return head;
        }
        BlockPos roof = feet.above(2);
        if (!BaseFinderEngine.passable(client, roof) && !BaseFinderEngine.soft(client.level.getBlockState(roof))) {
            return roof;
        }
        return null;
    }

    private static void aimedWork(Minecraft client, BlockPos pos, float yaw) {
        float pitch = BaseFinderEngine.angles(client, Vec3.atCenterOf((Vec3i)pos))[1];
        BaseFinderCam.hold(client.player, yaw, pitch);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)pos)) {
            return;
        }
        BaseFinderEngine.holdCarve(client, pos);
    }

    private static void overheadWork(Minecraft client, BlockPos pos, float yaw) {
        BaseFinderCam.hold(client.player, yaw, -90.0f);
        if (client.player.getXRot() > -70.0f) {
            return;
        }
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)pos)) {
            return;
        }
        BaseFinderEngine.holdCarve(client, pos);
    }

    private static void holdCarve(Minecraft client, BlockPos pos) {
        if (breaking == null || !breaking.equals((Object)pos)) {
            if (breaking != null) {
                client.gameMode.stopDestroyBlock();
            }
            breaking = pos.immutable();
            breakTicks = 0;
            breakFails = 0;
        }
        client.options.keyAttack.setDown(true);
    }

    private static boolean onBlockCenter(Minecraft client, BlockPos feet) {
        return Math.abs(BaseFinderEngine.stanceAlong(client, feet)) <= 0.12 && Math.abs(BaseFinderEngine.stanceSide(client, feet)) <= 0.12;
    }

    private static boolean centerOpen(Minecraft client, BlockPos feet) {
        double along = BaseFinderEngine.stanceAlong(client, feet);
        double side = BaseFinderEngine.stanceSide(client, feet);
        Direction right = facing.getClockWise();
        if (along > 0.12 && !BaseFinderEngine.stepBlocked(client, facing.getOpposite())) {
            return true;
        }
        if (along < -0.12 && !BaseFinderEngine.stepBlocked(client, facing)) {
            return true;
        }
        if (side > 0.12 && !BaseFinderEngine.stepBlocked(client, right.getOpposite())) {
            return true;
        }
        return side < -0.12 && !BaseFinderEngine.stepBlocked(client, right);
    }

    private static BlockPos standOn(Minecraft client) {
        double dz;
        double dx;
        double x = client.player.getX();
        double z = client.player.getZ();
        int y = client.player.getBlockY();
        if (standLock != null && standLock.getY() == y && (dx = x - ((double)standLock.getX() + 0.5)) * dx + (dz = z - ((double)standLock.getZ() + 0.5)) * dz <= 1.0) {
            return standLock;
        }
        int minX = Mth.floor((double)(x - 0.3));
        int maxX = Mth.floor((double)(x + 0.3));
        int minZ = Mth.floor((double)(z - 0.3));
        int maxZ = Mth.floor((double)(z + 0.3));
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int bx = minX; bx <= maxX; ++bx) {
            for (int bz = minZ; bz <= maxZ; ++bz) {
                BlockPos pos = new BlockPos(bx, y, bz);
                if (!BaseFinderEngine.solidSupport(client, pos.below())) continue;
                double dx2 = x - ((double)bx + 0.5);
                double dz2 = z - ((double)bz + 0.5);
                double d = dx2 * dx2 + dz2 * dz2;
                if (best != null && !(d < bestD - 1.0E-4) && (!(Math.abs(d - bestD) <= 1.0E-4) || bx >= best.getX() && (bx != best.getX() || bz >= best.getZ()))) continue;
                best = pos;
                bestD = d;
            }
        }
        if (best == null) {
            best = client.player.blockPosition();
        }
        standLock = best.immutable();
        return standLock;
    }

    private static boolean straddles(Minecraft client) {
        double x = client.player.getX();
        double z = client.player.getZ();
        int minX = Mth.floor((double)(x - 0.3));
        int maxX = Mth.floor((double)(x + 0.3));
        int minZ = Mth.floor((double)(z - 0.3));
        int maxZ = Mth.floor((double)(z + 0.3));
        return minX != maxX || minZ != maxZ;
    }

    private static void nudgeTo(Minecraft client, BlockPos feet) {
        double dx = (double)feet.getX() + 0.5 - client.player.getX();
        double dz = (double)feet.getZ() + 0.5 - client.player.getZ();
        if (dx > 0.02 && BaseFinderEngine.stepBlocked(client, Direction.EAST)) {
            dx = 0.0;
        } else if (dx < -0.02 && BaseFinderEngine.stepBlocked(client, Direction.WEST)) {
            dx = 0.0;
        }
        if (dz > 0.02 && BaseFinderEngine.stepBlocked(client, Direction.SOUTH)) {
            dz = 0.0;
        } else if (dz < -0.02 && BaseFinderEngine.stepBlocked(client, Direction.NORTH)) {
            dz = 0.0;
        }
        double dist = Math.hypot(dx, dz);
        if (dist < 0.02) {
            return;
        }
        double speed = Math.min(0.06, dist);
        client.player.setDeltaMovement(dx / dist * speed, client.player.getDeltaMovement().y, dz / dist * speed);
    }

    private static boolean stepBlocked(Minecraft client, Direction direction) {
        BlockPos pos = client.player.blockPosition().relative(direction);
        return !BaseFinderEngine.passable(client, pos) || !BaseFinderEngine.passable(client, pos.above());
    }

    private static void moveToCenter(Minecraft client, BlockPos feet) {
        BaseFinderEngine.moveToCenter(client, feet, false);
    }

    private static void moveToCenter(Minecraft client, BlockPos feet, boolean avoidWalls) {
        double along = BaseFinderEngine.stanceAlong(client, feet);
        double side = BaseFinderEngine.stanceSide(client, feet);
        if (along > 0.1) {
            if (!avoidWalls || !BaseFinderEngine.stepBlocked(client, facing.getOpposite())) {
                client.options.keyDown.setDown(true);
            }
        } else if (!(!(along < -0.1) || avoidWalls && BaseFinderEngine.stepBlocked(client, facing))) {
            client.options.keyUp.setDown(true);
        }
        Direction right = facing.getClockWise();
        if (side > 0.1) {
            if (!avoidWalls || !BaseFinderEngine.stepBlocked(client, right.getOpposite())) {
                client.options.keyLeft.setDown(true);
            }
        } else if (!(!(side < -0.1) || avoidWalls && BaseFinderEngine.stepBlocked(client, right))) {
            client.options.keyRight.setDown(true);
        }
    }

    private static void pointFeet(Minecraft client, BlockPos support) {
        float[] look = BaseFinderEngine.angles(client, BaseFinderEngine.faceCenter(support, Direction.UP));
        BaseFinderCam.hold(client.player, look[0], look[1]);
    }

    private static BlockPos ceilingBlock(Minecraft client, BlockPos feet, boolean bonk) {
        BlockPos head = feet.above();
        if (!BaseFinderEngine.passable(client, head) && !BaseFinderEngine.soft(client.level.getBlockState(head))) {
            return head;
        }
        if (!bonk) {
            return null;
        }
        BlockPos above = feet.above(2);
        if (!BaseFinderEngine.passable(client, above) && !BaseFinderEngine.soft(client.level.getBlockState(above))) {
            return above;
        }
        return null;
    }

    private static void clearCeiling() {
        ceilingTarget = null;
        ceilingHeld = false;
    }

    private static void clearRoof(Minecraft client, BlockPos pos) {
        if (!client.player.onGround()) {
            ceilingHeld = false;
            float[] look = BaseFinderEngine.angles(client, Vec3.atCenterOf((Vec3i)pos));
            BaseFinderCam.hold(client.player, look[0], look[1]);
            return;
        }
        if (!ceilingHeld) {
            float[] look = BaseFinderEngine.angles(client, Vec3.atCenterOf((Vec3i)pos));
            BaseFinderCam.hold(client.player, look[0], look[1]);
            BlockHitResult hit = BaseFinderEngine.ray(client);
            if (hit != null && hit.getBlockPos().equals((Object)pos)) {
                ceilingYaw = client.player.getYRot();
                ceilingPitch = client.player.getXRot();
                ceilingHeld = true;
            }
            return;
        }
        BaseFinderCam.hold(client.player, ceilingYaw, ceilingPitch);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)pos)) {
            return;
        }
        if (breaking == null || !breaking.equals((Object)pos)) {
            breaking = pos.immutable();
            breakTicks = 0;
            breakFails = 0;
        }
        client.options.keyAttack.setDown(true);
    }

    private static boolean startStack(Minecraft client, BlockPos hole) {
        BlockPos support = hole.below();
        if (!BaseFinderEngine.pillarSpace(client, hole) || !BaseFinderEngine.solidSupport(client, support)) {
            return false;
        }
        int slot = BaseFinderEngine.findFiller(client);
        if (slot < 0) {
            return false;
        }
        bridgePos = hole.immutable();
        bridgeAgainst = support.immutable();
        bridgeSide = Direction.UP;
        bridgeTicks = 0;
        bridgePace = 0;
        bridgePickSlot = client.player.getInventory().getSelectedSlot();
        bridgeSource = slot;
        bridgeSwapped = false;
        bridgePillar = true;
        BaseFinderEngine.equipFiller(client, slot);
        phase = Phase.BRIDGE;
        client.gameMode.stopDestroyBlock();
        return true;
    }

    private static void tickStack(Minecraft client) {
        double oz;
        if (bridgeTicks > 40) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        BlockPos support = bridgePos.below();
        if (!BaseFinderEngine.solidSupport(client, support)) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        bridgeAgainst = support.immutable();
        bridgeSide = Direction.UP;
        BaseFinderCam.hold(client.player, BaseFinderEngine.yawOf(facing), 90.0f);
        client.options.keyShift.setDown(true);
        if (client.player.onGround()) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        if (client.player.getBoundingBox().minY < (double)bridgePos.getY() + 1.0) {
            return;
        }
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit == null || !hit.getBlockPos().equals((Object)support) || hit.getDirection() != Direction.UP) {
            return;
        }
        if (!hit.getBlockPos().relative(hit.getDirection()).equals((Object)bridgePos)) {
            return;
        }
        if (client.player.getBoundingBox().intersects(new AABB(bridgePos))) {
            return;
        }
        if (client.player.getBlockY() > BaseFinderEngine.tunnelY()) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        double ox = client.player.getX() - ((double)bridgePos.getX() + 0.5);
        if (ox * ox + (oz = client.player.getZ() - ((double)bridgePos.getZ() + 0.5)) * oz > 0.25) {
            return;
        }
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
        client.player.swing(InteractionHand.MAIN_HAND);
    }

    private static boolean startSpan(Minecraft client, BlockPos hole) {
        int dz;
        int dy;
        if (!client.level.getBlockState(hole).isAir()) {
            return false;
        }
        int slot = BaseFinderEngine.findFiller(client);
        if (slot < 0) {
            return false;
        }
        BlockPos against = BaseFinderEngine.supportFor(client, hole);
        if (against == null) {
            return false;
        }
        int dx = hole.getX() - against.getX();
        Direction side = Direction.getNearest((int)dx, (int)(dy = hole.getY() - against.getY()), (int)(dz = hole.getZ() - against.getZ()), (Direction)Direction.UP);
        if (side.getStepX() != dx || side.getStepY() != dy || side.getStepZ() != dz) {
            return false;
        }
        bridgePos = hole.immutable();
        bridgeAgainst = against.immutable();
        bridgeSide = side;
        bridgeTicks = 0;
        bridgePace = 0;
        bridgePickSlot = client.player.getInventory().getSelectedSlot();
        bridgeSource = slot;
        bridgeSwapped = false;
        bridgePillar = false;
        BaseFinderEngine.equipFiller(client, slot);
        phase = Phase.BRIDGE;
        client.gameMode.stopDestroyBlock();
        return true;
    }

    private static BlockPos supportFor(Minecraft client, BlockPos hole) {
        BlockPos below = hole.below();
        if (BaseFinderEngine.solidSupport(client, below) && BaseFinderEngine.seesFace(client, below, Direction.UP, BaseFinderEngine.faceCenter(below, Direction.UP))) {
            return below;
        }
        BlockPos behind = hole.relative(facing.getOpposite());
        if (BaseFinderEngine.solidSupport(client, behind)) {
            return behind;
        }
        for (Direction direction : Direction.values()) {
            BlockPos neighbor = hole.relative(direction);
            if (!BaseFinderEngine.solidSupport(client, neighbor)) continue;
            return neighbor;
        }
        return null;
    }

    private static boolean pillarSpace(Minecraft client, BlockPos pos) {
        BlockState state = client.level.getBlockState(pos);
        if (state.isAir()) {
            return true;
        }
        if (!state.getFluidState().isEmpty() || BaseFinderEngine.soft(state)) {
            return false;
        }
        return BaseFinderEngine.clutter(client, pos);
    }

    private static boolean clutter(Minecraft client, BlockPos pos) {
        BlockState state = client.level.getBlockState(pos);
        if (state.isAir() || !state.getFluidState().isEmpty() || BaseFinderEngine.soft(state)) {
            return false;
        }
        if (state.canBeReplaced()) {
            return true;
        }
        VoxelShape shape = state.getCollisionShape((BlockGetter)client.level, pos);
        if (shape.isEmpty()) {
            return true;
        }
        AABB box = shape.bounds();
        return box.getXsize() < 0.99 || box.getYsize() < 0.99 || box.getZsize() < 0.99;
    }

    private static BlockPos clutterInWay(Minecraft client, BlockPos feet) {
        BlockPos[] spots;
        for (BlockPos pos : spots = new BlockPos[]{feet, feet.above(), feet.above(2)}) {
            if (!BaseFinderEngine.clutter(client, pos)) continue;
            return pos;
        }
        return null;
    }

    private static void clearClutter(Minecraft client, BlockPos pos, float yaw) {
        BlockState state = client.level.getBlockState(pos);
        if (state.getDestroySpeed((BlockGetter)client.level, pos) == 0.0f) {
            client.gameMode.startDestroyBlock(pos, Direction.UP);
            return;
        }
        if (pos.getY() > client.player.getBlockY()) {
            BaseFinderEngine.overheadWork(client, pos, yaw);
            return;
        }
        BaseFinderCam.hold(client.player, yaw, 70.0f);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        if (hit != null && hit.getBlockPos().equals((Object)pos)) {
            BaseFinderEngine.holdCarve(client, pos);
            return;
        }
        client.gameMode.startDestroyBlock(pos, Direction.UP);
        client.gameMode.continueDestroyBlock(pos, Direction.UP);
    }

    private static boolean solidSupport(Minecraft client, BlockPos pos) {
        BlockState state = client.level.getBlockState(pos);
        return !state.isAir() && state.getFluidState().isEmpty() && !state.getCollisionShape((BlockGetter)client.level, pos).isEmpty();
    }

    private static void equipFiller(Minecraft client, int slot) {
        if (slot >= 0 && slot < 9) {
            client.player.getInventory().setSelectedSlot(slot);
            return;
        }
        BaseFinderEngine.moveToSelected(client, slot);
        bridgeSwapped = true;
    }

    private static void tickSpan(Minecraft client) {
        boolean climbing;
        if (bridgePos == null || bridgeAgainst == null || bridgeSide == null || ++bridgeTicks > 200) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        if (!BaseFinderEngine.pillarSpace(client, bridgePos)) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        if (bridgePillar) {
            BaseFinderEngine.tickStack(client);
            return;
        }
        if (client.player.getBlockY() < bridgePos.getY()) {
            BaseFinderEngine.endSpan(client);
            return;
        }
        BlockPos feet = client.player.blockPosition();
        BlockPos face = feet.relative(facing);
        if (!(!client.player.horizontalCollision || BaseFinderEngine.passable(client, face) && BaseFinderEngine.passable(client, face.above()) || BaseFinderEngine.soft(client.level.getBlockState(face)) || BaseFinderEngine.soft(client.level.getBlockState(face.above())))) {
            BaseFinderEngine.endSpan(client);
            cruising = true;
            return;
        }
        ItemStack hand = client.player.getMainHandItem();
        if (!BaseFinderEngine.filler(client, hand)) {
            if (bridgeSwapped) {
                return;
            }
            int slot = BaseFinderEngine.findFiller(client);
            if (slot < 0) {
                BaseFinderEngine.endSpan(client);
                return;
            }
            bridgeSource = slot;
            BaseFinderEngine.equipFiller(client, slot);
            return;
        }
        BaseFinderEngine.spanLip(client);
        client.options.keyShift.setDown(true);
        Vec3 point = BaseFinderEngine.spanPoint(bridgeAgainst, bridgeSide);
        float[] look = BaseFinderEngine.angles(client, point);
        BaseFinderEngine.glance(client, look[0], look[1], 12.0f);
        BlockHitResult hit = BaseFinderEngine.ray(client);
        boolean canPlace = hit != null && hit.getBlockPos().relative(hit.getDirection()).equals((Object)bridgePos);
        boolean bl = climbing = client.player.getBlockY() < BaseFinderEngine.tunnelY();
        if (!canPlace && !climbing) {
            float yawGap = Math.abs(Mth.wrapDegrees((float)(BaseFinderEngine.yawOf(facing) - client.player.getYRot())));
            double vx = client.player.getDeltaMovement().x;
            double vz = client.player.getDeltaMovement().z;
            double speed = Math.hypot(vx, vz);
            if (yawGap < 50.0f && speed < 0.12) {
                client.options.keyShift.setDown(true);
                BaseFinderEngine.keepLine(client, true);
            }
            return;
        }
        if (!canPlace || client.player.getBoundingBox().intersects(new AABB(bridgePos))) {
            return;
        }
        client.gameMode.useItemOn(client.player, InteractionHand.MAIN_HAND, hit);
        client.player.swing(InteractionHand.MAIN_HAND);
    }

    private static Vec3 spanPoint(BlockPos block, Direction face) {
        double x = (double)block.getX() + 0.5;
        double z = (double)block.getZ() + 0.5;
        double y = (double)block.getY() + 0.22;
        double inset = 0.02;
        return switch (face) {
            default -> throw new MatchException(null, null);
            case Direction.SOUTH -> new Vec3(x, y, (double)block.getZ() + 1.0 - inset);
            case Direction.NORTH -> new Vec3(x, y, (double)block.getZ() + inset);
            case Direction.EAST -> new Vec3((double)block.getX() + 1.0 - inset, y, z);
            case Direction.WEST -> new Vec3((double)block.getX() + inset, y, z);
            case Direction.UP, Direction.DOWN -> BaseFinderEngine.faceCenter(block, face);
        };
    }

    private static void spanLip(Minecraft client) {
        BlockPos near = bridgePos.relative(facing.getOpposite());
        if (BaseFinderEngine.solidSupport(client, near)) {
            bridgeAgainst = near.immutable();
            bridgeSide = facing;
            return;
        }
        BlockPos far = bridgePos.relative(facing);
        if (BaseFinderEngine.solidSupport(client, far)) {
            bridgeAgainst = far.immutable();
            bridgeSide = facing.getOpposite();
        }
    }

    private static void endSpan(Minecraft client) {
        if (bridgeSwapped && bridgeSource >= 0 && bridgePickSlot >= 0) {
            int handler = bridgeSource < 9 ? 36 + bridgeSource : bridgeSource;
            client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId, handler, bridgePickSlot, ClickType.SWAP, (Player)client.player);
        } else if (bridgePickSlot >= 0) {
            client.player.getInventory().setSelectedSlot(bridgePickSlot);
        }
        bridgePos = null;
        bridgeAgainst = null;
        bridgeSide = null;
        bridgeTicks = 0;
        bridgePace = 0;
        bridgeSource = -1;
        bridgeSwapped = false;
        bridgePillar = false;
        phase = Phase.DIG;
    }

    private static int findFiller(Minecraft client) {
        for (int slot = 0; slot < 36; ++slot) {
            if (!BaseFinderEngine.filler(client, client.player.getInventory().getItem(slot))) continue;
            return slot;
        }
        return -1;
    }

    private static boolean filler(Minecraft client, ItemStack stack) {
        Item itemRef;
        if (stack == null || stack.isEmpty() || !((itemRef = stack.getItem()) instanceof BlockItem)) {
            return false;
        }
        BlockItem blockItem = (BlockItem)itemRef;
        Block block = blockItem.getBlock();
        if (BaseFinderEngine.forbiddenFill(block) || BaseFinderEngine.loose(block.defaultBlockState())) {
            return false;
        }
        return !block.defaultBlockState().getCollisionShape((BlockGetter)client.level, BlockPos.ZERO).isEmpty();
    }

    private static boolean forbiddenFill(Block block) {
        if (block == Blocks.TNT || block == Blocks.DIAMOND_ORE || block == Blocks.DEEPSLATE_DIAMOND_ORE || block == Blocks.EMERALD_ORE || block == Blocks.DEEPSLATE_EMERALD_ORE) {
            return true;
        }
        String name = BuiltInRegistries.BLOCK.getKey((Object)block).getPath();
        return name.contains("shulker") || name.contains("chest") || name.equals("barrel") || name.equals("hopper") || name.equals("dropper") || name.equals("dispenser") || name.contains("furnace") || name.equals("smoker") || name.equals("brewing_stand") || name.equals("crafter") || name.equals("decorated_pot");
    }

    private static void releaseKeys(Minecraft client) {
        client.options.keyUp.setDown(false);
        client.options.keyDown.setDown(false);
        client.options.keyLeft.setDown(false);
        client.options.keyRight.setDown(false);
        client.options.keyAttack.setDown(false);
        client.options.keyJump.setDown(false);
        client.options.keyShift.setDown(false);
        if (phase != Phase.EAT) {
            client.options.keyUse.setDown(false);
        }
    }

    public static void stop(Minecraft client, String reason) {
        enabled = false;
        inSoft = false;
        displacedFromGravel = false;
        lastStand = null;
        phase = Phase.ALIGN;
        eatPause = 0;
        eatClicked = false;
        eatReleaseAt = 0L;
        BaseFinderCam.reset();
        breaking = null;
        BaseFinderEngine.clearPitchDown();
        placePos = null;
        placeAgainst = null;
        placeSide = null;
        placeTicks = 0;
        bridgePos = null;
        bridgeAgainst = null;
        bridgeSide = null;
        bridgeTicks = 0;
        bridgePace = 0;
        if (bridgeSwapped && bridgeSource >= 0 && bridgePickSlot >= 0 && client.player != null && client.gameMode != null) {
            int handler = bridgeSource < 9 ? 36 + bridgeSource : bridgeSource;
            client.gameMode.handleInventoryMouseClick(client.player.inventoryMenu.containerId, handler, bridgePickSlot, ClickType.SWAP, (Player)client.player);
        }
        bridgePickSlot = -1;
        bridgeSource = -1;
        bridgeSwapped = false;
        bridgePillar = false;
        pillarFromY = Integer.MIN_VALUE;
        upWait = 0;
        standLock = null;
        BaseFinderEngine.clearCeiling();
        standSession = false;
        cruising = false;
        goal = null;
        if (client.gameMode != null) {
            client.gameMode.stopDestroyBlock();
        }
        BaseFinderEngine.releaseKeys(client);
        if (reason != null) {
            BaseFinderEngine.say(reason);
        }
    }

    public static void say(String message) {
        if (BaseFinderConfig.chat && message != null) {
            ChatMessage.brandmessage(message);
        }
    }

    static {
        facing = Direction.NORTH;
        softFacing = Direction.NORTH;
        phase = Phase.ALIGN;
        region = new HashSet<BlockPos>();
        lastRegionScoreLabel = "";
        eatSlot = -1;
        pickSlot = -1;
        foodSourceSlot = -1;
        bridgePickSlot = -1;
        bridgeSource = -1;
        pillarFromY = Integer.MIN_VALUE;
    }

    private static enum Phase {
        ALIGN,
        DIG,
        PLACE,
        PLACE_WAIT,
        PICKUP,
        EAT,
        BRIDGE;

    }
}

