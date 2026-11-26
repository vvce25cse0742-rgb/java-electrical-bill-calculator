package com.electricbill.service;

import com.electricbill.model.BillBreakdown;
import com.electricbill.model.BillRequest;
import com.electricbill.model.ConnectionType;
import com.electricbill.model.SlabBreakdown;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BillCalculatorServiceTest {

    private BillCalculatorService service;

    @BeforeEach
    void setUp() {
        service = new BillCalculatorService();
    }

    @Test
    void calculatesResidentialSixSlabBillInInrAccurately() {
        // 250 units: 50*3.50 + 50*4.50 + 100*6.00 + 50*7.50 = 175 + 225 + 600 + 375 = 1375.00
        // Fixed: 3.0 kW * 50.00 = 150.00 -> Subtotal = 1525.00
        // Tax: 5% of 1525.00 = 76.25 -> Total = 1601.25
        BillRequest request = new BillRequest("Priya Nair", ConnectionType.RESIDENTIAL, 3.0, 250.0, 5.0);

        BillBreakdown breakdown = service.calculateBill(request);

        List<SlabBreakdown> slabs = breakdown.getSlabBreakdowns();
        assertEquals(6, slabs.size());
        assertEquals(new BigDecimal("175.00"), slabs.get(0).getAmount());
        assertEquals(new BigDecimal("225.00"), slabs.get(1).getAmount());
        assertEquals(new BigDecimal("600.00"), slabs.get(2).getAmount());
        assertEquals(new BigDecimal("375.00"), slabs.get(3).getAmount());
        assertEquals(new BigDecimal("0.00"), slabs.get(4).getAmount());
        assertEquals(new BigDecimal("0.00"), slabs.get(5).getAmount());

        assertEquals(new BigDecimal("1375.00"), breakdown.getEnergyCharges());
        assertEquals(new BigDecimal("150.00"), breakdown.getFixedCharges());
        assertEquals(new BigDecimal("1525.00"), breakdown.getSubtotal());
        assertEquals(new BigDecimal("76.25"), breakdown.getTaxAmount());
        assertEquals(new BigDecimal("1601.25"), breakdown.getTotalAmount());
    }

    @Test
    void calculatesCommercialAllSixSlabsIncludingTopTier() {
        // 650 units: 50*6.50 + 50*7.50 + 100*8.50 + 100*9.50 + 200*11.00 + 150*12.50
        //          = 325 + 375 + 850 + 950 + 2200 + 1875 = 6575.00
        // Fixed: 10.0 kW * 120.00 = 1200.00 -> Subtotal = 7775.00
        // Tax: 12% of 7775.00 = 933.00 -> Total = 8708.00
        BillRequest request = new BillRequest("Metro Mart Pvt Ltd", ConnectionType.COMMERCIAL, 10.0, 650.0, 12.0);

        BillBreakdown breakdown = service.calculateBill(request);

        assertEquals(new BigDecimal("6575.00"), breakdown.getEnergyCharges());
        assertEquals(new BigDecimal("1200.00"), breakdown.getFixedCharges());
        assertEquals(new BigDecimal("7775.00"), breakdown.getSubtotal());
        assertEquals(new BigDecimal("933.00"), breakdown.getTaxAmount());
        assertEquals(new BigDecimal("8708.00"), breakdown.getTotalAmount());
        assertEquals(new BigDecimal("150"), breakdown.getSlabBreakdowns().get(5).getUnitsBilled());
    }

    @Test
    void calculatesIndustrialSlabBoundariesAt501Units() {
        // 501 units: 50*7.00 + 50*8.00 + 100*9.00 + 100*10.00 + 200*11.50 + 1*13.00 = 4963.00
        // Fixed: 5.0 kW * 180.00 = 900.00 -> Total = 5863.00
        BillRequest request = new BillRequest("Kaveri Textiles", ConnectionType.INDUSTRIAL, 5.0, 501.0, 0.0);

        BillBreakdown breakdown = service.calculateBill(request);

        assertEquals(new BigDecimal("4963.00"), breakdown.getEnergyCharges());
        assertEquals(new BigDecimal("900.00"), breakdown.getFixedCharges());
        assertEquals(new BigDecimal("5863.00"), breakdown.getTotalAmount());
        assertEquals(new BigDecimal("1"), breakdown.getSlabBreakdowns().get(5).getUnitsBilled());
    }

    @Test
    void calculatesZeroConsumptionWithFixedChargeAndTaxOnly() {
        BillRequest request = new BillRequest("Vacant Flat", ConnectionType.RESIDENTIAL, 2.0, 0.0, 10.0);

        BillBreakdown breakdown = service.calculateBill(request);

        assertEquals(new BigDecimal("0.00"), breakdown.getEnergyCharges());
        assertEquals(new BigDecimal("100.00"), breakdown.getFixedCharges());
        assertEquals(new BigDecimal("100.00"), breakdown.getSubtotal());
        assertEquals(new BigDecimal("10.00"), breakdown.getTaxAmount());
        assertEquals(new BigDecimal("110.00"), breakdown.getTotalAmount());
    }

    @Test
    void rejectsInvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> service.calculateBill(null));

        BillRequest negativeUnits = new BillRequest("Aarav", ConnectionType.RESIDENTIAL, 2.0, -5.0, 5.0);
        assertThrows(IllegalArgumentException.class, () -> service.calculateBill(negativeUnits));

        BillRequest zeroLoad = new BillRequest("Aarav", ConnectionType.RESIDENTIAL, 0.0, 50.0, 5.0);
        assertThrows(IllegalArgumentException.class, () -> service.calculateBill(zeroLoad));

        BillRequest blankName = new BillRequest("   ", ConnectionType.RESIDENTIAL, 2.0, 50.0, 5.0);
        assertThrows(IllegalArgumentException.class, () -> service.calculateBill(blankName));
    }
}
