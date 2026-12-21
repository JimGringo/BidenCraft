package net.thog.bidencraft.client.portal;

import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;

public class PortalViewStates<T> {
    private static final int MAX_STATES = 12;
    private static final Set<PortalViewStates<?>> ALL = Collections.newSetFromMap(new WeakHashMap<>());

    private final Consumer<T> free;
    private Map<List<UUID>, T> states = new LinkedHashMap<>();
    @Nullable
    private List<UUID> live = List.of();

    public PortalViewStates(Consumer<T> free) {
        this.free = free;
        ALL.add(this);
    }

    public static void crossed(UUID portal) {
        for (PortalViewStates<?> states : ALL) states.rebase(portal);
    }

    @Nullable
    public List<UUID> getLive() {
        return this.live;
    }

    public void setLive(List<UUID> view) {
        this.live = view;
    }

    @Nullable
    public T get(List<UUID> view) {
        T state = this.states.remove(view);
        if (state != null) this.states.put(view, state);
        return state;
    }

    public void put(List<UUID> view, T state) {
        T old = this.states.remove(view);
        if (old != null && old != state) this.free.accept(old);
        this.states.put(view, state);
        if (this.states.size() > MAX_STATES) {
            this.free.accept(this.states.remove(this.states.keySet().iterator().next()));
        }
    }

    public void clear() {
        this.states.values().forEach(this.free);
        this.states.clear();
        this.live = null;
    }

    private void rebase(UUID portal) {
        Map<List<UUID>, T> moved = new LinkedHashMap<>();
        this.states.forEach((view, state) -> {
            List<UUID> rest = dropFirst(view, portal);
            if (rest == null) {
                this.free.accept(state);
            } else {
                moved.put(rest, state);
            }
        });
        this.states = moved;
        this.live = this.live == null ? null : dropFirst(this.live, portal);
    }

    @Nullable
    private static List<UUID> dropFirst(List<UUID> view, UUID portal) {
        return !view.isEmpty() && view.getFirst().equals(portal) ? List.copyOf(view.subList(1, view.size())) : null;
    }
}
