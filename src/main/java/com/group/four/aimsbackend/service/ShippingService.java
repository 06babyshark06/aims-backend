package com.group.four.aimsbackend.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ShippingService {

    private static final BigDecimal FREE_SHIPPING_THRESHOLD = BigDecimal.valueOf(100000);
    private static final BigDecimal MAX_FREE_SHIPPING = BigDecimal.valueOf(25000);

    // Hanoi and HCMC rates
    private static final BigDecimal MAJOR_CITY_BASE_FEE = BigDecimal.valueOf(22000);
    private static final double MAJOR_CITY_BASE_WEIGHT = 3.0; // kg

    // Other cities rates
    private static final BigDecimal OTHER_CITY_BASE_FEE = BigDecimal.valueOf(30000);
    private static final double OTHER_CITY_BASE_WEIGHT = 0.5; // kg

    // Additional weight fee
    private static final BigDecimal ADDITIONAL_WEIGHT_FEE = BigDecimal.valueOf(2500);
    private static final double ADDITIONAL_WEIGHT_UNIT = 0.5; // kg

    /**
     * Calculate shipping fee based on weight, city, and order value
     *
     * @param weight Total weight in kg
     * @param city Shipping city
     * @param orderValue Total order value (excluding VAT)
     * @return Shipping fee
     */
    public BigDecimal calculateShippingFee(Double weight, String city, BigDecimal orderValue) {
        if (weight == null || weight <= 0) {
            return BigDecimal.ZERO;
        }

        boolean isMajorCity = isMajorCity(city);
        BigDecimal baseFee;
        double baseWeight;

        if (isMajorCity) {
            baseFee = MAJOR_CITY_BASE_FEE;
            baseWeight = MAJOR_CITY_BASE_WEIGHT;
        } else {
            baseFee = OTHER_CITY_BASE_FEE;
            baseWeight = OTHER_CITY_BASE_WEIGHT;
        }

        // Calculate additional weight fee
        BigDecimal additionalFee = BigDecimal.ZERO;
        if (weight > baseWeight) {
            double additionalWeight = weight - baseWeight;
            int additionalUnits = (int) Math.ceil(additionalWeight / ADDITIONAL_WEIGHT_UNIT);
            additionalFee = ADDITIONAL_WEIGHT_FEE.multiply(BigDecimal.valueOf(additionalUnits));
        }

        BigDecimal totalShippingFee = baseFee.add(additionalFee);

        // Apply free shipping discount if applicable
        if (orderValue.compareTo(FREE_SHIPPING_THRESHOLD) >= 0) {
            BigDecimal discount = totalShippingFee.min(MAX_FREE_SHIPPING);
            totalShippingFee = totalShippingFee.subtract(discount);
        }

        return totalShippingFee;
    }

    /**
     * Check if order qualifies for free shipping
     */
    public boolean isFreeShipping(BigDecimal orderValue) {
        return orderValue.compareTo(FREE_SHIPPING_THRESHOLD) >= 0;
    }

    /**
     * Get free shipping discount amount
     */
    public BigDecimal getFreeShippingDiscount(BigDecimal shippingFee, BigDecimal orderValue) {
        if (!isFreeShipping(orderValue)) {
            return BigDecimal.ZERO;
        }
        return shippingFee.min(MAX_FREE_SHIPPING);
    }

    /**
     * Check if city is a major city (Hanoi or HCMC)
     */
    private boolean isMajorCity(String city) {
        if (city == null) {
            return false;
        }
        String normalizedCity = city.trim().toLowerCase();
        return normalizedCity.contains("hanoi") ||
                normalizedCity.contains("hà nội") ||
                normalizedCity.contains("ho chi minh") ||
                normalizedCity.contains("hồ chí minh") ||
                normalizedCity.contains("hcm") ||
                normalizedCity.contains("saigon") ||
                normalizedCity.contains("sài gòn");
    }

    /**
     * Get shipping fee breakdown for display
     */
    public ShippingFeeBreakdown getShippingFeeBreakdown(Double weight, String city, BigDecimal orderValue) {
        boolean isMajorCity = isMajorCity(city);
        BigDecimal baseFee = isMajorCity ? MAJOR_CITY_BASE_FEE : OTHER_CITY_BASE_FEE;
        double baseWeight = isMajorCity ? MAJOR_CITY_BASE_WEIGHT : OTHER_CITY_BASE_WEIGHT;

        BigDecimal additionalFee = BigDecimal.ZERO;
        int additionalUnits = 0;

        if (weight > baseWeight) {
            double additionalWeight = weight - baseWeight;
            additionalUnits = (int) Math.ceil(additionalWeight / ADDITIONAL_WEIGHT_UNIT);
            additionalFee = ADDITIONAL_WEIGHT_FEE.multiply(BigDecimal.valueOf(additionalUnits));
        }

        BigDecimal subtotal = baseFee.add(additionalFee);
        BigDecimal discount = isFreeShipping(orderValue) ? subtotal.min(MAX_FREE_SHIPPING) : BigDecimal.ZERO;
        BigDecimal total = subtotal.subtract(discount);

        return new ShippingFeeBreakdown(
                baseFee,
                baseWeight,
                additionalFee,
                additionalUnits,
                subtotal,
                discount,
                total,
                isMajorCity
        );
    }

    public static class ShippingFeeBreakdown {
        private final BigDecimal baseFee;
        private final double baseWeight;
        private final BigDecimal additionalFee;
        private final int additionalUnits;
        private final BigDecimal subtotal;
        private final BigDecimal discount;
        private final BigDecimal total;
        private final boolean majorCity;

        public ShippingFeeBreakdown(BigDecimal baseFee, double baseWeight, BigDecimal additionalFee,
                                    int additionalUnits, BigDecimal subtotal, BigDecimal discount,
                                    BigDecimal total, boolean majorCity) {
            this.baseFee = baseFee;
            this.baseWeight = baseWeight;
            this.additionalFee = additionalFee;
            this.additionalUnits = additionalUnits;
            this.subtotal = subtotal;
            this.discount = discount;
            this.total = total;
            this.majorCity = majorCity;
        }

        // Getters
        public BigDecimal getBaseFee() { return baseFee; }
        public double getBaseWeight() { return baseWeight; }
        public BigDecimal getAdditionalFee() { return additionalFee; }
        public int getAdditionalUnits() { return additionalUnits; }
        public BigDecimal getSubtotal() { return subtotal; }
        public BigDecimal getDiscount() { return discount; }
        public BigDecimal getTotal() { return total; }
        public boolean isMajorCity() { return majorCity; }
    }
}
