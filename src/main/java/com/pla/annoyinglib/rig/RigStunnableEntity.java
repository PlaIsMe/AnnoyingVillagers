package com.pla.annoyinglib.rig;

public interface RigStunnableEntity {
    default boolean allowsRigStun() {
        return true;
    }
}
