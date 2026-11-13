package gg.saki.kiban.util.hologram;

import gg.saki.kiban.entity.type.hologram.line.HologramLine;
import gg.saki.kiban.entity.type.hologram.render.Billboard;
import lombok.experimental.UtilityClass;
import org.bukkit.Location;
import org.bukkit.util.Vector;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * @author ROH0N
 */
@UtilityClass
public class LineGeometry {

    public final float MAX_HITBOX_WIDTH = 2.5f;

    private final float MIN_HITBOX_SIZE = 0.25f;


    public double raycast(HologramLine line, Location anchor, Location eye, Billboard billboard, double maxDistance) {
        Quaternionf facing = facing(billboard, anchor.getYaw(), anchor.getPitch(), eye.getYaw(), eye.getPitch());
        Quaternionf rotation = new Quaternionf(facing).mul(line.leftRotation());

        Vector3f offset = centre(line, facing);
        double cx = anchor.getX() + offset.x;
        double cy = anchor.getY() + offset.y;
        double cz = anchor.getZ() + offset.z;

        Vector3f normal = rotation.transform(new Vector3f(0f, 0f, 1f));
        Vector direction = eye.getDirection();

        double facingness = direction.getX() * normal.x + direction.getY() * normal.y + direction.getZ() * normal.z;
        if (Math.abs(facingness) < 1.0E-4) {
            return -1;
        }

        double distance = ((cx - eye.getX()) * normal.x + (cy - eye.getY()) * normal.y + (cz - eye.getZ()) * normal.z) / facingness;
        if (distance < 0 || distance > maxDistance) {
            return -1;
        }

        double hx = eye.getX() + direction.getX() * distance - cx;
        double hy = eye.getY() + direction.getY() * distance - cy;
        double hz = eye.getZ() + direction.getZ() * distance - cz;

        Vector3f right = rotation.transform(new Vector3f(1f, 0f, 0f));
        Vector3f up = rotation.transform(new Vector3f(0f, 1f, 0f));

        double across = hx * right.x + hy * right.y + hz * right.z;
        double along = hx * up.x + hy * up.y + hz * up.z;

        return Math.abs(across) <= line.approximateWidth() / 2 && Math.abs(along) <= line.approximateHeight() / 2
                ? distance
                : -1;
    }

    public Hitbox hitbox(HologramLine line, Location anchor, Billboard billboard) {
        Quaternionf facing = billboard == Billboard.FIXED
                ? facing(billboard, anchor.getYaw(), anchor.getPitch(), 0f, 0f)
                : new Quaternionf();
        Quaternionf rotation = new Quaternionf(facing).mul(line.leftRotation());

        Vector3f halfWidth = rotation.transform(new Vector3f((float) line.approximateWidth() / 2f, 0f, 0f));
        Vector3f halfHeight = rotation.transform(new Vector3f(0f, (float) line.approximateHeight() / 2f, 0f));

        float extentX = Math.abs(halfWidth.x) + Math.abs(halfHeight.x);
        float extentY = Math.abs(halfWidth.y) + Math.abs(halfHeight.y);
        float extentZ = Math.abs(halfWidth.z) + Math.abs(halfHeight.z);

        float width = Math.min(Math.max(2f * Math.max(extentX, extentZ), MIN_HITBOX_SIZE), MAX_HITBOX_WIDTH);
        float height = Math.max(2f * extentY, MIN_HITBOX_SIZE);

        Vector3f offset = centre(line, facing);
        return new Hitbox(anchor.clone().add(offset.x, offset.y - height / 2f, offset.z), width, height);
    }

    public Quaternionf facing(Billboard billboard, float yaw, float pitch, float cameraYaw, float cameraPitch) {
        float entityY = (float) Math.toRadians(-yaw);
        float entityX = (float) Math.toRadians(pitch);
        float cameraY = (float) Math.toRadians(-(cameraYaw - 180f));
        float cameraX = (float) Math.toRadians(-cameraPitch);

        switch (billboard) {
            case FIXED:
                return new Quaternionf().rotationYXZ(entityY, entityX, 0f);
            case HORIZONTAL:
                return new Quaternionf().rotationYXZ(entityY, cameraX, 0f);
            case VERTICAL:
                return new Quaternionf().rotationYXZ(cameraY, entityX, 0f);
            default:
                return new Quaternionf().rotationYXZ(cameraY, cameraX, 0f);
        }
    }

    private Vector3f centre(HologramLine line, Quaternionf facing) {
        Vector3f centre = line.leftRotation().transform(new Vector3f(0f, (float) line.centerOffset(), 0f));
        centre.add(line.getTransX(), line.getTransY(), line.getTransZ());
        return facing.transform(centre);
    }

    public static class Hitbox {

        private final Location location;
        private final float width;
        private final float height;

        public Hitbox(Location location, float width, float height) {
            this.location = location;
            this.width = width;
            this.height = height;
        }

        public Location getLocation() {
            return this.location;
        }

        public float getWidth() {
            return this.width;
        }

        public float getHeight() {
            return this.height;
        }
    }
}
