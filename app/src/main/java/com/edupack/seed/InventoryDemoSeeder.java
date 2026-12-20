package com.edupack.seed;

import com.edupack.inventorymanagement.Models.InventoryCustomer;
import com.edupack.inventorymanagement.Models.InventoryProduct;
import com.edupack.inventorymanagement.Models.InventoryPurchaseOrder;
import com.edupack.inventorymanagement.Models.InventorySalesOrder;
import com.edupack.inventorymanagement.Models.InventoryStockAdjustment;
import com.edupack.inventorymanagement.Models.InventoryStockCount;
import com.edupack.inventorymanagement.Models.InventoryTransaction;
import com.edupack.inventorymanagement.Models.InventoryValuation;
import com.edupack.inventorymanagement.Models.InventoryWarehouse;
import com.edupack.inventorymanagement.Models.enums.AdjumentType;
import com.edupack.inventorymanagement.Models.enums.InventoryTransactionType;
import com.edupack.inventorymanagement.Models.enums.Status;
import com.edupack.inventorymanagement.Repositories.InventoryCustomerRepository;
import com.edupack.inventorymanagement.Repositories.InventoryProductRepository;
import com.edupack.inventorymanagement.Repositories.InventoryPurchaseOrderRepository;
import com.edupack.inventorymanagement.Repositories.InventorySalesOrderRepository;
import com.edupack.inventorymanagement.Repositories.InventoryStockAdjustmentRepository;
import com.edupack.inventorymanagement.Repositories.InventoryStockCountRepository;
import com.edupack.inventorymanagement.Repositories.InventoryTransactionsRepository;
import com.edupack.inventorymanagement.Repositories.InventoryValuationRepository;
import com.edupack.inventorymanagement.Repositories.InventoryWarehouseRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class InventoryDemoSeeder {

    private final InventoryWarehouseRepository warehouseRepository;
    private final InventoryProductRepository productRepository;
    private final InventoryCustomerRepository customerRepository;
    private final InventoryPurchaseOrderRepository purchaseOrderRepository;
    private final InventorySalesOrderRepository salesOrderRepository;
    private final InventoryStockAdjustmentRepository adjustmentRepository;
    private final InventoryStockCountRepository stockCountRepository;
    private final InventoryTransactionsRepository transactionsRepository;
    private final InventoryValuationRepository valuationRepository;

    public void seed() {
        if (warehouseRepository.count() > 0) {
            return;
        }
        InventoryWarehouse mainStore = saveWarehouse("WH-MAIN", "Main Campus Central Store", "Main Campus, Block C");
        InventoryWarehouse cityStore = saveWarehouse("WH-CITY", "City Campus Store", "City Campus, Ground Floor");

        String[][] productSpecs = {
                {"STN-001", "A4 Copy Paper (Ream)", "80gsm white copy paper", "50", "6.50"},
                {"STN-002", "Blue Ballpoint Pens (Box 50)", "Medium tip blue pens", "20", "8.00"},
                {"IT-001", "Laptop Computers", "Core i7 16GB RAM 512GB SSD", "10", "850.00"},
                {"IT-002", "Network Switch 24-Port", "Managed gigabit switch", "5", "320.00"},
                {"SCI-001", "Microscope Slides (Pack 100)", "Prepared glass slides", "30", "12.00"},
                {"SCI-002", "Safety Goggles", "Chemical splash goggles", "25", "7.50"},
                {"CLN-001", "Multi-purpose Detergent 5L", "Floor and surface cleaner", "15", "9.25"},
                {"FUR-001", "Office Desk 1.5m", "Laminate office desk with drawers", "8", "180.00"}
        };
        List<InventoryProduct> products = new ArrayList<>();
        for (String[] p : productSpecs) {
            InventoryProduct product = new InventoryProduct();
            product.setItemCode(p[0]);
            product.setItemName(p[1]);
            product.setDescription(p[2]);
            product.setReorderLevel(Integer.parseInt(p[3]));
            product.setCostPrice(new BigDecimal(p[4]));
            products.add(productRepository.save(product));
        }

        InventoryCustomer customer = new InventoryCustomer();
        customer.setCustomerCode("CUST-001");
        customer.setCustomerName("Edupack Bookshop");
        customer.setContactPerson("Bookshop Manager");
        customer.setContactNumber("0772000111");
        customer.setEmailAddress("bookshop@edupack.local");
        customer.setBillingAddress("Main Campus, Student Centre");
        customer.setShippingAddress("Main Campus, Student Centre");
        customer = customerRepository.save(customer);

        InventoryPurchaseOrder po = new InventoryPurchaseOrder();
        po.setPurchaseOrderNumber("IPO-2026-001");
        po.setSupplierCode("SUP-001");
        po.setSupplierName("Office Suppliers Ltd");
        po.setOrderDate(LocalDate.now().minusDays(15));
        po.setExpectedDeliveryDate(LocalDate.now().minusDays(5));
        po.setStatus("DELIVERED");
        po.setOrderedItems(new ArrayList<>(products.subList(0, 4)));
        po = purchaseOrderRepository.save(po);

        InventorySalesOrder so = new InventorySalesOrder();
        so.setSalesOrderNumber("ISO-2026-001");
        so.setCustomer(customer);
        so.setOrderDate(LocalDate.now().minusDays(4));
        so.setExpectedShippingDate(LocalDate.now().plusDays(2));
        so.setStatus(Status.DELIVERD);
        so.setOrderedItems(new ArrayList<>(products.subList(0, 2)));
        so = salesOrderRepository.save(so);

        int[] quantities = {120, 40, 12, 6, 45, 30, 22, 10};
        InventoryWarehouse[] stores = {mainStore, cityStore};
        for (int i = 0; i < products.size(); i++) {
            InventoryProduct product = products.get(i);
            InventoryWarehouse store = stores[i % 2];
            int qty = quantities[i];
            int adjustmentQty = i % 3 == 0 ? -2 : 3;

            // The inventory transaction model uses one-to-one keys on product and warehouse,
            // so each product gets one transaction and only the first two rows use a warehouse.
            InventoryTransaction transaction = new InventoryTransaction();
            transaction.setTransactionType(i < 4 ? InventoryTransactionType.PURCHASE
                    : (i == 4 ? InventoryTransactionType.ADJUSTMENT : InventoryTransactionType.SALE));
            transaction.setProduct(product);
            transaction.setWarehouse(i < 2 ? store : null);
            transaction.setPurchaseOrderReference(i == 0 ? po : null);
            transaction.setSalesOrderReference(i == 1 ? so : null);
            transaction.setQuantity(qty);
            transaction.setCostPrice(product.getCostPrice());
            transaction.setTotalValue(product.getCostPrice().multiply(BigDecimal.valueOf(qty)));
            transactionsRepository.save(transaction);

            if (i < 2) {
                InventoryStockAdjustment adjustment = new InventoryStockAdjustment();
                adjustment.setAdjustmentType(adjustmentQty < 0 ? AdjumentType.DECREASE : AdjumentType.INCREASE);
                adjustment.setWarehouse(store);
                adjustment.setProduct(product);
                adjustment.setQuantityAdjustment(adjustmentQty);
                adjustment.setReason(adjustmentQty < 0 ? "Damaged stock write-off" : "Stock count surplus");
                adjustmentRepository.save(adjustment);

                InventoryStockCount count = new InventoryStockCount();
                count.setCountDate(LocalDate.now().minusDays(2));
                count.setWarehouse(store);
                count.setProduct(product);
                count.setSystemCountQuantity(qty);
                count.setPhysicalCountQuantity(qty - 2);
                count.setDiscrepancy(-2);
                stockCountRepository.save(count);
            }

            InventoryValuation valuation = new InventoryValuation();
            valuation.setProduct(product);
            valuation.setItemDescription(product.getItemName());
            valuation.setQuantityOnHand(qty);
            valuation.setCostPrice(product.getCostPrice());
            valuation.setTotalValue(product.getCostPrice().multiply(BigDecimal.valueOf(qty)));
            valuationRepository.save(valuation);
        }
        log.info("[demo-seed] Inventory: 2 warehouses, {} products, 1 customer, 1 PO, 1 SO, adjustments/counts/transactions/valuations", products.size());
    }

    private InventoryWarehouse saveWarehouse(String code, String name, String location) {
        InventoryWarehouse warehouse = new InventoryWarehouse();
        warehouse.setCode(code);
        warehouse.setName(name);
        warehouse.setLocation(location);
        return warehouseRepository.save(warehouse);
    }
}
