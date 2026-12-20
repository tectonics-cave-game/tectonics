package game.tectonics;

/**
 * Shared Box2D collision filter category bitmasks used to control which fixtures
 * physically collide or generate contact callbacks.
 *
 * <p>Box2D only lets two fixtures interact when both masks include the other's
 * category: {@code (a.categoryBits & b.maskBits) != 0 && (b.categoryBits & a.maskBits) != 0}.
 */
public final class CollisionCategories {
    /**
     * Static cavern/tilemap geometry. Assigned to 0x0001 to match Box2D's default
     * categoryBits so fixtures that do not explicitly set a filter still count as terrain.
     */
    public static final short TERRAIN = 0x0001;

    /** Solid player capsule body (collides with terrain, not zombies). */
    public static final short PLAYER = 0x0002;

    /** Solid zombie capsule body (collides with terrain, not the player). */
    public static final short ZOMBIE = 0x0004;

    /** Player sensor fixture used to detect lethal overlap with zombies. */
    public static final short PLAYER_HURTBOX = 0x0008;

    /** Zombie sensor fixture used to detect lethal overlap with the player. */
    public static final short ZOMBIE_HITBOX = 0x0010;

    /** Bat sensor fixture used to detect lethal overlap with the player. */
    public static final short BAT_HITBOX = 0x0040;

    /**
     * Solid bat body fixture (only interacts with terrain once a dying bat
     * switches from KinematicBody to DynamicBody to land on the floor).
     */
    public static final short BAT = 0x0080;

    /**
     * Ground-detection foot sensors. Kept separate from PLAYER/ZOMBIE so standing on
     * or brushing another entity never triggers a grounded contact.
     */
    public static final short FOOT_SENSOR = 0x0020;

    // Prevent instantiation; this class only holds bitmask constants.
    private CollisionCategories() {}
}
