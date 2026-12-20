package bunsik.client.render;

import bunsik.common.StoreLayout;
import bunsik.common.StoreSnapshot;
import bunsik.common.TableState;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 이전 STATE와 현재 STATE를 비교해 손님이 줄에서 좌석까지 걷는 경로를 계산한다. */
public final class CustomerWalkAnimator {
    public enum Destination { QUEUE, TABLE }
    public record Visible(Destination destination, int index, int appearance,
            double x, double y, int frame, ChefWalk.Facing facing) { }
    private record Target(Destination destination, int index) { }
    private record Walk(Target target, int appearance, StoreLayout.Position from,
            StoreLayout.Position to, long startedMs, long durationMs) {
        boolean active(long nowMs) { return nowMs - startedMs < durationMs; }
    }

    private StoreSnapshot previous;
    private Map<Target, Walk> walks = Map.of();

    public void reset() {
        previous = null;
        walks = Map.of();
    }

    public void observe(StoreSnapshot next, long nowMs) {
        // 새 게임의 첫 화면에서는 이전 손님과 이어서 걷지 않도록 한다.
        if (previous == null || next.timeLeftMs() > previous.timeLeftMs() + 1000) {
            previous = next;
            walks = Map.of();
            return;
        }
        Map<Target, Walk> updated = new HashMap<>();
        boolean[] usedPreviousQueue = new boolean[previous.queue().size()];
        var tablePositions = StoreLayout.tablesFor(next.tables().size());
        for (int index = 0; index < next.tables().size(); index++) {
            var current = next.tables().get(index);
            if (!occupied(current.state())) continue;
            Target target = new Target(Destination.TABLE, index);
            Walk ongoing = walks.get(target);
            if (ongoing != null && ongoing.appearance == current.appearance() && ongoing.active(nowMs)) {
                updated.put(target, ongoing);
                continue;
            }
            boolean same = index < previous.tables().size()
                    && occupied(previous.tables().get(index).state())
                    && previous.tables().get(index).appearance() == current.appearance();
            if (same) continue;
            int source = findPreviousQueue(current.appearance(), usedPreviousQueue);
            StoreLayout.Position from = source < 0 ? StoreLayout.CUSTOMER_ENTRY : StoreLayout.QUEUE.get(source);
            StoreLayout.Position seat = tablePositions.get(index);
            updated.put(target, walk(target, current.appearance(), from,
                    new StoreLayout.Position(seat.x(), seat.y() - StoreLayout.CUSTOMER_SEAT_OFFSET_Y), nowMs));
        }
        for (int index = 0; index < next.queue().size(); index++) {
            var current = next.queue().get(index);
            Target target = new Target(Destination.QUEUE, index);
            Walk ongoing = walks.get(target);
            if (ongoing != null && ongoing.appearance == current.appearance() && ongoing.active(nowMs)) {
                updated.put(target, ongoing);
                continue;
            }
            int source = findPreviousQueue(current.appearance(), usedPreviousQueue);
            if (source == index) continue;
            StoreLayout.Position from = source < 0 ? StoreLayout.CUSTOMER_ENTRY : StoreLayout.QUEUE.get(source);
            updated.put(target, walk(target, current.appearance(), from, StoreLayout.QUEUE.get(index), nowMs));
        }
        walks = updated;
        previous = next;
    }

    private int findPreviousQueue(int appearance, boolean[] used) {
        for (int i = 0; i < previous.queue().size(); i++) {
            if (!used[i] && previous.queue().get(i).appearance() == appearance) {
                used[i] = true;
                return i;
            }
        }
        return -1;
    }

    private static Walk walk(Target target, int appearance, StoreLayout.Position from,
            StoreLayout.Position to, long nowMs) {
        long durationMs = Math.max(300, Math.min(900,
                Math.round(Math.hypot(to.x() - from.x(), to.y() - from.y()) * 4)));
        return new Walk(target, appearance, from, to, nowMs, durationMs);
    }

    private static boolean occupied(TableState state) {
        return state != TableState.EMPTY && state != TableState.DIRTY;
    }

    public boolean active(long nowMs) {
        for (Walk walk : walks.values()) if (walk.active(nowMs)) return true;
        return false;
    }

    public List<Visible> visible(long nowMs) {
        List<Visible> result = new ArrayList<>();
        for (Walk walk : walks.values()) {
            if (!walk.active(nowMs)) continue;
            double progress = Math.max(0, (double) (nowMs - walk.startedMs) / walk.durationMs);
            double x = walk.from.x() + (walk.to.x() - walk.from.x()) * progress;
            double y = walk.from.y() + (walk.to.y() - walk.from.y()) * progress;
            result.add(new Visible(walk.target.destination, walk.target.index, walk.appearance,
                    x, y, (int) ((nowMs - walk.startedMs) / 160) % 2,
                    ChefWalk.direction(walk.to.x()-walk.from.x(),walk.to.y()-walk.from.y())));
        }
        return result;
    }
}
