
package com.hbm.tileentity;

import java.util.HashSet;
import java.util.Set;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.generic.BlockDoorGeneric;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.render.anim.HbmAnimations.Animation;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.machine.TileEntityLockableBase;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.Rotation;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.redstoneoverradio.RORFunctionException;

import com.hbm.tileentity.network.RTTYSystem;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDoorGeneric extends TileEntityLockableBase implements IRORInteractive, IRORValueProvider {

	public static final byte STATE_CLOSED =		0;
	public static final byte STATE_OPEN =		1;
	public static final byte STATE_CLOSING =	2;
	public static final byte STATE_OPENING =	3;

	private static final byte ROR_TARGET_NONE = -1;

	// Also used by the linker's GUI, since there's no door to ask there
	public static final String[] ROR_INFO = new String[] {
		PREFIX_VALUE + "state",
		PREFIX_FUNCTION + "toggle",
		PREFIX_FUNCTION + "open",
		PREFIX_FUNCTION + "close",
	};

	//0: closed, 1: open, 2: closing, 3: opening
	public byte state = STATE_CLOSED;
	protected DoorDecl doorType;
	public int openTicks = 0;
	public long animStartTime = 0;
	public int redstonePower;
	public boolean shouldUseBB = false;
	private byte skinIndex = 0;

	public String rorChannelControl = "";
	public String rorChannelState = "";
	public boolean rorPollingControl = false;
	public boolean rorPollingState = false;
	public long rorLastUpdate = 0;
	public String rorLastTransmittedValue;

	// The last control signal, and whether it was still being received last tick. Needed to tell new signals from repeated ones.
	private String rorLastReceivedValue = "";
	private boolean rorIsContinuedReceivedValue = false;
	private int rorGracePeriod = 0;
	// The state requested via RoR which the door hasn't started moving towards yet. Either STATE_CLOSED, STATE_OPEN or ROR_TARGET_NONE
	private byte rorTargetState = ROR_TARGET_NONE;

	public Set<BlockPos> activatedBlocks = new HashSet<>(4);

	private AudioWrapper audio;
	private AudioWrapper audio2;
	
	public Animation currentAnimation;

	@Override
	public void updateEntity() {
		if(this.getBlockMetadata() < 12) return;
		
		if(this.getDoorType() == null) {
			this.invalidate();
			return;
		}
		
		if(getDoorType().onDoorUpdate() != null) {
			getDoorType().onDoorUpdate().accept(this);
		}
		
		if(state == STATE_OPENING) {
			openTicks++;
			if(openTicks >= getDoorType().timeToOpen()) openTicks = getDoorType().timeToOpen();
			
		} else if(state == STATE_CLOSING) {
			openTicks--;
			if(openTicks <= 0) openTicks = 0;
		}

		if(!worldObj.isRemote) {

			BlockPos pos = new BlockPos(this);

			int[][] ranges = getDoorType().getDoorOpenRanges();
			ForgeDirection dir = ForgeDirection.getOrientation(getBlockMetadata() - BlockDummyable.offset);

			if(state == STATE_OPENING) {

				for(int i = 0; i < ranges.length; i++) {

					int[] range = ranges[i];
					BlockPos startPos = new BlockPos(range[0], range[1], range[2]);
					float time = getDoorType().getDoorRangeOpenTime(openTicks, i);

					for(int j = 0; j < Math.abs(range[3]); j++) {

						if((float)j / (Math.abs(range[3] - 1)) > time)
							break;

						for(int k = 0; k < range[4]; k++) {
							BlockPos add = new BlockPos(0, 0, 0);
							switch(range[5]) {
							case 0: add = new BlockPos(0, k, (int)Math.signum(range[3]) * j); break;
							case 1: add = new BlockPos(k, (int)Math.signum(range[3]) * j, 0); break;
							case 2: add = new BlockPos((int)Math.signum(range[3]) * j, k, 0); break;
							}

							Rotation r = Rotation.getBlockRotation(dir);
							if(dir == Library.POS_X || dir == Library.NEG_X)
								r = r.add(Rotation.CLOCKWISE_180);

							BlockPos finalPos = startPos.add(add).rotate(r).add(pos);

							if(finalPos.equals(pos)) {
								this.shouldUseBB = false;
							} else {
								((BlockDummyable)getBlockType()).makeExtra(worldObj, finalPos.getX(), finalPos.getY(), finalPos.getZ());
							}
						}
					}
				}

			} else if(state == STATE_CLOSING) {

				for(int i = 0; i < ranges.length; i++) {

					int[] range = ranges[i];

					BlockPos startPos = new BlockPos(range[0], range[1], range[2]);
					float time = getDoorType().getDoorRangeOpenTime(openTicks, i);

					for(int j = Math.abs(range[3])-1; j >= 0; j--) {

						if((float)j / (Math.abs(range[3] - 1)) < time)
							break;

						for(int k = 0; k < range[4]; k++) {
							BlockPos add = new BlockPos(0, 0, 0);
							switch(range[5]) {
							case 0: add = new BlockPos(0, k, (int)Math.signum(range[3]) * j); break;
							case 1: add = new BlockPos(k, (int)Math.signum(range[3]) * j, 0); break;
							case 2: add = new BlockPos((int)Math.signum(range[3]) * j, k, 0); break;
							}

							Rotation r = Rotation.getBlockRotation(dir);
							if(dir == Library.POS_X || dir == Library.NEG_X)
								r = r.add(Rotation.CLOCKWISE_180);

							BlockPos finalPos = startPos.add(add).rotate(r).add(pos);

							if(finalPos.equals(pos)) {
								this.shouldUseBB = false;
							} else {
								((BlockDummyable)getBlockType()).removeExtra(worldObj, finalPos.getX(), finalPos.getY(), finalPos.getZ());
							}
						}
					}
				}
			}
			if(state == STATE_OPENING && openTicks == getDoorType().timeToOpen()) {
				state = STATE_OPEN;
			}
			if(state == STATE_CLOSING && openTicks == 0) {
				state = STATE_CLOSED;
			}

			this.networkPackNT(100);

			if(redstonePower == -1 && state == STATE_OPEN) {
				tryToggle(-1);
			} else if(redstonePower > 0 && state == STATE_CLOSED) {
				tryToggle(-1);
			}
			if(redstonePower == -1) {
				redstonePower = 0;
			}

			if(!rorChannelControl.isEmpty()) receiveRORSignal();

			// Commands that arrive while the door is moving have to wait
			if(rorTargetState != ROR_TARGET_NONE && (state == STATE_CLOSED || state == STATE_OPEN)) {
				// Redstone takes priority over RoR, so powered doors stay open. Locked doors ignore redstone, so it doesn't matter there
				boolean heldByRedstone = redstonePower > 0 && !isLocked();
				if(state != rorTargetState && !heldByRedstone) state = rorTargetState == STATE_OPEN ? STATE_OPENING : STATE_CLOSING;
				rorTargetState = ROR_TARGET_NONE;
				markDirty();
			}

			if(!rorChannelState.isEmpty()) {
				String value = provideRORValue(PREFIX_VALUE + "state");
				if(value != null && (rorPollingState || !value.equals(rorLastTransmittedValue))) {
					rorLastTransmittedValue = value;
					RTTYSystem.broadcast(worldObj, rorChannelState, value);
				}
			}
		}
	}

	@Override
	public void serialize(ByteBuf buf) {
		buf.writeByte(state);
		buf.writeByte(skinIndex);
		buf.writeBoolean(shouldUseBB);
	}

	@Override
	public void deserialize(ByteBuf buf) {
		handleNewState(buf.readByte());
		skinIndex = buf.readByte();
		shouldUseBB = buf.readBoolean();
	}

	@Override
	public void onChunkUnload() {
		if(audio != null) {
			audio.stopSound();
			audio = null;
		}
		if(audio2 != null) {
			audio2.stopSound();
			audio2 = null;
		}
	}

	
	// Empty channels mean unused
	public void linkROR(String channelControl, String channelState, boolean pollingControl, boolean pollingState) {
		this.rorChannelControl = channelControl;
		this.rorChannelState = channelState;
		this.rorPollingControl = pollingControl;
		this.rorPollingState = pollingState;

		this.rorLastTransmittedValue = null;
		this.rorLastUpdate = worldObj.getTotalWorldTime() - 1; // Ignore whatever was sent before linking
		this.rorLastReceivedValue = "";
		this.rorIsContinuedReceivedValue = false;
		this.rorTargetState = ROR_TARGET_NONE;
		this.markDirty();
	}

	private void receiveRORSignal() {
		if(rorGracePeriod > 0) rorGracePeriod--;

		RTTYSystem.RTTYChannel chan = RTTYSystem.listen(worldObj, rorChannelControl);
		boolean live = chan != null && chan.timeStamp >= worldObj.getTotalWorldTime() - 1;

		// This includes the last signal that was sent while the door was unloaded, unless we're polling, in which case it's already lost
		if(chan != null && chan.signal != null && chan.timeStamp > rorLastUpdate && (live || !rorPollingControl)) {
			String signal = chan.signal.toString();
			rorLastUpdate = chan.timeStamp;

			if("ping".equalsIgnoreCase(signal) || "pong".equalsIgnoreCase(signal)) return;

			// senders set to polling repeat the same signal every tick, only the first one counts
			boolean isNew = !rorIsContinuedReceivedValue || !signal.equals(rorLastReceivedValue);
			if(isNew || rorIsContinuedReceivedValue != live) markDirty();
			rorLastReceivedValue = signal;
			rorIsContinuedReceivedValue = live;

			if(isNew) {
				try {
					if(!runDoorCommand(PREFIX_FUNCTION + IRORInteractive.getCommand(signal), IRORInteractive.getParams(signal))) {
						// Numbers from multiple senders are added up, so anything above 0 has to count as open
						setRORTarget(IRORInteractive.parseLong(signal) > 0);
					}
				} catch(RORFunctionException ex) { }
			}

		} else if(rorIsContinuedReceivedValue && !live && rorGracePeriod <= 0) {
			rorIsContinuedReceivedValue = false;
			if(rorPollingControl) setRORTarget(false);
			markDirty();
		}
	}

	// Whether the door is open, or going to be once it's done with everything that was requested via RoR
	private boolean isGoingToBeOpen() {
		if(rorTargetState != ROR_TARGET_NONE) return rorTargetState == STATE_OPEN;
		return state == STATE_OPEN || state == STATE_OPENING;
	}

	private void setRORTarget(boolean open) {
		if(isGoingToBeOpen() == open) return;
		this.rorTargetState = open ? STATE_OPEN : STATE_CLOSED;
		this.markDirty();
	}

	@Override
	public String[] getFunctionInfo() {
		return ROR_INFO;
	}

	@Override
	public String provideRORValue(String name) {
		if ((PREFIX_VALUE + "state").equals(name)) {
			switch (state) {
			case STATE_CLOSED:
			case STATE_CLOSING:
				return "0";

			case STATE_OPEN:
			case STATE_OPENING:
				return "1";

			default:
				return null;
			}
		}

		return null;
	}

	@Override
	public String runRORFunction(String name, String[] params) {
		// Anyone can place an RoR torch, so unlike a linked channel (which needs a key to set up) they don't get past the lock
		if(!isLocked()) runDoorCommand(name, params);
		return null;
	}

	// Runs the command regardless of locks, returns false if there is no such command
	private boolean runDoorCommand(String name, String[] params) {
		switch(name) {
		case PREFIX_FUNCTION + "toggle": setRORTarget(!isGoingToBeOpen()); return true;
		case PREFIX_FUNCTION + "open": setRORTarget(true); return true;
		case PREFIX_FUNCTION + "close": setRORTarget(false); return true;
		default: return false;
		}
	}

	public DoorDecl getDoorType() {

		if(this.doorType == null && this.getBlockType() instanceof BlockDoorGeneric)
			this.doorType = ((BlockDoorGeneric) this.getBlockType()).type;

		return this.doorType;
	}

	public boolean tryToggle(EntityPlayer player) {

		if(this.isLocked() && player == null) return false;

		if(state == STATE_CLOSED && redstonePower > 0) {
			//Redstone "power locks" doors, just like minecraft iron doors
			return false;
		}
		
		if(this.state == STATE_CLOSED) {
			if(!worldObj.isRemote && canAccess(player)) this.state = STATE_OPENING;
			return true;
			
		} else if(this.state == STATE_OPEN) {
			if(!worldObj.isRemote && canAccess(player)) this.state = STATE_CLOSING;
			return true;
		}
		return false;
	}

	public boolean tryToggle(int passcode) {
		if(this.isLocked() && passcode != this.lock) return false;
		
		if(this.state == STATE_CLOSED) {
			if(!worldObj.isRemote) this.state = STATE_OPENING;
			return true;
			
		} else if(this.state == STATE_OPEN) {
			if(!worldObj.isRemote) this.state = STATE_CLOSING;
			return true;
		}
		return false;
	}

	@SideOnly(Side.CLIENT)
	public void handleNewState(byte state) {

		if(this.state != state) {
			DoorDecl doorType = getDoorType();

			if(this.state == STATE_CLOSED && state == STATE_OPENING) { // Door transitioning to open
				if(audio != null) {
					audio.stopSound();
					audio.setKeepAlive(0);
				}

				if(doorType.getOpenSoundLoop() != null) {
					audio = MainRegistry.proxy.getLoopedSound(doorType.getOpenSoundLoop(), xCoord, yCoord, zCoord, getVolume(), 10F, 1F);
					audio.startSound();
				}

				if(doorType.getOpenSoundStart() != null) {
					worldObj.playSound(xCoord, yCoord, zCoord, doorType.getOpenSoundStart(), getVolume(), 1F, false);
				}

				if(doorType.getSoundLoop2() != null) {
					if(audio2 != null) audio2.stopSound();

					audio2 = MainRegistry.proxy.getLoopedSound(doorType.getSoundLoop2(), xCoord, yCoord, zCoord, getVolume(), 10F, 1F);
					audio2.startSound();
				}
			}

			if(this.state == STATE_OPEN && state == STATE_CLOSING) { // Door transitioning to closed
				if(audio != null) {
					audio.stopSound();
				}

				if(doorType.getCloseSoundLoop() != null) {
					audio = MainRegistry.proxy.getLoopedSound(doorType.getCloseSoundLoop(), xCoord, yCoord, zCoord, getVolume(), 10F, 1F);
					audio.startSound();
				}

				if(doorType.getCloseSoundStart() != null) {
					worldObj.playSound(xCoord, yCoord, zCoord, doorType.getCloseSoundStart(), getVolume(), 1F, false);
				}

				if(doorType.getSoundLoop2() != null) {
					if(audio2 != null) audio2.stopSound();

					audio2 = MainRegistry.proxy.getLoopedSound(doorType.getSoundLoop2(), xCoord, yCoord, zCoord, getVolume(), 10F, 1F);
					audio2.startSound();
				}
			}

			if(state == STATE_OPEN || state == STATE_CLOSED) { // Door finished any transition
				if(audio != null) {
					audio.stopSound();
					audio = null;
				}
				if(audio2 != null) {
					audio2.stopSound();
					audio2 = null;
				}
			}

			if(this.state == STATE_OPENING && state == STATE_OPEN) { // Door finished transitioning to open
				if(doorType.getOpenSoundEnd() != null) {
					worldObj.playSound(xCoord, yCoord, zCoord, doorType.getOpenSoundEnd(), getVolume(), 1F, false);
				}
			}

			if(this.state == STATE_CLOSING && state == STATE_CLOSED) { // Door finished transitioning to closed
				if(doorType.getCloseSoundEnd() != null) {
					worldObj.playSound(xCoord, yCoord, zCoord, doorType.getCloseSoundEnd(), getVolume(), 1F, false);
				}
			}


			this.state = state;
			
			if(state == STATE_OPENING || state == STATE_CLOSING) {
				animStartTime = System.currentTimeMillis();
				currentAnimation = this.doorType.getSEDNAAnim(state, this.skinIndex);
			}
		}
	}
	
	public float getVolume() {
		return getVolume(doorType.getSoundVolume());
	}

	public int getSkinIndex() {
		return skinIndex;
	}

	public boolean cycleSkinIndex() {
		if(!getDoorType().hasSkins()) return false;
		this.skinIndex++;
		this.skinIndex %= getDoorType().getSkinCount();
		this.markDirty();
		return true;
	}

	/**Useful for logic block interactions, as a way to close/open doors**/
	public void open(){
		if(state == STATE_CLOSED) state = STATE_OPENING;
	}

	public void close() {
		if(state == STATE_OPEN) state = STATE_CLOSING;
	}

	@Override
	public AxisAlignedBB getRenderBoundingBox() {
		return INFINITE_EXTENT_AABB;
	}

	@Override
	public double getMaxRenderDistanceSquared() {
		return 65536D;
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		this.state = tag.getByte("state");
		this.openTicks = tag.getInteger("openTicks");
		this.animStartTime = tag.getInteger("animStartTime");
		this.redstonePower = tag.getInteger("redstoned");
		this.shouldUseBB = tag.getBoolean("shouldUseBB");
		this.skinIndex = tag.getByte("skin");
		this.rorChannelControl = tag.getString("rorChanC");
		this.rorChannelState = tag.getString("rorChanS");
		this.rorPollingControl = tag.getBoolean("rorPollC");
		this.rorPollingState = tag.getBoolean("rorPollS");
		this.rorLastTransmittedValue = null;
		this.rorLastUpdate = tag.getLong("rorLastUpdate");
		this.rorLastReceivedValue = tag.getString("rorLastSignal");
		this.rorIsContinuedReceivedValue = tag.getBoolean("rorReceiving");
		this.rorTargetState = tag.hasKey("rorTarget") ? tag.getByte("rorTarget") : ROR_TARGET_NONE;
		this.rorGracePeriod = 40;  // 2 seconds pause before we consider the signal lost
		NBTTagCompound activatedBlocks = tag.getCompoundTag("activatedBlocks");
		this.activatedBlocks.clear();
		for(int i = 0; i < activatedBlocks.func_150296_c().size() / 3; i++) {
			this.activatedBlocks.add(new BlockPos(activatedBlocks.getInteger("x" + i), activatedBlocks.getInteger("y" + i), activatedBlocks.getInteger("z" + i)));
		}
		super.readFromNBT(tag);
	}

	@Override
	public void writeToNBT(NBTTagCompound tag) {
		super.writeToNBT(tag);

		tag.setByte("state", state);
		tag.setInteger("openTicks", openTicks);
		tag.setLong("animStartTime", animStartTime);
		tag.setInteger("redstoned", redstonePower);
		tag.setBoolean("shouldUseBB", shouldUseBB);
		if(getDoorType().hasSkins())
			tag.setByte("skin", skinIndex);
		tag.setString("rorChanC", rorChannelControl);
		tag.setString("rorChanS", rorChannelState);
		tag.setBoolean("rorPollC", rorPollingControl);
		tag.setBoolean("rorPollS", rorPollingState);
		tag.setLong("rorLastUpdate", rorLastUpdate);
		tag.setString("rorLastSignal", rorLastReceivedValue);
		tag.setBoolean("rorReceiving", rorIsContinuedReceivedValue);
		tag.setByte("rorTarget", rorTargetState);
		NBTTagCompound activatedBlocks = new NBTTagCompound();
		int i = 0;
		for(BlockPos p : this.activatedBlocks) {
			activatedBlocks.setInteger("x" + i, p.getX());
			activatedBlocks.setInteger("y" + i, p.getY());
			activatedBlocks.setInteger("z" + i, p.getZ());
			i++;
		}
		tag.setTag("activatedBlocks", activatedBlocks);
	}

	@Override
	public void validate() {
		super.validate();
	}

	@Override
	public void invalidate() {
		super.invalidate();
		if(audio != null) {
			audio.stopSound();
			audio = null;
		}
		if(audio2 != null) {
			audio2.stopSound();
			audio2 = null;
		}
	}

	public void updateRedstonePower(int x, int y, int z) {
		//Drillgon200: Best I could come up with without having to use dummy tile entities
		BlockPos pos = new BlockPos(x, y, z);
		boolean powered = worldObj.isBlockIndirectlyGettingPowered(x, y, z);
		boolean contained = activatedBlocks.contains(pos);
		if(!contained && powered) {
			activatedBlocks.add(pos);
			if(redstonePower == -1) {
				redstonePower = 0;
			}
			redstonePower++;
		} else if(contained && !powered) {
			activatedBlocks.remove(pos);
			redstonePower--;
			if(redstonePower == 0) {
				redstonePower = -1;
			}
		}
	}

}
