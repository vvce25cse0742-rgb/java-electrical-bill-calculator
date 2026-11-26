package com.electricbill.model;

import java.math.BigDecimal;

/**
 * Line item representing consumption and charge within a single progressive tariff slab.
 */
public class SlabBreakdown {

    private final String slabLabel;
    private final BigDecimal unitsBilled;
    private final BigDecimal ratePerUnit;
    private final BigDecimal amount;

    public SlabBreakdown(String slabLabel, BigDecimal unitsBilled, BigDecimal ratePerUnit, BigDecimal amount) {
        this.slabLabel = slabLabel;
        this.unitsBilled = unitsBilled;
        this.ratePerUnit = ratePerUnit;
        this.amount = amount;
    }

    public String getSlabLabel() {
        return slabLabel;
    }

    public BigDecimal getUnitsBilled() {
        return unitsBilled;
    }

    public BigDecimal getRatePerUnit() {
        return ratePerUnit;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
