package gg.saki.kiban.util.cuboid;

import lombok.Data;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;

import java.util.Iterator;

/**
 * @author ROH0N
 */
@Data
public class Cuboid implements Iterable<Block> {

    private final World world;
    private final int x1;
    private final int y1;
    private final int z1;
    private final int x2;
    private final int y2;
    private final int z2;

    public Cuboid(World world, int x1, int y1, int z1, int x2, int y2, int z2) {
        this.world = world;
        this.x1 = x1;
        this.y1 = y1;
        this.z1 = z1;
        this.x2 = x2;
        this.y2 = y2;
        this.z2 = z2;
    }

    public Cuboid(Location first, Location second) {
        this(
                first.getWorld(),
                Math.min(first.getBlockX(), second.getBlockX()),
                Math.min(first.getBlockY(), second.getBlockY()),
                Math.min(first.getBlockZ(), second.getBlockZ()),
                Math.max(first.getBlockX(), second.getBlockX()),
                Math.max(first.getBlockY(), second.getBlockY()),
                Math.max(first.getBlockZ(), second.getBlockZ())
        );
    }

    public Location getLower() {
        return new Location(this.world, this.x1, this.y1, this.z1);
    }

    public Location getUpper() {
        return new Location(this.world, this.x2, this.y2, this.z2);
    }

    public Location getCenter() {
        return new Location(this.world, this.x1 + ((this.x2 + 1) - this.x1) / 2.0, (double) this.y1, this.z1 + ((this.z2 + 1) - this.z1) / 2.0);
    }

    public boolean contains(int x, int y, int z) {
        return x >= this.x1 && x <= this.x2 && y >= this.y1 && y <= this.y2 && z >= this.z1 && z <= this.z2;
    }

    public boolean isBorder(int x, int z) {
        return x == this.x1 || x == this.x2 || z == this.z1 || z == this.z2;
    }

    @Override
    public Iterator<Block> iterator() {
        return new CuboidIterator(this.world, this.x1, this.y1, this.z1, this.x2, this.y2, this.z2);
    }

    private class CuboidIterator implements Iterator<Block> {

        private final World world;
        private int x = 0;
        private int y = 0;
        private int z = 0;

        private int baseX;
        private int baseY;
        private int baseZ;
        private int sizeX;
        private int sizeY;
        private int sizeZ;

        public CuboidIterator(
                World world,
                int x1,
                int y1,
                int z1,
                int x2,
                int y2,
                int z2
        ) {
            this.world = world;
            this.baseX = Math.min(x1, x2);
            this.baseY = Math.min(y1, y2);
            this.baseZ = Math.min(z1, z2);
            this.sizeX = Math.abs(x2 - x1) + 1;
            this.sizeY = Math.abs(y2 - y1) + 1;
            this.sizeZ = Math.abs(z2 - z1) + 1;
        }

        @Override
        public boolean hasNext() {
            return this.x < this.sizeX && this.y < this.sizeY && this.z < this.sizeZ;
        }

        @Override
        public Block next() {
            Block block = this.world.getBlockAt(this.baseX + this.x, this.baseY + this.y, this.baseZ + this.z);

            if (++this.x >= this.sizeX) {
                this.x = 0;
                if (++this.y >= this.sizeY) {
                    this.y = 0;
                    ++this.z;
                }
            }

            return block;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }
}
