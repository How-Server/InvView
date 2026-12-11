package us.potatoboy.invview.gui;

import eu.pb4.sgui.api.gui.SimpleGui;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import us.potatoboy.invview.InvView;
import us.potatoboy.invview.integration.HuskSyncHook;

public class SavingPlayerDataGui extends SimpleGui {
    private final ServerPlayer savedPlayer;
    @Nullable
    private final Container offlineContainer;
    private final boolean isInventory;

    /**
     * Constructs a new simple container gui for the supplied player.
     *
     * @param type                        the screen handler that the client should display
     * @param player                      the player to server this gui to
     */
    public SavingPlayerDataGui(MenuType<?> type, ServerPlayer player, ServerPlayer savedPlayer) {
        this(type, player, savedPlayer, null, false);
    }

    /**
     * Gui for an offline player's HuskSync data; changes are written back to HuskSync on close.
     */
    public SavingPlayerDataGui(MenuType<?> type, ServerPlayer player, ServerPlayer savedPlayer,
                               @Nullable Container offlineContainer, boolean isInventory) {
        super(type, player, false);
        this.savedPlayer = savedPlayer;
        this.offlineContainer = offlineContainer;
        this.isInventory = isInventory;
    }

    @Override
    public void onRemoved() {
        if (this.offlineContainer != null) {
            ItemStack[] contents = new ItemStack[this.offlineContainer.getContainerSize()];
            for (int i = 0; i < contents.length; i++) {
                contents[i] = this.offlineContainer.getItem(i);
            }
            new HuskSyncHook().setData(this.savedPlayer, contents, this.isInventory);
        } else {
            InvView.savePlayerData(this.savedPlayer);
        }
    }
}
