package net.thog.bidencraft.client.portal;

import net.minecraft.client.sound.Channel;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.math.Vec3d;
import net.thog.bidencraft.portal.PortalEntity;
import net.thog.bidencraft.portal.PortalHearing;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PortalSounds {
    private static final int WAY_BACK_TICKS = 100;

    private static volatile List<PortalHearing.Opening> openings = List.of();
    private static PortalHearing.Opening wayBack;
    private static int wayBackTicks;
    private static final Map<SoundInstance, Vec3d> MOVED = new HashMap<>();

    public static void tick(ClientWorld world) {
        openings = PortalHearing.findOpenings(world.getEntities());
        if (wayBackTicks > 0) {
            wayBackTicks--;
            addWayBack();
        }
    }

    public static void crossed(PortalEntity portal) {
        wayBack = PortalHearing.Opening.of(portal).reversed();
        wayBackTicks = WAY_BACK_TICKS;
        addWayBack();
    }

    private static void addWayBack() {
        if (openings.stream().anyMatch(wayBack::isSameAs)) return;
        List<PortalHearing.Opening> known = new ArrayList<>(openings);
        known.add(wayBack);
        openings = List.copyOf(known);
    }

    public static Vec3d apparentPosition(Vec3d listener, Vec3d source, double range) {
        return PortalHearing.apparentPosition(openings, listener, source, range);
    }

    public static Vec3d place(SoundInstance sound, Vec3d listener, Vec3d source) {
        Vec3d heard = apparentPosition(sound, listener, source);
        if (heard.equals(source)) {
            MOVED.remove(sound);
        } else {
            MOVED.put(sound, heard);
        }
        return heard;
    }

    public static void follow(Map<SoundInstance, Channel.SourceManager> playing, Vec3d listener) {
        if (openings.isEmpty() && MOVED.isEmpty()) return;
        MOVED.keySet().retainAll(playing.keySet());
        playing.forEach((sound, manager) -> {
            Vec3d source = new Vec3d(sound.getX(), sound.getY(), sound.getZ());
            Vec3d before = MOVED.getOrDefault(sound, source);
            Vec3d heard = place(sound, listener, source);
            if (!heard.equals(before)) manager.run(playingSource -> playingSource.setPosition(heard));
        });
    }

    private static Vec3d apparentPosition(SoundInstance sound, Vec3d listener, Vec3d source) {
        if (openings.isEmpty() || sound.isRelative() || sound.getAttenuationType() == SoundInstance.AttenuationType.NONE) return source;
        return apparentPosition(listener, source, Math.max(sound.getVolume(), 1.0F) * sound.getSound().getAttenuation());
    }
}
