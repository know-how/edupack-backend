package com.edupack.procurement.comparative.AIDecisionTressClassifier;

import com.edupack.supplier.Models.SupplierQuotation;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

/**
 * @author knowhow
 * @Project edupack-backend
 * @Package com.edupack.procurement.comparative.AIDecisionTressClassifier
 * @Date 11/10/2023
 */
@Component
public class ProcurementComparativeSupplierQuotationSelector {
//    public List<SupplierQuotation> recommendSupplier(List<SupplierQuotation> quotations) {
//
//        List<SupplierQuotation> suppliersWithLegalDocuments = quotations.stream()
//                .filter(SupplierQuotation::hasLegalDocuments)
//                .toList();
//
//        // Filter suppliers that meet specifications
//        List<SupplierQuotation> suppliersMeetingSpecifications = suppliersWithLegalDocuments.stream()
//                .filter(SupplierQuotation::meetsRequirements)
//                .toList();
//
//        // Sort suppliers by price in ascending order
//        List<SupplierQuotation> suppliersSortedByPrice = suppliersMeetingSpecifications.stream()
//                .sorted(Comparator.comparingDouble(SupplierQuotation::getAmountQuoted))
//                .toList();
//        // Calculate the scores for each supplier
//        for (SupplierQuotation quotation : suppliersSortedByPrice) {
//            double score = (weightDeliveryTime * supplier.getDeliveryTime()) +
//                    (weightPrice * supplier.getPrice()) +
//                    (weightRequirements * (supplier.meetsRequirements() ? 1 : 0)) +
//                    (weightLegalDocuments * (supplier.hasLegalDocuments() ? 1 : 0));
//            supplier.setScore(score);
//        }
//
//        // Sort the suppliers based on the scores in descending order
//        suppliers.sort(Comparator.comparingDouble(Supplier::getScore));
//
//        // Check if there are suppliers available
////        if (suppliers.isEmpty()) {
////            return "No suppliers available.";
////        }
//
//        // Get the recommended supplier (highest score)
////        Supplier recommendedSupplier = suppliers.get(0);
//
//        return suppliers;
//    }
//
//    public void updateWeights(double newWeightDeliveryTime, double newWeightPrice, double newWeightRequirements, double newWeightLegalDocuments) {
//        // Update the weights based on feedback or new data
//        weightDeliveryTime = newWeightDeliveryTime;
//        weightPrice = newWeightPrice;
//        weightRequirements = newWeightRequirements;
//        weightLegalDocuments = newWeightLegalDocuments;
//    }
}
