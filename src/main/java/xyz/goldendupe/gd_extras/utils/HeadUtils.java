package xyz.goldendupe.gd_extras.utils;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ResolvableProfile;
import org.bukkit.OfflinePlayer;
import org.bukkit.inventory.ItemStack;

import java.util.concurrent.CompletableFuture;

public class HeadUtils {
    public static CompletableFuture<ItemStack> updateHead(ItemStack head, OfflinePlayer profile) {
        return updateHead(head, profile.getPlayerProfile());
    }

    public static CompletableFuture<ItemStack> updateHead(ItemStack head, PlayerProfile profile) {
        return profile.update().thenApply(updatedProfile -> {
            ProfileProperty textures = updatedProfile.getProperties().stream()
                    .filter(prop -> prop.getName().equals("textures"))
                    .findFirst()
                    .orElse(null);

            if (textures != null) {
                ResolvableProfile staticProfile = ResolvableProfile.resolvableProfile()
                        .addProperty(textures)
                        .build();

                head.setData(DataComponentTypes.PROFILE, staticProfile);
            }
            return head;
        });
    }

    public static ItemStack updateHeadNoFetch(ItemStack head, OfflinePlayer profile) {
        return updateHeadNoFetch(head, profile.getPlayerProfile());
    }


    public static ItemStack updateHeadNoFetch(ItemStack head, PlayerProfile profile) {
        ProfileProperty textures = profile.getProperties().stream()
                .filter(prop -> prop.getName().equals("textures"))
                .findFirst()
                .orElse(null);

        if (textures != null) {
            ResolvableProfile staticProfile = ResolvableProfile.resolvableProfile()
                    .addProperty(textures)
                    .build();

            head.setData(DataComponentTypes.PROFILE, staticProfile);
        }
        return head;
    }
}