package model;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import main.ATM;

public class CashDispenser {
    private ATM atm;

    private Map<Integer, Integer> cashInventory = new HashMap<>();

    public BigDecimal getAvailableCash(){
        BigDecimal availableCah = BigDecimal.ZERO;
        for (Entry<Integer, Integer> e : cashInventory.entrySet()) {
            availableCah = availableCah.add(BigDecimal.valueOf(e.getValue()));
        }
        return availableCah;
    }

    public boolean hasSufficientCash(BigDecimal amount) {
        if (getAvailableCash().compareTo(amount)>=1) {
            return true;
        }
        return false;
    }

    public boolean canDispense(BigDecimal amount) {
        boolean hasSufficientCash = hasSufficientCash(amount);
        
        if (hasSufficientCash) {
            
        }
    }

    public Map<Integer, Integer> calculateDenominations(BigDecimal amount) {
        Map<Integer, Integer> denominations = new HashMap<>(3);
        denominations.put(500, amount.divideToIntegralValue(BigDecimal.valueOf(500)).intValue());
        denominations.put(200, amount.divideToIntegralValue(BigDecimal.valueOf(200)).intValue());
        denominations.put(100, amount.divideToIntegralValue(BigDecimal.valueOf(100)).intValue());
        return denominations;
    }

    public boolean dispenseCash(BigDecimal amount) {
        boolean canDispense = canDispense(amount);

        if (canDispense) {

        }
    }

    public void updateInventory(Map<Integer, Integer> denominations);

    public CashDispenser(ATM atm) {
        this.atm = atm;
    }

}
