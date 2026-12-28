package me.ichun.mods.dogslie;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.model.geom.ModelPart;

/** One way to lie down: what the front half does and what the back half does. */
public record Pose(String front, String back) {
    public static final List<String> NAMES = List.of(
            "forelegStraight", "forelegSprawled", "forelegSprawledBack", "forelegSkewed", "forelegSide",
            "hindlegStraight", "hindlegStraightBack", "hindlegSprawled", "hindlegSprawledBack", "hindlegSide");

    /** Puppies are one round piece, so they never lie on their side. */
    public static Pose pick(Random random, List<String> enabled, boolean puppy) {
        String front = one(random, enabled, "foreleg", puppy), back = one(random, enabled, "hindleg", puppy);
        String side = random.nextBoolean() ? "L" : "R", other = front.endsWith("Side") && back.endsWith("Side") ? side : random.nextBoolean() ? "L" : "R";
        return new Pose(front.endsWith("Side") || front.endsWith("Skewed") ? front + side : front, back.endsWith("Side") ? back + other : back);
    }

    private static String one(Random random, List<String> enabled, String half, boolean puppy) {
        List<String> usable = new ArrayList<>();
        for (String name : NAMES) if (name.startsWith(half) && !(puppy && name.endsWith("Side"))) usable.add(name);
        List<String> wanted = usable.stream().filter(enabled::contains).toList();
        if (wanted.isEmpty()) wanted = usable;
        return wanted.get(random.nextInt(wanted.size()));
    }

    /** Where a part goes and how it turns. A turn left out stays as it was. */
    private record Part(float x, float y, float z, Float xRot, Float yRot, Float zRot) {
        Part(double x, double y, double z) { this((float) x, (float) y, (float) z, null, null, null); }

        /** @param middle how far the middle of the part is from its joint, sideways */
        void move(ModelPart part, float middle) {
            part.resetPose();
            if (xRot != null) part.xRot = xRot;
            if (yRot != null) part.yRot = yRot;
            if (zRot != null) part.zRot = zRot;
            // the poses turn every part around its middle, the game's own dog turns some around their edge
            double flat = Math.cos(part.yRot) * middle;
            part.x = (float) (x - Math.cos(part.zRot) * flat);
            part.y = (float) (y - Math.sin(part.zRot) * flat);
            part.z = (float) (z + Math.sin(part.yRot) * middle);
        }
    }

    private record Half(Part end, Part body, Part right, Part left) {}

    private static final float DOWN = (float) Math.PI / 2;
    private static final Map<String, Half> DOG = new HashMap<>(), PUPPY = new HashMap<>();

    private static Part at(double x, double y, double z, Float xRot, Float yRot, Float zRot) { return new Part((float) x, (float) y, (float) z, xRot, yRot, zRot); }

    static {
        // iChun's poses. End is the head or the tail.
        Part chest = at(0, 20.9, -3, DOWN, 0F, null), rump = at(0, 20.9, 2, DOWN, null, null), tail = new Part(-1, 19, 8);
        DOG.put("forelegSideL", new Half(new Part(-1, 20.5, -7), at(0.5, 20.9, -3, DOWN, null, -0.956091F), at(-1.5, 23, -4, -0.087266F, null, -DOWN), at(1.5, 21, -3, 0.10472F, null, -1.320342F)));
        DOG.put("forelegSideR", new Half(new Part(-1, 20.5, -7), at(-0.5, 20.9, -3, DOWN, null, 0.956091F), at(-1.5, 21, -3, 0.10472F, null, 1.320342F), at(1.5, 23, -4, -0.087266F, null, DOWN)));
        DOG.put("forelegStraight", new Half(new Part(-1, 19, -7), chest, at(-1.5, 23, -4, -DOWN, null, null), at(1.5, 23, -4, -DOWN, null, null)));
        DOG.put("forelegSprawled", new Half(new Part(-1, 20.4, -7), chest, at(-1.5, 23, -4, -DOWN, 0.63739424F, null), at(1.5, 23, -4, -DOWN, -0.63739424F, null)));
        DOG.put("forelegSprawledBack", new Half(new Part(-1, 21, -7), chest, at(-1.5, 23, -4, DOWN, -0.63739424F, null), at(1.5, 23, -4, DOWN, 0.63739424F, null)));
        DOG.put("forelegSkewedL", new Half(new Part(-1, 20, -7), chest, at(-1.5, 23, -4, -DOWN, -0.436332F, null), at(1.5, 23, -4, -DOWN, -0.349066F, null)));
        DOG.put("forelegSkewedR", new Half(new Part(-1, 20, -7), chest, at(-1.5, 23, -4, -DOWN, 0.349066F, null), at(1.5, 23, -4, -DOWN, 0.436332F, null)));
        DOG.put("hindlegSideL", new Half(at(-2, 19.8, 8, null, null, -0.610865F), at(0, 20.9, 2, DOWN, null, -0.610865F), at(-0.2, 23.5, 6.5, -DOWN, -0.956091F, null), at(1.5, 23, 7, -DOWN, -1.365895F, null)));
        DOG.put("hindlegSideR", new Half(at(0, 19.8, 8, null, null, 0.610865F), at(0, 20.9, 2, DOWN, null, 0.610865F), at(-1.5, 23, 7, -DOWN, 1.365895F, null), at(0.2, 23.5, 6.5, -DOWN, 0.956091F, null)));
        DOG.put("hindlegStraight", new Half(tail, rump, at(-1.5, 23, 7, -DOWN, null, null), at(1.5, 23, 7, -DOWN, null, null)));
        DOG.put("hindlegStraightBack", new Half(tail, rump, at(-1.5, 23, 7, DOWN, null, null), at(1.5, 23, 7, DOWN, null, null)));
        DOG.put("hindlegSprawled", new Half(tail, rump, at(-1.5, 23, 7, -DOWN, 0.523599F, null), at(1.5, 23, 7, -DOWN, -0.523599F, null)));
        DOG.put("hindlegSprawledBack", new Half(tail, rump, at(-1.5, 23, 7, DOWN, -0.523599F, null), at(1.5, 23, 7, DOWN, 0.523599F, null)));

        // the same poses for the puppy's own model
        Part belly = new Part(0, 22, 0), up = new Part(0, 20.25, -4), low = new Part(0, 21.75, -4), stub = new Part(0, 22, 3);
        PUPPY.put("forelegStraight", new Half(up, belly, at(-1.5, 23, -4.5, -DOWN, null, null), at(1.5, 23, -4.5, -DOWN, null, null)));
        PUPPY.put("forelegSprawled", new Half(up, belly, at(-2, 23, -4, -DOWN, 0.63739424F, null), at(2, 23, -4, -DOWN, -0.63739424F, null)));
        PUPPY.put("forelegSprawledBack", new Half(low, belly, at(-2.5, 23, -3, DOWN, -0.63739424F, null), at(2.5, 23, -3, DOWN, 0.63739424F, null)));
        PUPPY.put("forelegSkewedL", new Half(up, belly, at(-1.5, 23, -4.5, -DOWN, -0.436332F, null), at(1.5, 23, -4.5, -DOWN, -0.349066F, null)));
        PUPPY.put("forelegSkewedR", new Half(up, belly, at(-1.5, 23, -4.5, -DOWN, 0.349066F, null), at(1.5, 23, -4.5, -DOWN, 0.436332F, null)));
        PUPPY.put("hindlegStraight", new Half(stub, belly, at(-2.5, 23, 3, -DOWN, null, null), at(2.5, 23, 3, -DOWN, null, null)));
        PUPPY.put("hindlegStraightBack", new Half(stub, belly, at(-1.5, 23, 3, DOWN, null, null), at(1.5, 23, 3, DOWN, null, null)));
        PUPPY.put("hindlegSprawled", new Half(stub, belly, at(-2.5, 23, 3, -DOWN, 0.523599F, null), at(2.5, 23, 3, -DOWN, -0.523599F, null)));
        PUPPY.put("hindlegSprawledBack", new Half(stub, belly, at(-1.5, 23, 3, DOWN, -0.523599F, null), at(1.5, 23, 3, DOWN, 0.523599F, null)));
    }

    /** @param chest the front of the body, which only grown dogs have
     *  @param middle how far the middles of the legs and the chest are from their joints */
    public void apply(boolean puppy, ModelPart head, ModelPart chest, ModelPart rightFront, ModelPart leftFront, ModelPart tail, ModelPart body, ModelPart rightHind, ModelPart leftHind, float middle) {
        Half f = (puppy ? PUPPY : DOG).get(front), b = (puppy ? PUPPY : DOG).get(back);
        // the head keeps looking around
        head.x = f.end.x;
        head.y = f.end.y;
        head.z = f.end.z;
        if (chest != null) f.body.move(chest, middle);
        f.right.move(rightFront, middle);
        f.left.move(leftFront, middle);
        float wag = tail.yRot, droop = tail.xRot * 0.58F;
        b.end.move(tail, 0);
        tail.xRot = droop;
        tail.yRot = wag;
        b.body.move(body, 0);
        b.right.move(rightHind, middle);
        b.left.move(leftHind, middle);
    }
}
