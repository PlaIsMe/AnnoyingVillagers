package com.pla.annoyinglib.util;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Optional;

public final class ProfileData {
    private ProfileData() {}

    public static CompoundTag write(GameProfile profile) {
        CompoundTag tag = new CompoundTag();
        tag.putString("Name", profile.getName());
        tag.putUUID("Id", profile.getId());
        CompoundTag properties = new CompoundTag();
        profile.getProperties().asMap().forEach((key, values) -> {
            var entries = new net.minecraft.nbt.ListTag();
            for (Property property : values) {
                CompoundTag entry = new CompoundTag();
                entry.putString("Value", property.value());
                if (property.hasSignature()) entry.putString("Signature", property.signature());
                entries.add(entry);
            }
            properties.put(key, entries);
        });
        tag.put("Properties", properties);
        return tag;
    }

    public static Optional<GameProfile> read(CompoundTag tag) {
        if (!tag.hasUUID("Id") || !tag.contains("Name", Tag.TAG_STRING)) return Optional.empty();
        GameProfile profile = new GameProfile(tag.getUUID("Id"), tag.getString("Name"));
        CompoundTag properties = tag.getCompound("Properties");
        for (String key : properties.getAllKeys()) {
            var entries = properties.getList(key, Tag.TAG_COMPOUND);
            for (int index = 0; index < entries.size(); index++) {
                CompoundTag entry = entries.getCompound(index);
                profile.getProperties().put(key, new Property(key, entry.getString("Value"),
                        entry.contains("Signature", Tag.TAG_STRING) ? entry.getString("Signature") : null));
            }
        }
        return Optional.of(profile);
    }
}
