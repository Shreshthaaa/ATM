import java.util.*;

public class ATMInventory {
    private final EnumMap<CashType, Integer> cashInventory = new EnumMap<>(CashType.class);

    public ATMInventory() {
        for (CashType ct : CashType.values()) {
            cashInventory.put(ct, 0);
        }
    }

    public synchronized void addCash(CashType type, int count) {
        if (count <= 0) return;
        cashInventory.put(type, cashInventory.getOrDefault(type, 0) + count);
    }

    public synchronized int getTotalCash() {
        int total = 0;
        for (CashType ct : CashType.values()) {
            total += ct.getValue() * cashInventory.getOrDefault(ct, 0);
        }
        return total;
    }

    public synchronized boolean hasSufficientCash(int amount) {
        return getTotalCash() >= amount;
    }

    public synchronized Map<CashType, Integer> dispenseCash(int amount) {
        if (amount <= 0) return null;
        if (!hasSufficientCash(amount)) return null;

        CashType[] types = CashType.values();
        Arrays.sort(types, (a, b) -> Integer.compare(b.getValue(), a.getValue()));

        EnumMap<CashType, Integer> toDispense = new EnumMap<>(CashType.class);
        for (CashType ct : CashType.values()) toDispense.put(ct, 0);

        int remaining = amount;
        for (CashType ct : types) {
            int denom = ct.getValue();
            int available = cashInventory.getOrDefault(ct, 0);
            if (available <= 0 || remaining < denom) continue;

            int needed = remaining / denom;
            int used = Math.min(needed, available);
            if (used > 0) {
                toDispense.put(ct, used);
                remaining -= used * denom;
            }
            if (remaining == 0) break;
        }

        if (remaining != 0) {
            EnumMap<CashType, Integer> found = backtrackFind(amount, types, 0, new EnumMap<>(CashType.class));
            if (found == null) return null;

            for (CashType ct : CashType.values()) {
                int need = found.getOrDefault(ct, 0);
                if (need > cashInventory.getOrDefault(ct, 0)) return null;
            }

            for (CashType ct : CashType.values()) {
                int used = found.getOrDefault(ct, 0);
                cashInventory.put(ct, cashInventory.get(ct) - used);
            }
            return found;
        } else {
            for (CashType ct : CashType.values()) {
                int used = toDispense.getOrDefault(ct, 0);
                cashInventory.put(ct, cashInventory.get(ct) - used);
            }

            toDispense.entrySet().removeIf(e -> e.getValue() == 0);
            return toDispense;
        }
    }

    private EnumMap<CashType, Integer> backtrackFind(int target, CashType[] types, int idx, EnumMap<CashType, Integer> path) {
        if (target == 0) {
            EnumMap<CashType, Integer> copy = new EnumMap<>(CashType.class);
            for (CashType ct : CashType.values()) {
                copy.put(ct, path.getOrDefault(ct, 0));
            }
            return copy;
        }
        if (idx >= types.length) return null;

        CashType ct = types[idx];
        int denom = ct.getValue();
        int maxAvailable = cashInventory.getOrDefault(ct, 0);

        int maxUse = Math.min(maxAvailable, target / denom);
        for (int use = maxUse; use >= 0; use--) {
            if (use > 0) path.put(ct, use);
            else path.remove(ct);

            EnumMap<CashType, Integer> result = backtrackFind(target - use * denom, types, idx + 1, path);
            if (result != null) return result;
        }
        return null;
    }

    public synchronized Map<CashType, Integer> getSnapshot() {
        return new EnumMap<>(cashInventory);
    }
}
