package me.b1spect.b1guard.packet;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.comphenix.protocol.events.ListenerPriority;
import com.comphenix.protocol.events.PacketContainer;
import me.b1spect.b1guard.B1GuardPlugin;
import me.b1spect.b1guard.data.PlayerData;

public class PacketManager {

    private final B1GuardPlugin plugin;

    public PacketManager(B1GuardPlugin plugin) {
        this.plugin = plugin;
        registerListeners();
    }

    private void registerListeners() {
        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Client.POSITION,
                PacketType.Play.Client.POSITION_LOOK,
                PacketType.Play.Client.LOOK,
                PacketType.Play.Client.ARM_ANIMATION
        ) {
            @Override
            public void onPacketReceiving(PacketEvent event) {
                org.bukkit.entity.Player player = event.getPlayer();
                if (player == null) return;
                
                PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(player);
                if (data == null) return;

                if (event.getPacketType() == PacketType.Play.Client.ARM_ANIMATION) {
                    data.addClick();
                    return;
                }

                PacketType type = event.getPacketType();
                boolean isPos = type == PacketType.Play.Client.POSITION || type == PacketType.Play.Client.POSITION_LOOK;
                boolean isLook = type == PacketType.Play.Client.LOOK || type == PacketType.Play.Client.POSITION_LOOK;

                double x = isPos ? event.getPacket().getDoubles().read(0) : data.getMovementProcessor().getX();
                double y = isPos ? event.getPacket().getDoubles().read(1) : data.getMovementProcessor().getY();
                double z = isPos ? event.getPacket().getDoubles().read(2) : data.getMovementProcessor().getZ();

                float yaw = isLook ? event.getPacket().getFloat().read(0) : data.getMovementProcessor().getYaw();
                float pitch = isLook ? event.getPacket().getFloat().read(1) : data.getMovementProcessor().getPitch();

                boolean onGround = event.getPacket().getBooleans().read(0);

                data.getMovementProcessor().handle(x, y, z, yaw, pitch, onGround, isPos, isLook);
                data.getVelocityProcessor().onTick();
                
                if (data.isCancelMovement()) {
                    event.setCancelled(true);
                    data.setCancelMovement(false);
                    // Force teleport back to valid location
                    org.bukkit.Bukkit.getScheduler().runTask(plugin, () -> {
                        org.bukkit.Location loc = event.getPlayer().getLocation();
                        loc.setY(loc.getY() + 0.000001);
                        event.getPlayer().teleport(loc);
                    });
                }
            }
        });

        ProtocolLibrary.getProtocolManager().addPacketListener(new PacketAdapter(
                plugin,
                ListenerPriority.NORMAL,
                PacketType.Play.Server.ENTITY_VELOCITY
        ) {
            @Override
            public void onPacketSending(PacketEvent event) {
                try {
                    if (event.getPlayer() == null) return;
                    PlayerData data = B1GuardPlugin.getInstance().getPlayerDataManager().getPlayerData(event.getPlayer());
                    if (data == null) return;

                    int entityId = event.getPacket().getIntegers().read(0);
                    if (entityId != event.getPlayer().getEntityId()) return;

                    double x = event.getPacket().getIntegers().read(1) / 8000.0;
                    double y = event.getPacket().getIntegers().read(2) / 8000.0;
                    double z = event.getPacket().getIntegers().read(3) / 8000.0;

                    data.getVelocityProcessor().handleServerVelocity(x, y, z);
                } catch (Exception e) {
                }
            }
        });
    }
}
