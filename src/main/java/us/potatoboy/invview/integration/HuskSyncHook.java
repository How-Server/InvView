package us.potatoboy.invview.integration;

import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.william278.husksync.api.FabricHuskSyncAPI;
import net.william278.husksync.data.DataSnapshot;
import net.william278.husksync.data.FabricData;
import net.william278.husksync.redis.RedisManager;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

public class HuskSyncHook {

    private final FabricHuskSyncAPI huskSyncAPI = FabricHuskSyncAPI.getInstance();

    private <T> CompletableFuture<T> getData(ServerPlayerEntity player, Function<DataSnapshot.Unpacked, Optional<T>> extractor, T defaultValue) {
        return huskSyncAPI.getUser(player.getUuid())
                .thenCompose(optionalUser -> optionalUser.map(user -> huskSyncAPI.getCurrentData(user)
                                .thenApply(optionalSnapshot -> optionalSnapshot.flatMap(extractor).orElse(defaultValue))
                        ).orElseGet(() -> CompletableFuture.completedFuture(defaultValue)));
    }

    public void setData(ServerPlayerEntity player, ItemStack[] contents) {
        huskSyncAPI.getUser(player.getUuid()).thenAccept(optionalUser -> optionalUser.ifPresent(user ->
                huskSyncAPI.getCurrentData(user).thenAccept(optionalSnapshot -> optionalSnapshot.ifPresent(snapshot -> {
            if (contents.length == 45) {
                snapshot.getInventory()
                        .ifPresent(inv -> ((FabricData.Items.Inventory) inv).setContents(contents));
            } else {
                snapshot.getEnderChest()
                        .ifPresent(ec -> ((FabricData.Items.EnderChest) ec).setContents(contents));
            }
            snapshot.setSaveCause(DataSnapshot.SaveCause.INVENTORY_COMMAND);
            huskSyncAPI.updateSnapshot(user, snapshot);
            RedisManager redisManager = huskSyncAPI.getPlugin().getRedisManager();
            redisManager.clearUserData(user);
        }))));
    }

    public CompletableFuture<ItemStack[]> getInventory(ServerPlayerEntity player) {
        return getData(player, snapshot -> snapshot.getInventory().map(inventory -> ((FabricData.Items.Inventory) inventory).getContents()), new ItemStack[0]);
    }

    public CompletableFuture<ItemStack[]> getEnderChest(ServerPlayerEntity player) {
        return getData(player, snapshot -> snapshot.getEnderChest().map(enderChest -> ((FabricData.Items.EnderChest) enderChest).getContents()), new ItemStack[0]);
    }
}