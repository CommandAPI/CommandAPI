package dev.jorel.commandapi.test;

import dev.jorel.commandapi.InternalSpigotConfig;
import dev.jorel.commandapi.nms.NMS_26_3;
import dev.jorel.commandapi.nms.NMS_26_Common;
import dev.jorel.commandapi.nms.SpigotNMS_26_3;
import org.bukkit.craftbukkit.block.data.CraftBlockData;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

/**
 * The Spigot platform for testing. This is the real {@link SpigotNMS_26_3}, except that its Bukkit NMS implementation
 * uses the {@link MockRegistries} and is wrapped in a {@link MockNMS}.
 * <p>
 * Since 26.1, {@link SpigotNMS_26_3#bukkitNMS()} has to return an {@link NMS_26_Common}, so it can't return the
 * {@link MockNMS} like the test implementations for older versions do. Instead, it returns the Bukkit NMS
 * implementation that the {@link MockNMS} wraps, which uses the mocked {@code MinecraftServer}. That way, the parts of
 * {@link SpigotNMS_26_3} that use {@link #bukkitNMS()} (chat arguments, the command registration strategy, etc.)
 * work as they are. The CommandAPI itself uses the {@link MockNMS}.
 */
public class TestSpigotNMS_26_3 extends SpigotNMS_26_3 {
	// This must not have an initializer. It is set by bukkitNMS(), which CommandAPISpigot's constructor
	//  calls before this class's field initializers would run.
	private MockNMS mockNMS;

	public TestSpigotNMS_26_3(InternalSpigotConfig config) {
		super(config);

		// CommandAPISpigot's constructor sets the NMS to bukkitNMS(), which is the NMS that MockNMS wraps
		this.nms = getMockNMS();
	}

	private MockNMS getMockNMS() {
		if (mockNMS == null) {
			// Same as SpigotNMS_26_3, but with the test registries instead of the CraftServer's
			mockNMS = new MockNMS(new NMS_26_3(MockRegistries::commandBuildContext, CraftItemStack::asBukkitCopy, CraftBlockData::fromData));
		}
		return mockNMS;
	}

	@Override
	public NMS_26_3 bukkitNMS() {
		// MockNMS spies on the NMS it wraps, so that the NMS uses the mocked MinecraftServer
		return (NMS_26_3) getMockNMS().baseNMS;
	}
}
