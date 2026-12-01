
package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

public class CashDispenser {

    private final Map<Integer, Integer> cashInventory = new TreeMap<>(Comparator.reverseOrder());

    public CashDispenser() {
        cashInventory.put(500, 100);
        cashInventory.put(200, 100);
        cashInventory.put(100, 100);
    }

    public BigDecimal getAvailableCash() {

        BigDecimal totalCash = BigDecimal.ZERO;

        for (Entry<Integer, Integer> entry : cashInventory.entrySet()) {

            BigDecimal denomination = BigDecimal.valueOf(entry.getKey());
            BigDecimal notes = BigDecimal.valueOf(entry.getValue());

            totalCash = totalCash.add(denomination.multiply(notes));
        }

        return totalCash;
    }

    public boolean hasSufficientCash(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        return getAvailableCash().compareTo(amount) >= 0;
    }

    public boolean canDispense(BigDecimal amount) {

        if (!hasSufficientCash(amount)) {
            return false;
        }

        return !calculateDenominations(amount).isEmpty();
    }

    public Map<Integer, Integer> calculateDenominations(BigDecimal amount) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return Collections.emptyMap();
        }

        List<Integer> denominations = new ArrayList<>(cashInventory.keySet());

        Map<Integer, Integer> result = new LinkedHashMap<>();

        boolean found = findCombination(
                denominations,
                0,
                amount,
                result);

        return found ? result : Collections.emptyMap();
    }

    private boolean findCombination(
            List<Integer> denominations,
            int index,
            BigDecimal remainingAmount,
            Map<Integer, Integer> result) {

        if (remainingAmount.compareTo(BigDecimal.ZERO) == 0) {
            return true;
        }

        if (remainingAmount.compareTo(BigDecimal.ZERO) < 0) {
            return false;
        }

        if (index == denominations.size()) {
            return false;
        }

        int denomination = denominations.get(index);

        int availableNotes = cashInventory.get(denomination);

        int maxNotes = Math.min(
                availableNotes,
                remainingAmount.divideToIntegralValue(
                        BigDecimal.valueOf(denomination)).intValue());

        for (int count = maxNotes; count >= 0; count--) {

            BigDecimal newAmount = remainingAmount.subtract(
                    BigDecimal.valueOf((long) count * denomination));

            if (count > 0) {
                result.put(denomination, count);
            }

            boolean found = findCombination(
                    denominations,
                    index + 1,
                    newAmount,
                    result);

            if (found) {
                return true;
            }

            result.remove(denomination);
        }

        return false;
    }

    public boolean dispenseCash(BigDecimal amount) {

        Map<Integer, Integer> denominations = calculateDenominations(amount);

        if (denominations.isEmpty()) {
            return false;
        }

        updateInventory(denominations);

        return true;
    }

    public void updateInventory(Map<Integer, Integer> denominations) {

        for (Entry<Integer, Integer> entry : denominations.entrySet()) {

            int denomination = entry.getKey();
            int notesRequired = entry.getValue();

            int availableNotes = cashInventory.getOrDefault(denomination, 0);

            if (notesRequired < 0 || notesRequired > availableNotes) {
                throw new IllegalArgumentException(
                        "Invalid denomination inventory update");
            }
        }

        for (Entry<Integer, Integer> entry : denominations.entrySet()) {

            int denomination = entry.getKey();
            int notesRequired = entry.getValue();

            cashInventory.put(
                    denomination,
                    cashInventory.get(denomination) - notesRequired);
        }
    }
}