package io.github.strikerrocker.cleardespawn;

/** Added to the item render state so the renderer knows to skip this frame. */
public interface HiddenItemState {
    void cleardespawn$setHidden(boolean hidden);

    boolean cleardespawn$isHidden();
}
