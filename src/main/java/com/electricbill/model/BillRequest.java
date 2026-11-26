package com.electricbill.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Form-backing request object representing an electric bill calculation request.
 */
public class BillRequest {

    @NotBlank(message = "Consumer name is required.")
    @Size(max = 100, message = "Consumer name must be 100 characters or fewer.")
    private String consumerName;

    @NotNull(message = "Connection type is required.")
    private ConnectionType connectionType = ConnectionType.RESIDENTIAL;

    @NotNull(message = "Sanctioned load is required.")
    @DecimalMin(value = "0.1", message = "Sanctioned load must be at least 0.1 kW.")
    @DecimalMax(value = "10000.0", message = "Sanctioned load cannot exceed 10,000 kW.")
    private Double sanctionedLoadKw;

    @NotNull(message = "Units consumed is required.")
    @DecimalMin(value = "0.0", message = "Units consumed cannot be negative.")
    @DecimalMax(value = "1000000.0", message = "Units consumed cannot exceed 1,000,000 kWh.")
    private Double unitsConsumed;

    @NotNull(message = "Tax percentage is required.")
    @DecimalMin(value = "0.0", message = "Tax percentage cannot be negative.")
    @DecimalMax(value = "100.0", message = "Tax percentage cannot exceed 100%.")
    private Double taxPercentage;

    public BillRequest() {
    }

    public BillRequest(
            String consumerName,
            ConnectionType connectionType,
            Double sanctionedLoadKw,
            Double unitsConsumed,
            Double taxPercentage) {
        this.consumerName = consumerName;
        this.connectionType = connectionType;
        this.sanctionedLoadKw = sanctionedLoadKw;
        this.unitsConsumed = unitsConsumed;
        this.taxPercentage = taxPercentage;
    }

    public String getConsumerName() {
        return consumerName;
    }

    public void setConsumerName(String consumerName) {
        this.consumerName = consumerName;
    }

    public ConnectionType getConnectionType() {
        return connectionType;
    }

    public void setConnectionType(ConnectionType connectionType) {
        this.connectionType = connectionType;
    }

    public Double getSanctionedLoadKw() {
        return sanctionedLoadKw;
    }

    public void setSanctionedLoadKw(Double sanctionedLoadKw) {
        this.sanctionedLoadKw = sanctionedLoadKw;
    }

    public Double getUnitsConsumed() {
        return unitsConsumed;
    }

    public void setUnitsConsumed(Double unitsConsumed) {
        this.unitsConsumed = unitsConsumed;
    }

    public Double getTaxPercentage() {
        return taxPercentage;
    }

    public void setTaxPercentage(Double taxPercentage) {
        this.taxPercentage = taxPercentage;
    }
}
