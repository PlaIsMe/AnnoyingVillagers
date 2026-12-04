/**
 * Opt-in client cloth capes. All physics and mesh state is local to the client; no packets or
 * vanilla cape mixins are needed. A profile supplies grid resolution, block dimensions, gravity,
 * bending stiffness and airflow. A texture covers the whole cloth (UV 0..1), with a shaded lining.
 *
 * <p>For a humanoid or ModelRig mob renderer, add a {@link com.pla.annoyinglib.client.cape.PhysicsCapeLayer}
 * with your profile, texture, eligibility predicate and torso-local attachment in block units.
 * The layer follows the rendered torso, including animation, crouching and render scaling.
 * Override its {@code attach} method for a different attachment transform.</p>
 *
 * <p>For players, call {@link com.pla.annoyinglib.client.cape.PlayerPhysicsCapeLayer#install}
 * from Forge's client MOD-bus {@code EntityRenderersEvent.AddLayers}, for every skin returned
 * by {@code event.getSkins()}. Supply a predicate for your equipped item/cosmetic. Multiple
 * profiles share one adapter; first matching registration wins. Unequipped players use their
 * original account cape. Third-party replacements of the vanilla cape layer are left intact.</p>
 *
 * <p>Simulation uses a 120 Hz fixed step, interpolated rendering, structural/shear/bending
 * constraints, gravity, airflow and a torso/hip collision envelope. The shoulder row is pinned.
 * Pausing and repeated passes do not advance physics. Teleports, long visibility gaps and world
 * changes reset transient state. This is a visual cloth approximation; it does not collide with
 * world blocks, other entities, or every individual animated limb.</p>
 */
package com.pla.annoyinglib.client.cape;
