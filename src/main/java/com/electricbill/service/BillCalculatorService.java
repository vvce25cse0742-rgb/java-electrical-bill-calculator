package com.electricbill.service;

import com.electricbill.model.BillBreakdown;
import com.electricbill.model.BillRequest;
import com.electricbill.model.ConnectionType;
import com.electricbill.model.SlabBreakdown;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Calculates itemized electricity bills in Indian Rupees (INR) using 6 progressive
 * tariff slabs, sanctioned-load fixed charges, and configurable tax percentage.
 */
@Service
public class BillCalculatorService {

    public record TariffSlab(String label, BigDecimal upperLimit, BigDecimal ratePerUnit) {
    }

    public record TariffPlan(ConnectionType connectionType, BigDecimal fixedChargePerKw, List<TariffSlab> slabs) {
    }

    private static final int MONEY_SCALE = 2;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    private final Map<ConnectionType, TariffPlan> tariffPlans;

    public BillCalculatorService() {
        Map<ConnectionType, TariffPlan> plans = new EnumMap<>(ConnectionType.class);

        plans.put(ConnectionType.RESIDENTIAL, new TariffPlan(
                ConnectionType.RESIDENTIAL,
                new BigDecimal("50.00"),
                List.of(
                        new TariffSlab("0 – 50 units", new BigDecimal("50"), new BigDecimal("3.50")),
                        new TariffSlab("51 – 100 units", new BigDecimal("100"), new BigDecimal("4.50")),
                        new TariffSlab("101 – 200 units", new BigDecimal("200"), new BigDecimal("6.00")),
                        new TariffSlab("201 – 300 units", new BigDecimal("300"), new BigDecimal("7.50")),
                        new TariffSlab("301 – 500 units", new BigDecimal("500"), new BigDecimal("9.00")),
                        new TariffSlab("501+ units", null, new BigDecimal("10.50"))
                )
        ));

        plans.put(ConnectionType.COMMERCIAL, new TariffPlan(
                ConnectionType.COMMERCIAL,
                new BigDecimal("120.00"),
                List.of(
                        new TariffSlab("0 – 50 units", new BigDecimal("50"), new BigDecimal("6.50")),
                        new TariffSlab("51 – 100 units", new BigDecimal("100"), new BigDecimal("7.50")),
                        new TariffSlab("101 – 200 units", new BigDecimal("200"), new BigDecimal("8.50")),
                        new TariffSlab("201 – 300 units", new BigDecimal("300"), new BigDecimal("9.50")),
                        new TariffSlab("301 – 500 units", new BigDecimal("500"), new BigDecimal("11.00")),
                        new TariffSlab("501+ units", null, new BigDecimal("12.50"))
                )
        ));

        plans.put(ConnectionType.INDUSTRIAL, new TariffPlan(
                ConnectionType.INDUSTRIAL,
                new BigDecimal("180.00"),
                List.of(
                        new TariffSlab("0 – 50 units", new BigDecimal("50"), new BigDecimal("7.00")),
                        new TariffSlab("51 – 100 units", new BigDecimal("100"), new BigDecimal("8.00")),
                        new TariffSlab("101 – 200 units", new BigDecimal("200"), new BigDecimal("9.00")),
                        new TariffSlab("201 – 300 units", new BigDecimal("300"), new BigDecimal("10.00")),
                        new TariffSlab("301 – 500 units", new BigDecimal("500"), new BigDecimal("11.50")),
                        new TariffSlab("501+ units", null, new BigDecimal("13.00"))
                )
        ));

        this.tariffPlans = Map.copyOf(plans);
    }

    public TariffPlan getTariffPlan(ConnectionType connectionType) {
        if (connectionType == null || !tariffPlans.containsKey(connectionType)) {
            throw new IllegalArgumentException("Unsupported connection type: " + connectionType);
        }
        return tariffPlans.get(connectionType);
    }

    public List<TariffPlan> getAllTariffPlans() {
        return List.of(
                tariffPlans.get(ConnectionType.RESIDENTIAL),
                tariffPlans.get(ConnectionType.COMMERCIAL),
                tariffPlans.get(ConnectionType.INDUSTRIAL)
        );
    }

    public BillBreakdown calculateBill(BillRequest request) {
        validateRequest(request);

        TariffPlan plan = getTariffPlan(request.getConnectionType());
        BigDecimal sanctionedLoad = BigDecimal.valueOf(request.getSanctionedLoadKw());
        BigDecimal totalUnits = BigDecimal.valueOf(request.getUnitsConsumed());
        BigDecimal taxPct = BigDecimal.valueOf(request.getTaxPercentage());

        List<SlabBreakdown> slabBreakdowns = new ArrayList<>();
        BigDecimal remainingUnits = totalUnits;
        BigDecimal previousUpper = BigDecimal.ZERO;
        BigDecimal energyCharges = BigDecimal.ZERO;

        for (TariffSlab slab : plan.slabs()) {
            BigDecimal unitsInSlab;
            if (remainingUnits.compareTo(BigDecimal.ZERO) <= 0) {
                unitsInSlab = BigDecimal.ZERO;
            } else if (slab.upperLimit() == null) {
                unitsInSlab = remainingUnits;
            } else {
                BigDecimal slabWidth = slab.upperLimit().subtract(previousUpper);
                unitsInSlab = remainingUnits.min(slabWidth);
            }

            if (slab.upperLimit() != null) {
                previousUpper = slab.upperLimit();
            }

            remainingUnits = remainingUnits.subtract(unitsInSlab);
            BigDecimal slabAmount = roundMoney(unitsInSlab.multiply(slab.ratePerUnit()));
            energyCharges = energyCharges.add(slabAmount);

            slabBreakdowns.add(new SlabBreakdown(
                    slab.label(),
                    normalizeUnits(unitsInSlab),
                    slab.ratePerUnit().setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                    slabAmount
            ));
        }

        energyCharges = roundMoney(energyCharges);
        BigDecimal fixedCharges = roundMoney(sanctionedLoad.multiply(plan.fixedChargePerKw()));
        BigDecimal subtotal = roundMoney(energyCharges.add(fixedCharges));
        BigDecimal taxAmount = roundMoney(subtotal.multiply(taxPct).divide(HUNDRED, 6, RoundingMode.HALF_UP));
        BigDecimal totalAmount = roundMoney(subtotal.add(taxAmount));

        return new BillBreakdown(
                request.getConsumerName().trim(),
                request.getConnectionType(),
                sanctionedLoad.setScale(2, RoundingMode.HALF_UP),
                totalUnits.setScale(2, RoundingMode.HALF_UP),
                taxPct.setScale(2, RoundingMode.HALF_UP),
                slabBreakdowns,
                energyCharges,
                plan.fixedChargePerKw().setScale(MONEY_SCALE, RoundingMode.HALF_UP),
                fixedCharges,
                subtotal,
                taxAmount,
                totalAmount
        );
    }

    private void validateRequest(BillRequest request) {
        if (request == null) {
            throw new IllegalArgumentException("Bill request must not be null.");
        }
        if (request.getConsumerName() == null || request.getConsumerName().isBlank()) {
            throw new IllegalArgumentException("Consumer name must not be blank.");
        }
        if (request.getConnectionType() == null) {
            throw new IllegalArgumentException("Connection type must not be null.");
        }
        if (request.getSanctionedLoadKw() == null || request.getSanctionedLoadKw() <= 0) {
            throw new IllegalArgumentException("Sanctioned load must be greater than 0 kW.");
        }
        if (request.getUnitsConsumed() == null || request.getUnitsConsumed() < 0) {
            throw new IllegalArgumentException("Units consumed must be 0 or greater.");
        }
        if (request.getTaxPercentage() == null || request.getTaxPercentage() < 0 || request.getTaxPercentage() > 100) {
            throw new IllegalArgumentException("Tax percentage must be between 0 and 100.");
        }
    }

    private BigDecimal normalizeUnits(BigDecimal value) {
        BigDecimal stripped = value.setScale(MONEY_SCALE, RoundingMode.HALF_UP).stripTrailingZeros();
        return stripped.scale() < 0 ? stripped.setScale(0, RoundingMode.UNNECESSARY) : stripped;
    }

    private BigDecimal roundMoney(BigDecimal value) {
        return value.setScale(MONEY_SCALE, RoundingMode.HALF_UP);
    }
}
