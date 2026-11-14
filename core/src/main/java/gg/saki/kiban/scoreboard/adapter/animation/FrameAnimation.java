package gg.saki.kiban.scoreboard.adapter.animation;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * @author ROH0N
 */
@Getter
@RequiredArgsConstructor
public class FrameAnimation implements ScoreboardAnimation {

    private final long tickRate;
    private final List<String> frames;

    private volatile int index = 0;

    public FrameAnimation(long tickRate, String... frames) {
        this(tickRate, Arrays.asList(frames));
    }

    public FrameAnimation then(FrameAnimation animation) {
        List<String> frames = new ArrayList<>(this.frames);

        frames.addAll(animation.getFrames());

        return new FrameAnimation(this.tickRate, frames);
    }

    public FrameAnimation hold(String frame, int amount) {
        return this.then(new FrameAnimation(this.tickRate, Collections.nCopies(amount, frame)));
    }

    public FrameAnimation pause(int amount) {
        return this.hold(this.frames.get(this.frames.size() - 1), amount);
    }

    public FrameAnimation repeat(int times) {
        List<String> frames = new ArrayList<>();

        for (int i = 0; i < times; i++) {
            frames.addAll(this.frames);
        }

        return new FrameAnimation(this.tickRate, frames);
    }

    public FrameAnimation withTickRate(long tickRate) {
        return new FrameAnimation(tickRate, this.frames);
    }

    public void reset() {
        this.index = 0;
    }

    @Override
    public boolean isAsync() {
        return true;
    }

    @Override
    public void onTick() {
        this.index = (this.index + 1) % this.frames.size();
    }

    @Override
    public String getTitle() {
        return this.frames.get(this.index);
    }

}
