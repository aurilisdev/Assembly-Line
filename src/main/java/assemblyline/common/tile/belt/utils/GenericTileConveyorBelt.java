package assemblyline.common.tile.belt.utils;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector3f;
import org.jspecify.annotations.Nullable;

import assemblyline.common.block.BlockConveyorBelt;
import assemblyline.common.settings.AssemblyLineConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import voltaic.common.tags.VoltaicTags;
import voltaic.prefab.properties.PropertyManager;
import voltaic.prefab.properties.types.PropertyTypes;
import voltaic.prefab.properties.variant.SingleProperty;
import voltaic.prefab.tile.GenericTile;
import voltaic.prefab.tile.components.IComponentType;
import voltaic.prefab.tile.components.type.ComponentElectrodynamic;
import voltaic.prefab.tile.components.type.ComponentForgeEnergy;
import voltaic.prefab.tile.components.type.ComponentInventory;
import voltaic.prefab.tile.components.type.ComponentTickable;
import voltaic.prefab.utilities.BlockEntityUtils;
import voltaic.prefab.utilities.object.Location;

/**
 * Base class of every conveyor belt. A belt block carries up to
 * {@link #CARGO_CAPACITY} independent stacks ("cargo"). Each stack has its own
 * position in world space and moves a little every tick, keeping at least
 * {@link #CARGO_SPACING} from the stack ahead of it, so cargo queues up behind
 * anything that blocks it.
 * <p>
 * The server owns the cargo and decides when a stack changes belt. The client
 * runs the same movement code so it can animate smoothly between server
 * updates; the client-only parts are grouped at the end of the class.
 * <p>
 * Layout of this class: constants and state, ticking, cargo movement, spacing,
 * intake, geometry, cargo storage, client presentation, entity interaction,
 * saving and loading.
 */
public abstract class GenericTileConveyorBelt extends GenericTile {

    // ------------------------------------------------------------------ constants

    public static final int MIN_SPREAD = 0;
    public static final int CARGO_CAPACITY = 16;
    /** One cargo slot holds at most this many items. */
    private static final int CARGO_SLOT_LIMIT = 64;
    public static final float CARGO_SCALE = 0.28F;
    /**
     * Minimum distance between two stacks. Cargo queues up behind a blocked stack.
     */
    public static final double CARGO_SPACING = 0.32;
    /**
     * How far off the centre line cargo may sit: one model pixel of tread edge plus
     * half the item width.
     */
    private static final double MAX_LANE_OFFSET = 0.5 - 1.0 / 16 - CARGO_SCALE / 2;
    /**
     * Neighbouring blocks a belt looks at when it spreads the "powered" state along
     * a line.
     */
    public static final BlockPos[] SPREAD_OFFSETS = { new BlockPos(0, 1, 0), new BlockPos(0, -1, 0),
	    new BlockPos(0, 0, 1), new BlockPos(0, 0, -1), new BlockPos(1, 0, 0), new BlockPos(-1, 0, 0),
	    new BlockPos(0, -1, 1), new BlockPos(0, -1, -1), new BlockPos(1, -1, 0), new BlockPos(-1, -1, 0),
	    new BlockPos(0, 1, 1), new BlockPos(0, 1, -1), new BlockPos(1, 1, 0), new BlockPos(-1, 1, 0) };
    /**
     * Client ticks without any movement before the tread animation stops, so
     * handoffs don't flicker it.
     */
    private static final int TREAD_IDLE_GRACE = 4;

    // ------------------------------------------------------------------ state

    public final SingleProperty<Integer> currentSpread = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.INTEGER, "currentspread", 0));
    public final SingleProperty<Boolean> running = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "running", false));
    // Position of cargo 0. The other cargo positions are registered in the
    // constructor.
    private final SingleProperty<Location> firstCargoLocation = property(new SingleProperty<>(getPropertyManager(),
	    PropertyTypes.LOCATION, "conveyorobject", new Location(0, 0, 0)));
    public final SingleProperty<Integer> conveyorType = property(new SingleProperty<>(getPropertyManager(),
	    PropertyTypes.INTEGER, "conveyortype", ConveyorType.HORIZONTAL.ordinal()));
    public final SingleProperty<Boolean> isPusher = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "pusher", false));
    public final SingleProperty<Boolean> isPuller = property(
	    new SingleProperty<>(getPropertyManager(), PropertyTypes.BOOLEAN, "puller", false));

    public int wait = 0;
    private final ConveyorBeltProperties properties;
    private final List<SingleProperty<Location>> cargoLocations = new ArrayList<>(CARGO_CAPACITY);
    /**
     * Game time of the tick a stack was received, so it isn't moved twice in one
     * tick.
     */
    private final long[] receivedTick = new long[CARGO_CAPACITY];

    // Client only, never saved or synced: how cargo is drawn and animated.
    private final float[] renderStepX = new float[CARGO_CAPACITY], renderStepY = new float[CARGO_CAPACITY],
	    renderStepZ = new float[CARGO_CAPACITY];
    private final Direction[] renderDirection = new Direction[CARGO_CAPACITY];
    private int treadIdleTicks;
    private final List<Handoff> pendingHandoffs = new ArrayList<>();
    private final boolean[] adopted = new boolean[CARGO_CAPACITY];

    /**
     * Where a stack is heading this tick. {@code belt} is the conveyor in front,
     * {@code blocked} if it can't be fed from here.
     */
    private record Route(Direction dir, BlockPos next, @Nullable BlockEntity target,
	    @Nullable GenericTileConveyorBelt belt, boolean blocked) {
    }

    /**
     * Distance a stack moves in one tick: along its direction, sideways (clockwise)
     * and up.
     */
    private record Move(double forward, double sideways, double up) {
	static final Move NONE = new Move(0, 0, 0);
    }

    /**
     * Client only: cargo the server just moved to another belt, with where this
     * client last drew it.
     */
    private record Handoff(ItemStack stack, Location at, float stepX, float stepY, float stepZ, @Nullable Direction dir,
	    long tick) {
    }

    // ------------------------------------------------------------------
    // construction

    public GenericTileConveyorBelt(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState,
	    ConveyorBeltProperties properties) {
	super(type, worldPosition, blockState);

	cargoLocations.add(firstCargoLocation);
	for (int i = 1; i < CARGO_CAPACITY; i++) {
	    cargoLocations.add(property(new SingleProperty<>(getPropertyManager(), PropertyTypes.LOCATION,
		    "conveyorobject" + i, new Location(0, 0, 0))));
	}
	java.util.Arrays.fill(receivedTick, Long.MIN_VALUE);
	addComponent(new ComponentTickable(this).tickCommon(this::tickCommon));
	addComponent(new ComponentInventory(this,
		ComponentInventory.InventoryBuilder.newInv().forceSize(properties.invSize + CARGO_CAPACITY - 1)));
	addComponent(new ComponentElectrodynamic(this, false, true)
		.setInputDirections(BlockEntityUtils.MachineDirection.BOTTOM, BlockEntityUtils.MachineDirection.LEFT,
			BlockEntityUtils.MachineDirection.RIGHT)
		.maxJoules(AssemblyLineConfig.getInstance().CONVEYORBELT_USAGE.getAsDouble() * 100));
	addComponent(new ComponentForgeEnergy(this));

	this.properties = properties;
    }

    // ------------------------------------------------------------------ ticking

    public void tickCommon(Level level, ComponentTickable tickable) {
	boolean client = level.isClientSide();
	if (client) {
	    java.util.Arrays.fill(renderStepX, 0);
	    java.util.Arrays.fill(renderStepY, 0);
	    java.util.Arrays.fill(renderStepZ, 0);
	} else {
	    updateManipulators(level);
	    updatePower(level);
	}
	if (!running.getValue()) {
	    treadIdleTicks = 0;
	    return;
	}
	if (!client) {
	    if (wait > 0)
		wait--;
	    pullItemFromInventory(level);
	}
	for (int cargo = 0; cargo < CARGO_CAPACITY; cargo++) {
	    if (!getItemOnBelt(cargo).isEmpty() && receivedTick[cargo] != level.getGameTime())
		advanceCargo(level, cargo);
	}
	if (client)
	    updateTreadState(level);
    }

    /** Server only: a belt next to an inventory pushes into / pulls from it. */
    private void updateManipulators(Level level) {
	isPusher.setValue(properties.canBePusher
		&& hasInventoryAt(level, getNextPos(level), getDirectionForNext().getOpposite()));
	isPuller.setValue(properties.canBePuller
		&& hasInventoryAt(level, getBeforePos(level), getDirectionForLast().getOpposite()));
    }

    private static boolean hasInventoryAt(Level level, BlockPos pos, Direction face) {
	BlockEntity entity = level.getBlockEntity(pos);
	return entity != null && !(entity instanceof GenericTileConveyorBelt)
		&& level.getCapability(Capabilities.Item.BLOCK, pos, entity.getBlockState(), entity, face) != null;
    }

    /**
     * Server only. A powered belt spreads its state to neighbouring belts, losing
     * one step per belt, and only belts at the start or the end of that range draw
     * power.
     */
    private void updatePower(Level level) {
	AssemblyLineConfig config = AssemblyLineConfig.getInstance();
	int spread = 0;
	for (BlockPos offset : SPREAD_OFFSETS) {
	    if (level.getBlockEntity(worldPosition.offset(offset)) instanceof GenericTileConveyorBelt belt)
		spread = Math.max(spread, belt.currentSpread.getValue() - 1);
	}
	if (currentSpread.getValue() > spread)
	    spread = MIN_SPREAD;

	if (spread == MIN_SPREAD || spread == config.CONVEYOR_MAX_SPREAD.getAsInt()) {
	    ComponentElectrodynamic electro = requireComponent(IComponentType.Electrodynamic);
	    double usage = config.CONVEYORBELT_USAGE.getAsDouble();
	    if (electro.getJoulesStored() < usage) {
		spread = MIN_SPREAD;
	    } else {
		electro.joules(electro.getJoulesStored() - usage);
		spread = config.CONVEYOR_MAX_SPREAD.getAsInt();
	    }
	}
	currentSpread.setValue(spread);
	running.setValue(spread > MIN_SPREAD);
    }

    // ------------------------------------------------------------------ cargo
    // movement

    /**
     * Moves one stack for this tick and, on the server, hands it on once it reaches
     * the end of the belt.
     */
    private void advanceCargo(Level level, int cargo) {
	Direction dir = getDirectionForNext(cargo);
	BlockPos next = getNextPos(level, dir);
	BlockEntity target = level.getBlockEntity(next);
	GenericTileConveyorBelt belt = target instanceof GenericTileConveyorBelt conveyor ? conveyor : null;
	Route route = new Route(dir, next, target, belt, belt != null && !belt.acceptsBeltFeed(level, this, dir));

	Location pos = location(cargo).getValue();
	double step = properties.conveyorClass.speed / 16;
	// Client only: keep moving for a couple of ticks while the server's handoff is
	// in flight, instead of
	// stalling at the edge. Never into a belt that has no room.
	double lead = level.isClientSide() && belt != null && !route.blocked() && belt.freeCargoAt(pos) >= 0 ? 2 * step
		: 0;

	Move move = isLift() ? planLiftMove(level, cargo, route, pos, step, lead)
		: planBeltMove(cargo, route, pos, step, lead);
	boolean moved = applyMove(level, cargo, route, pos, move);

	// Only the server changes who owns a stack; the client waits for its update.
	// A sorter may pick a different outlet once the stack reaches its sorting
	// point.
	if (level.isClientSide() || route.blocked() || moved && dir != getDirectionForNext(cargo))
	    return;
	// Spacing can hold a stack back mid-belt. Only a stack at the end may be handed
	// on, inserted or dropped.
	if (reachedEnd(route, pos))
	    deliver(level, cargo, route);
    }

    /**
     * Flat belts and ramps: move along the belt, drifting toward the lane and
     * following the slope.
     */
    private Move planBeltMove(int cargo, Route route, Location pos, double step, double lead) {
	Direction dir = route.dir();
	double progress = along(pos, dir);
	// Where the stack stops: short of an incompatible belt, at the edge of a belt,
	// or past the end of the line.
	double stop = route.blocked() ? 0.25 : route.belt() != null ? 0.5 + lead : 0.75;
	double forward = Math.clamp(stop - progress, 0, step);

	double sideways = laneDrift(pos, route, progress, step);
	if (sideways != 0)
	    forward = Math.min(forward, Math.sqrt(step * step - sideways * sideways));
	forward = Math.min(forward, Math.max(0, room(pos, cargo, route.belt(), dir.getStepX(), 0, dir.getStepZ())));

	double up = trackY(pos.x() + forward * dir.getStepX(), pos.z() + forward * dir.getStepZ()) - pos.y();
	return new Move(forward, sideways, up);
    }

    /**
     * Sideways movement toward the allowed lane. Normally this only eases
     * overhanging cargo (from a side feed) onto the tread. Sorters, and the belt
     * feeding one, centre cargo; the feeding belt spreads that drift over its whole
     * length so the cargo arrives centred without a sharp turn.
     */
    private double laneDrift(Location pos, Route route, double progress, double step) {
	double lane = along(pos, route.dir().getClockWise());
	GenericTileConveyorBelt belt = route.belt();
	boolean feedsSorter = belt != null && !route.blocked() && maxLaneOffset() != 0 && belt.maxLaneOffset() == 0;
	double limit = feedsSorter ? 0 : maxLaneOffset();
	double correction = Math.max(-limit, Math.min(limit, lane)) - lane;
	if (Math.abs(correction) <= 1e-7)
	    return 0;
	double pace = feedsSorter ? Math.min(1, step / Math.max(0.5 - progress, step)) : 1;
	return Math.copySign(Math.min(Math.abs(correction) * pace, step * Math.sqrt(0.5)), correction);
    }

    /**
     * Lifts: glide in from the entry edge to the column, rise, then leave sideways
     * or continue up the next lift.
     */
    private Move planLiftMove(Level level, int cargo, Route route, Location pos, double step, double lead) {
	Direction dir = route.dir();
	boolean stacked = isStacked(route.next());
	double progress = along(pos, dir);

	boolean enteringFromSide = pos.y() <= worldPosition.getY() && progress < -1e-8
		&& liftAt(level, worldPosition.below()) == null;
	if (enteringFromSide)
	    return new Move(Math.min(step, -progress), 0, 0);

	double top = worldPosition.getY() + 1 + (stacked ? lead : 0);
	if (pos.y() < top) {
	    double up = Math.min(step, top - pos.y());
	    return new Move(0, 0, Math.min(up, Math.max(0, room(pos, cargo, stacked ? route.belt() : null, 0, 1, 0))));
	}
	if (route.belt() != null && !route.blocked() && !stacked) {
	    double forward = Math.clamp(0.5 - progress, 0, step);
	    return new Move(
		    Math.min(forward, Math.max(0, room(pos, -1, route.belt(), dir.getStepX(), 0, dir.getStepZ()))), 0,
		    0);
	}
	return Move.NONE;
    }

    /** Applies the move. Returns whether the stack moved. */
    private boolean applyMove(Level level, int cargo, Route route, Location pos, Move move) {
	Direction side = route.dir().getClockWise();
	double dx = move.forward() * route.dir().getStepX() + move.sideways() * side.getStepX();
	double dz = move.forward() * route.dir().getStepZ() + move.sideways() * side.getStepZ();
	double dy = move.up();
	if (dx * dx + dy * dy + dz * dz <= 1e-16)
	    return false;

	pos.set(pos.x() + dx, pos.y() + dy, pos.z() + dz);
	if (level.isClientSide()) {
	    renderStepX[cargo] = (float) dx;
	    renderStepY[cargo] = (float) dy;
	    renderStepZ[cargo] = (float) dz;
	    renderDirection[cargo] = route.dir();
	} else {
	    level.blockEntityChanged(worldPosition);
	}
	return true;
    }

    private boolean reachedEnd(Route route, Location pos) {
	boolean lift = isLift();
	if (lift && pos.y() < worldPosition.getY() + 1 - 1e-8)
	    return false;
	if (lift && (route.belt() == null || isStacked(route.next())))
	    return true;
	return along(pos, route.dir()) >= (route.belt() != null ? 0.5 : 0.75) - 1e-8;
    }

    /**
     * Server only: moves a stack that reached the end into the next belt or
     * inventory, or drops it.
     */
    private void deliver(Level level, int cargo, Route route) {
	ItemStack stack = getItemOnBelt(cargo);
	GenericTileConveyorBelt belt = route.belt();
	if (belt != null) {
	    ItemStack accepted = belt.addItemOnBelt(stack, location(cargo).getValue());
	    if (!accepted.isEmpty()) {
		setItemOnBelt(cargo, stack.copyWithCount(stack.getCount() - accepted.getCount()));
		// Queue both halves for the same network flush even if the receiver already
		// ticked.
		level.sendBlockUpdated(route.next(), belt.getBlockState(), belt.getBlockState(), Block.UPDATE_CLIENTS);
	    }
	} else {
	    BlockEntity target = route.target();
	    if (target == null) {
		dropItem(level, cargo, route.dir());
	    } else if (wait == 0) {
		ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, route.next(),
			target.getBlockState(), target, route.dir().getOpposite());
		if (handler == null)
		    return;
		// MC 1.21.11: insert through the transfer API; the default method spreads
		// across the slots exactly like the old per-slot insertItem loop did.
		int inserted;
		try (Transaction transaction = Transaction.openRoot()) {
		    inserted = handler.insert(ItemResource.of(stack), stack.getCount(), transaction);
		    transaction.commit();
		}
		if (inserted > 0)
		    setItemOnBelt(cargo, stack.copyWithCount(stack.getCount() - inserted));
	    }
	}
    }

    private void dropItem(Level level, int cargo, Direction dir) {
	Location at = location(cargo).getValue();
	ItemEntity entity = new ItemEntity(level, at.x(), at.y(), at.z(), getItemOnBelt(cargo).copy());
	entity.setDeltaMovement(dir.getStepX() / 12.0, 1.5 / 16.0, dir.getStepZ() / 12.0);
	entity.setPickUpDelay(20);
	if (level.addFreshEntity(entity))
	    setItemOnBelt(cargo, ItemStack.EMPTY);
    }

    /**
     * Whether a belt may be fed from {@code source} travelling in direction
     * {@code travel}. Flat belts accept from anywhere; a ramp or the first lift
     * segment only from the end that leads into it; stacked lift segments only from
     * the segment below.
     */
    private boolean acceptsBeltFeed(Level level, GenericTileConveyorBelt source, Direction travel) {
	ConveyorType type = getConveyorType();
	if (type == ConveyorType.HORIZONTAL)
	    return true;
	if (type == ConveyorType.VERTICAL) {
	    GenericTileConveyorBelt lower = liftAt(level, worldPosition.below());
	    if (lower != null)
		return source == lower;
	}
	return travel == getFacing().getOpposite()
		&& source.worldPosition.getX() + travel.getStepX() == worldPosition.getX()
		&& source.worldPosition.getZ() + travel.getStepZ() == worldPosition.getZ();
    }

    /**
     * How far off the centre line cargo may sit before it is eased back. Sorters
     * override this to centre cargo.
     */
    protected double maxLaneOffset() {
	return MAX_LANE_OFFSET;
    }

    /**
     * Where a sorter-style belt sends this cargo. Plain belts always send it
     * forward.
     */
    public Direction getDirectionForNext(int cargo) {
	return getDirectionForNext();
    }

    // ------------------------------------------------------------------ spacing

    /**
     * How far cargo at {@code pos} can advance along (ax, ay, az) before it comes
     * within {@link #CARGO_SPACING} of cargo ahead of it, on this belt
     * ({@code self} is the stack's own slot, or -1 to ignore this belt) and on the
     * belt it feeds. Cargo behind or beside it never blocks.
     */
    private double room(Location pos, int self, @Nullable GenericTileConveyorBelt feed, double ax, double ay,
	    double az) {
	double room = self >= 0 ? roomAhead(this, self, pos, ax, ay, az) : Double.MAX_VALUE;
	return feed == null ? room : Math.min(room, roomAhead(feed, -1, pos, ax, ay, az));
    }

    private static double roomAhead(GenericTileConveyorBelt belt, int skip, Location pos, double ax, double ay,
	    double az) {
	double room = Double.MAX_VALUE;
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    if (i == skip || belt.getItemOnBelt(i).isEmpty())
		continue;
	    Location other = belt.location(i).getValue();
	    double dx = other.x() - pos.x(), dy = ay == 0 ? 0 : other.y() - pos.y(), dz = other.z() - pos.z();
	    double gap = dx * ax + dy * ay + dz * az;
	    double lateral = dx * dx + dy * dy + dz * dz - gap * gap;
	    if (gap <= 1e-9 || lateral >= CARGO_SPACING * CARGO_SPACING)
		continue;
	    room = Math.min(room, gap - Math.sqrt(CARGO_SPACING * CARGO_SPACING - lateral));
	}
	return room;
    }

    /**
     * The free cargo slot for a stack entering at {@code entry}, or -1 if there's
     * no slot or no room.
     */
    private int freeCargoAt(Location entry) {
	int free = -1;
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    if (getItemOnBelt(i).isEmpty()) {
		if (free < 0)
		    free = i;
		continue;
	    }
	    Location other = location(i).getValue();
	    double dx = entry.x() - other.x(), dy = entry.y() - other.y(), dz = entry.z() - other.z();
	    if (dx * dx + dy * dy + dz * dz < CARGO_SPACING * CARGO_SPACING - 1e-9)
		return -1;
	}
	return free;
    }

    // ------------------------------------------------------------------ intake

    /**
     * Server only: a puller takes a stack from the inventory behind the belt when
     * there's room at the entry.
     */
    public void pullItemFromInventory(Level level) {
	Location entry = getDefaultItemLocation(true);
	if (level.isClientSide() || !isPuller.getValue() || freeCargoAt(entry) < 0)
	    return;

	BlockEntity inventory = level.getBlockEntity(getBeforePos(level));
	if (inventory == null)
	    return;
	ResourceHandler<ItemResource> handler = level.getCapability(Capabilities.Item.BLOCK, inventory.getBlockPos(),
		inventory.getBlockState(), inventory, getDirectionForLast().getOpposite());
	if (handler == null)
	    return;

	for (int slot = 0; slot < handler.size(); slot++) {
	    long have = handler.getAmountAsLong(slot);
	    if (have <= 0)
		continue;
	    ItemResource resource = handler.getResource(slot);
	    if (resource.isEmpty())
		continue;
	    // MC 1.21.11: a single bounded extract replaces the old preview-then-extract
	    // pair; the cap keeps one stack unit per pull, like before.
	    ItemStack preview = resource.toStack((int) Math.min(have, Integer.MAX_VALUE));
	    int taken;
	    try (Transaction transaction = Transaction.openRoot()) {
		taken = handler.extract(slot, resource, (int) Math.min(Math.min(have, 64L), preview.getMaxStackSize()),
			transaction);
		transaction.commit();
	    }
	    if (taken <= 0)
		continue;
	    ItemStack extracted = resource.toStack(taken);
	    // Whatever the belt didn't take goes back, or is dropped if the inventory
	    // refuses it.
	    ItemStack accepted = addItemOnBelt(extracted, entry);
	    if (accepted.getCount() < extracted.getCount()) {
		ItemStack left = extracted.copyWithCount(extracted.getCount() - accepted.getCount());
		int inserted;
		try (Transaction transaction = Transaction.openRoot()) {
		    inserted = handler.insert(slot, ItemResource.of(left), left.getCount(), transaction);
		    transaction.commit();
		}
		if (inserted < left.getCount())
		    Containers.dropItemStack(level, entry.x(), entry.y(), entry.z(),
			    left.copyWithCount(left.getCount() - inserted));
	    }
	    break;
	}
    }

    /**
     * Places a stack on the belt at {@code at} if there's room. Returns the part
     * that was accepted.
     */
    public ItemStack addItemOnBelt(ItemStack stack, Location at) {
	if (stack.isEmpty())
	    return ItemStack.EMPTY;
	double y = isLift() ? Math.clamp(at.y(), worldPosition.getY(), worldPosition.getY() + 1.0)
		: trackY(at.x(), at.z());
	Location entry = new Location(at.x(), y, at.z());
	int slot = freeCargoAt(entry);
	if (slot < 0)
	    return ItemStack.EMPTY;

	ItemStack accepted = stack
		.copyWithCount(Math.min(stack.getCount(), Math.min(stack.getMaxStackSize(), CARGO_SLOT_LIMIT)));
	location(slot).setValue(entry);
	receivedTick[slot] = level == null ? Long.MIN_VALUE : level.getGameTime();
	renderDirection[slot] = null;
	renderStepX[slot] = renderStepY[slot] = renderStepZ[slot] = 0;
	setItemOnBelt(slot, accepted.copy());
	return accepted;
    }

    // ------------------------------------------------------------------ geometry

    public ConveyorType getConveyorType() {
	return ConveyorType.values()[conveyorType.getValue()];
    }

    public void cycleConveyorType() {
	conveyorType.setValue((conveyorType.getValue() + 1) % ConveyorType.values().length);
    }

    private boolean isLift() {
	return getConveyorType() == ConveyorType.VERTICAL;
    }

    /**
     * Whether the next belt is straight above, i.e. this lift continues into
     * another lift segment.
     */
    private boolean isStacked(BlockPos next) {
	return next.getX() == worldPosition.getX() && next.getZ() == worldPosition.getZ();
    }

    @Nullable
    private static GenericTileConveyorBelt liftAt(Level level, BlockPos pos) {
	return level.getBlockEntity(pos) instanceof GenericTileConveyorBelt belt && belt.isLift() ? belt : null;
    }

    public Direction getDirectionForNext() {
	return getFacing().getOpposite();
    }

    public Direction getDirectionForLast() {
	return getFacing();
    }

    public BlockPos getNextPos(Level level) {
	return getNextPos(level, getDirectionForNext());
    }

    public BlockPos getNextPos(Level level, Direction direction) {
	return switch (getConveyorType()) {
	case SLOPED_DOWN -> worldPosition.relative(direction).below();
	case SLOPED_UP -> worldPosition.relative(direction).above();
	case VERTICAL -> liftAt(level, worldPosition.above()) != null ? worldPosition.above()
		: worldPosition.relative(direction).above();
	default -> worldPosition.relative(direction);
	};
    }

    public BlockPos getBeforePos(Level level) {
	Direction direction = getDirectionForLast();
	return switch (getConveyorType()) {
	case SLOPED_DOWN -> worldPosition.relative(direction).above();
	case SLOPED_UP -> worldPosition.relative(direction).below();
	case VERTICAL -> liftAt(level, worldPosition.below()) != null ? worldPosition.below()
		: worldPosition.relative(direction).below();
	default -> worldPosition.relative(direction);
	};
    }

    /**
     * Where cargo enters the belt: its middle, or with {@code atEnd} the edge it
     * enters from.
     */
    public Location getDefaultItemLocation(boolean atEnd) {
	double x = worldPosition.getX() + 0.5;
	double z = worldPosition.getZ() + 0.5;
	if (atEnd) {
	    x -= getDirectionForNext().getStepX() / 2.0;
	    z -= getDirectionForNext().getStepZ() / 2.0;
	}
	return new Location(x, trackY(x, z), z);
    }

    /**
     * Distance of a world position from the middle of this block, measured along
     * {@code dir}.
     */
    protected double along(Location loc, Direction dir) {
	return (loc.x() - worldPosition.getX() - 0.5) * dir.getStepX()
		+ (loc.z() - worldPosition.getZ() - 0.5) * dir.getStepZ();
    }

    /**
     * Distance of a stack from the middle of this block, measured along
     * {@code dir}.
     */
    public double progressAlong(int cargo, Direction dir) {
	return along(location(cargo).getValue(), dir);
    }

    /** World height of the tread at a world position. */
    private double trackY(double x, double z) {
	return worldPosition.getY() + trackOffset(x - worldPosition.getX(), z - worldPosition.getZ());
    }

    /**
     * Height of the tread above the block's base at a position local to the block.
     * Flat belts are at 0.
     */
    private double trackOffset(double x, double z) {
	ConveyorType type = getConveyorType();
	if (type != ConveyorType.SLOPED_UP && type != ConveyorType.SLOPED_DOWN)
	    return 0;
	Direction travel = getFacing().getOpposite();
	double progress = 0.5 + (x - 0.5) * travel.getStepX() + (z - 0.5) * travel.getStepZ();
	return Math.clamp(progress, 0.0, 1.0) * (type == ConveyorType.SLOPED_UP ? 1 : -1);
    }

    // ------------------------------------------------------------------ cargo
    // storage

    /**
     * Cargo 0 lives in inventory slot 0; the rest are appended after the belt's own
     * slots (sorter filters).
     */
    private int inventorySlot(int cargo) {
	return cargo == 0 ? 0 : properties.invSize + cargo - 1;
    }

    public ItemStack getItemOnBelt(int cargo) {
	return this.<ComponentInventory>requireComponent(IComponentType.Inventory).getItem(inventorySlot(cargo));
    }

    public void setItemOnBelt(int cargo, ItemStack item) {
	this.<ComponentInventory>requireComponent(IComponentType.Inventory).setItem(inventorySlot(cargo), item);
    }

    public SingleProperty<Location> location(int cargo) {
	return cargoLocations.get(cargo);
    }

    public boolean hasCargo() {
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    if (!getItemOnBelt(i).isEmpty())
		return true;
	}
	return false;
    }

    private record CargoSnapshot(ItemStack stack, Location at, long received, @Nullable Direction dir, float stepX,
	    float stepY, float stepZ) {
    }

    // A simulated transfer can empty a slot and refill it at the entry. Restore
    // its position and movement as well as its stack if the transaction aborts.
    private final class CargoJournal extends SnapshotJournal<CargoSnapshot> {
	private final int slot;

	CargoJournal(int slot) {
	    this.slot = slot;
	}

	@Override
	protected CargoSnapshot createSnapshot() {
	    return new CargoSnapshot(getItemOnBelt(slot).copy(), new Location(location(slot).getValue()),
		    receivedTick[slot], renderDirection[slot], renderStepX[slot], renderStepY[slot], renderStepZ[slot]);
	}

	@Override
	protected void revertToSnapshot(@SuppressWarnings("null") CargoSnapshot snapshot) {
	    location(slot).setValue(snapshot.at());
	    receivedTick[slot] = snapshot.received();
	    renderDirection[slot] = snapshot.dir();
	    renderStepX[slot] = snapshot.stepX();
	    renderStepY[slot] = snapshot.stepY();
	    renderStepZ[slot] = snapshot.stepZ();
	    setItemOnBelt(slot, snapshot.stack());
	}
    }

    private final ResourceHandler<ItemResource> cargoHandler = new ResourceHandler<>() {
	private final CargoJournal[] journals = new CargoJournal[CARGO_CAPACITY];

	private void snapshot(int slot, TransactionContext transaction) {
	    if (journals[slot] == null)
		journals[slot] = new CargoJournal(slot);
	    journals[slot].updateSnapshots(transaction);
	}

	@Override
	public int size() {
	    return CARGO_CAPACITY;
	}

	@Override
	public ItemResource getResource(int slot) {
	    return ItemResource.of(getItemOnBelt(slot));
	}

	@Override
	public long getAmountAsLong(int slot) {
	    return getItemOnBelt(slot).getCount();
	}

	@Override
	public long getCapacityAsLong(int slot, @SuppressWarnings("null") ItemResource resource) {
	    return resource.isEmpty() ? CARGO_SLOT_LIMIT : Math.min(CARGO_SLOT_LIMIT, resource.getMaxStackSize());
	}

	@Override
	public boolean isValid(int slot, @SuppressWarnings("null") ItemResource resource) {
	    return !resource.isEmpty();
	}

	@Override
	public int insert(int slot, @SuppressWarnings("null") ItemResource resource, int amount, TransactionContext transaction) {
	    TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
	    if (amount == 0)
		return 0;
	    Location entry = getDefaultItemLocation(true);
	    if (freeCargoAt(entry) != slot)
		return 0;
	    snapshot(slot, transaction);
	    int count = Math.min(amount, getCapacityAsInt(slot, resource));
	    return addItemOnBelt(resource.toStack(count), entry).getCount();
	}

	@Override
	public int extract(int slot, @SuppressWarnings("null") ItemResource resource, int amount, TransactionContext transaction) {
	    TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
	    ItemStack stack = getItemOnBelt(slot);
	    if (amount == 0 || !resource.matches(stack))
		return 0;
	    snapshot(slot, transaction);
	    int count = Math.min(amount, stack.getCount());
	    setItemOnBelt(slot, stack.copyWithCount(stack.getCount() - count));
	    return count;
	}
    };

    @Override
    @Nullable
    public ResourceHandler<ItemResource> getItemHandlerCapability(@Nullable Direction side) {
	return cargoHandler;
    }

    // ------------------------------------------------------------------ client
    // presentation

    /**
     * Where to draw a stack, relative to this block, interpolated between the last
     * two client ticks. Cargo on flat belts and ramps always sits on the tread;
     * lifts keep their own height.
     */
    public Vector3f getRenderItemLocation(int cargo, float partialTicks) {
	Location at = location(cargo).getValue();
	float rewind = partialTicks - 1.0F;
	Vector3f pos = new Vector3f((float) (at.x() - worldPosition.getX()) + renderStepX[cargo] * rewind,
		(float) (at.y() - worldPosition.getY()) + renderStepY[cargo] * rewind,
		(float) (at.z() - worldPosition.getZ()) + renderStepZ[cargo] * rewind);
	if (!isLift())
	    pos.y = (float) trackOffset(pos.x, pos.z);
	return pos;
    }

    public Direction getRenderItemDirection(int cargo) {
	return renderDirection[cargo] == null ? getFacing().getOpposite() : renderDirection[cargo];
    }

    /**
     * Whether the tread animates: powered, and not blocked for more than a few
     * ticks.
     */
    public boolean isTreadMoving() {
	return running.getValue() && treadIdleTicks < TREAD_IDLE_GRACE;
    }

    private void updateTreadState(Level level) {
	boolean moved = false;
	for (int i = 0; i < CARGO_CAPACITY; i++)
	    moved |= renderStepX[i] != 0 || renderStepY[i] != 0 || renderStepZ[i] != 0;
	treadIdleTicks = moved || !hasCargo() ? 0 : treadIdleTicks + 1;
	pendingHandoffs.removeIf(handoff -> level.getGameTime() - handoff.tick() > 3);
    }

    private Handoff[] snapshotCargo(Level level) {
	Handoff[] snapshot = new Handoff[CARGO_CAPACITY];
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    ItemStack stack = getItemOnBelt(i);
	    if (stack.isEmpty())
		continue;
	    Location at = location(i).getValue();
	    snapshot[i] = new Handoff(stack.copy(), new Location(at.x(), at.y(), at.z()), renderStepX[i],
		    renderStepY[i], renderStepZ[i], renderDirection[i], level.getGameTime());
	}
	return snapshot;
    }

    /**
     * Client only, after a server update. Slots whose stack changed start from
     * scratch. A stack that left for the next belt is passed on, so that belt
     * continues from where this client drew it.
     */
    private void reconcileAfterSync(Level level, Handoff[] before) {
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    Handoff old = before[i];
	    if (old == null ? getItemOnBelt(i).isEmpty() : ItemStack.matches(old.stack(), getItemOnBelt(i)))
		continue;
	    adopted[i] = false;
	    renderStepX[i] = renderStepY[i] = renderStepZ[i] = 0;
	    renderDirection[i] = null;
	    if (old != null) {
		Direction dir = old.dir();
		if (level.getBlockEntity(getNextPos(level,
			dir != null ? dir : getDirectionForNext())) instanceof GenericTileConveyorBelt next)
		    next.receiveHandoff(old);
	    }
	}
	pendingHandoffs.removeIf(this::adoptHandoff);
    }

    private void receiveHandoff(Handoff handoff) {
	if (!adoptHandoff(handoff))
	    pendingHandoffs.add(handoff);
    }

    /**
     * The server places a handed-off stack at the edge, which can be a tick away
     * from where this client already drew it. Continue from the drawn position so
     * the stack doesn't stall or jump. Returns false if the stack hasn't arrived
     * here yet.
     */
    private boolean adoptHandoff(Handoff handoff) {
	double tolerance = 2 * properties.conveyorClass.speed / 16 + 0.15;
	double best = tolerance * tolerance;
	int slot = -1;
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    if (adopted[i] || !ItemStack.matches(getItemOnBelt(i), handoff.stack()))
		continue;
	    Location at = location(i).getValue();
	    double dx = at.x() - handoff.at().x(), dy = at.y() - handoff.at().y(), dz = at.z() - handoff.at().z();
	    double distance = dx * dx + dy * dy + dz * dz;
	    if (distance <= best) {
		best = distance;
		slot = i;
	    }
	}
	if (slot < 0)
	    return false;
	location(slot).getValue().set(handoff.at());
	renderStepX[slot] = handoff.stepX();
	renderStepY[slot] = handoff.stepY();
	renderStepZ[slot] = handoff.stepZ();
	adopted[slot] = true;
	return true;
    }

    @Override
    public void onEntityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
	if (entity instanceof ItemEntity item) {
	    if (!isRemoved() && entity.tickCount > 10 && !level.isClientSide())
		takeItemEntity(item);
	} else if (running.getValue() && entity instanceof LivingEntity living
		&& living.getOnPos().equals(getBlockPos())) {
	    pushLiving(level, living);
	}
    }

    private void takeItemEntity(ItemEntity item) {
	ItemStack stack = item.getItem().copy();
	stack.shrink(addItemOnBelt(stack, new Location(item.position())).getCount());
	item.setItem(stack);
    }

    /**
     * The moving tread carries players (on their own client, while it moves) and
     * mobs (on the server).
     */
    private void pushLiving(Level level, LivingEntity living) {
	boolean player = living instanceof Player;
	if ((player ? !level.isClientSide() || !isTreadMoving() : level.isClientSide())
		|| living.getY() - living.getOnPos().getY() > BlockConveyorBelt.MAX_Y
		|| living.getItemBySlot(EquipmentSlot.FEET).is(VoltaicTags.Items.INSULATES_PLAYER_FEET))
	    return;
	Direction dir = getDirectionForNext();
	double speed = properties.conveyorClass.speed / 16.0;
	living.push(new Vec3(dir.getStepX() * speed, 0, dir.getStepZ() * speed));
    }

    @Override
    public void onBlockDestroyed(Level level) {
	if (level.isClientSide())
	    return;
	for (int i = 0; i < CARGO_CAPACITY; i++) {
	    ItemStack stack = getItemOnBelt(i);
	    if (stack.isEmpty())
		continue;
	    setItemOnBelt(i, ItemStack.EMPTY);
	    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
	}
    }

    // ------------------------------------------------------------------ saving and
    // loading

    @Override
    public void saveAdditional(ValueOutput output) {
	super.saveAdditional(output);
	output.putInt("conveyorwait", wait);
    }

    @Override
    public void loadAdditional(ValueInput input) {
	// 1.21.8 bridge: reconstruct the saved CompoundTag from the ValueInput (the
	// flat root-key shape Volt's
	// GenericTile stores via ValueOutputExtension.store), apply legacy inventory
	// padding to it, then hand
	// the padded tag to Volt's loader through a TagValueInput so the component
	// layer still sees the full
	// cargo slot count. ProblemReporter.DISCARDING drops decode diagnostics for
	// this reconstruction only.
	CompoundTag reconstructed = new CompoundTag();
	for (String key : input.keySet()) {
	    input.read(key, ExtraCodecs.NBT).ifPresent(tag -> reconstructed.put(key, tag));
	}
	padLegacyInventory(reconstructed);

	Level level = this.level;
	boolean client = level != null && level.isClientSide();
	Handoff[] before = level != null && client ? snapshotCargo(level) : null;
	super.loadAdditional(TagValueInput.create(ProblemReporter.DISCARDING, input.lookup(), reconstructed));
	wait = input.getIntOr("conveyorwait", 0);
	if (level != null && before != null)
	    reconcileAfterSync(level, before);
    }

    /**
     * Older saves have a shorter inventory. Voltaic restores the saved length, so
     * extend it with empty cargo slots.
     */
    private void padLegacyInventory(CompoundTag compound) {
	// 1.21.5: getCompound returns Optional, so a missing tag no longer yields an
	// empty tag that
	// quietly reads back as 0 — bail out instead, which is what the old chain
	// effectively did.
	CompoundTag inventory = compound.getCompound(PropertyManager.NBT_KEY)
		.flatMap(tag -> tag.getCompound("machineinventory")).orElse(null);
	if (inventory == null)
	    return;
	int size = inventory.getIntOr("size", 0), fullSize = properties.invSize + CARGO_CAPACITY - 1;
	if (!inventory.contains("size") || size < properties.invSize || size >= fullSize)
	    return;
	for (int i = size; i < fullSize; i++)
	    inventory.put(Integer.toString(i), new CompoundTag());
	inventory.putInt("size", fullSize);
    }

}
