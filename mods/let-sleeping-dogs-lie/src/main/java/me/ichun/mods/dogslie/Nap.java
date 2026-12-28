package me.ichun.mods.dogslie;

import java.util.Optional;
import java.util.Random;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant.WolfSoundSet;
import net.minecraft.world.entity.player.Player;

/** How long a dog has been sitting, and how it lies once that was long enough. */
public class Nap {
    private static final Random RANDOM = new Random();

    /** Null while the dog is not lying down. */
    public Pose pose;
    private int sat;
    private boolean seen;

    public void tick(Wolf dog, WolfSoundSet voice) {
        ModConfig config = LetSleepingDogsLie.config;
        boolean alreadySitting = !seen;
        seen = true;
        if (!dog.isInSittingPose()) {
            sat = 0;
            pose = null;
            return;
        }
        if (alreadySitting && config.dogsSpawnLying) {
            sat = config.timeBeforeLie;
            pose = Pose.pick(RANDOM, config.enabledPoses, dog.isBaby());
        }
        sat++;
        if (pose == null && sat > config.timeBeforeLie) {
            pose = Pose.pick(RANDOM, config.enabledPoses, dog.isBaby());
            say(dog, voice.whineSound());
        }
        if (dog.tickCount % 10 == 0 && someoneNear(dog, config)) {
            if (pose != null) say(dog, voice.ambientSound());
            sat = 0;
            pose = null;
        }
    }

    private static boolean someoneNear(Wolf dog, ModConfig config) {
        if (config.getsUpFor == ModConfig.GetsUpFor.NOBODY || config.rangeBeforeGettingUp <= 0.1) return false;
        for (Entity e : dog.level().getEntities(dog, dog.getBoundingBox().inflate(config.rangeBeforeGettingUp))) {
            if (!(e instanceof LivingEntity someone) || e.isSpectator() && config.getsUpFor != ModConfig.GetsUpFor.OWNER) continue;
            boolean wanted = switch (config.getsUpFor) {
                case OWNER -> dog.isOwnedBy(someone);
                case PLAYERS -> e instanceof Player;
                default -> true;
            };
            if (wanted && dog.hasLineOfSight(e)) return true;
        }
        return false;
    }

    private static void say(Wolf dog, Optional<Holder<SoundEvent>> sound) {
        if (sound.isEmpty() || !LetSleepingDogsLie.config.playSoundWhenLieStateChanges) return;
        float pitch = (dog.getRandom().nextFloat() - dog.getRandom().nextFloat()) * 0.2F + (dog.isBaby() ? 1.5F : 1.0F);
        dog.level().playLocalSound(dog.getX(), dog.getEyeY(), dog.getZ(), sound.get().value(), dog.getSoundSource(), 0.4F, pitch, false);
    }

    /** Added to every wolf. */
    public interface Napper {
        Nap dogslie$nap();
    }

    /** Added to what the game hands its wolf models to draw. */
    public interface NapState {
        void dogslie$setPose(Pose pose);

        Pose dogslie$pose();
    }
}
