package game.tectonics;

import com.badlogic.ashley.core.ComponentMapper;
import com.badlogic.ashley.core.Family;

import game.tectonics.components.AnimatedComponent;
import game.tectonics.components.BatComponent;
import game.tectonics.components.CollisionComponent;
import game.tectonics.components.ControllableComponent;
import game.tectonics.components.GrappleComponent;
import game.tectonics.components.PositionComponent;
import game.tectonics.components.VisibleComponent;

/** A collection of Ashley component mappers and families. */
public final class Mapper {
    public static final ComponentMapper<AnimatedComponent> animated
        = ComponentMapper.getFor(AnimatedComponent.class);
    public static final ComponentMapper<BatComponent> bat
        = ComponentMapper.getFor(BatComponent.class);
    public static final ComponentMapper<CollisionComponent>  collision
        = ComponentMapper.getFor(CollisionComponent.class);
    public static final ComponentMapper<ControllableComponent>  controllable
        = ComponentMapper.getFor(ControllableComponent.class);
    public static final ComponentMapper<GrappleComponent> grapple
        = ComponentMapper.getFor(GrappleComponent.class);
    public static final ComponentMapper<PositionComponent>  position
        = ComponentMapper.getFor(PositionComponent.class);
    public static final ComponentMapper<VisibleComponent> visible
        = ComponentMapper.getFor(VisibleComponent.class);

    /** entities that are animated and visible. */
    public static final Family animatedFamily
        = Family.all(AnimatedComponent.class, VisibleComponent.class).get();
    /** bat entities with physics collision and position. */
    public static final Family batFamily
        = Family.all(BatComponent.class, CollisionComponent.class, PositionComponent.class).get();
    /** entities capable of grappling with physics collision and position. */
    public static final Family grappleFamily
        = Family.all(GrappleComponent.class, CollisionComponent.class, PositionComponent.class).get();
    /** entities with a position and collision. */
    public static final Family collidableFamily
        = Family.all(CollisionComponent.class, PositionComponent.class).get();
    /** entities that are controllable and have collision. */
    public static final Family controllableFamily
        = Family.all(ControllableComponent.class, CollisionComponent.class).get();
    /** entities that are visible and have a position. */
    public static final Family visibleFamily
        = Family.all(VisibleComponent.class, PositionComponent.class).get();
    /** entities that are visible and controllable. */
    public static final Family visibleControllable
        = Family.all(ControllableComponent.class, VisibleComponent.class).get();
}
