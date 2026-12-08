package com.pla.annoyinglib.rig;

/** Entity-specific combat phases can suppress melee without freezing movement or other goals. */
public interface RigCombatPolicy {
    default boolean allowsRigMelee() { return true; }
    default RigLocomotionStyle overrideRigLocomotion() { return null; }
    default boolean allowsRigShieldGuard() { return true; }
}
