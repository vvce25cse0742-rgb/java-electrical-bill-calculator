package com.electricbill.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * Complete itemized breakdown returned by the electric bill calculation service.
 */
public class BillBreakdown {

    private final String consumerName;
    private final ConnectionType connectionType;
    private final BigDecimal sanctionedLoadKw;
    private final BigDecimal unitsConsumed;
    private final BigDecimal taxPercentage;
    private final List<SlabBreakdown> slabBreakdowns;
    private final BigDecimal energyCharges;
    private final BigDecimal fixedChargeRatePerKw;
    private final BigDecimal fixedCharges;
    private final BigDecimal subtotal;
    private final BigDecimal taxAmount;
    private final BigDecimal totalAmount;

    public BillBreakdown(
            String consumerName,
            ConnectionType connectionType,
            BigDecimal sanctionedLoadKw,
            BigDecimal unitsConsumed,
            BigDecimal taxPercentage,
            List<SlabBreakdown> slabBreakdowns,
            BigDecimal energyCharges,
            BigDecimal fixedChargeRatePerKw,
            BigDecimal fixedCharges,
            BigDecimal subtotal,
            BigDecimal taxAmount,
            BigDecimal totalAmount) {
        this.consumerName = consumerName;
        this.connectionType = connectionType;
        this.sanctionedLoadKw = sanctionedLoadKw;
        this.unitsConsumed = unitsConsumed;
        this.taxPercentage = taxPercentage;
        this.slabBreakdowns = List.copyOf(slabBreakdowns);
        this.energyCharges = energyCharges;
        this.fixedChargeRatePerKw = fixedChargeRatePerKw;
        this.fixedCharges = fixedCharges;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
    }

    public String getConsumerName() {
        return consumerName;
    }

    public ConnectionType getConnectionType() {
        return connectionType;
    }

    public BigDecimal getSanctionedLoadKw() {
        return sanctionedLoadKw;
    }

    public BigDecimal getUnitsConsumed() {
        return unitsConsumed;
    }

    public BigDecimal getTaxPercentage() {
        return taxPercentage;
    }

    public List<SlabBreakdown> getSlabBreakdowns() {
        return slabBreakdowns;
    }

    public BigDecimal getEnergyCharges() {
        return energyCharges;
    }

    public BigDecimal getFixedChargeRatePerKw() {
        return fixedChargeRatePerKw;
    }

    public BigDecimal getFixedCharges() {
        return fixedCharges;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
