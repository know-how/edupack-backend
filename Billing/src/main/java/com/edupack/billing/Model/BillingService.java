package com.edupack.billing.Model;

import com.edupack.commons.jpa.BaseDao;
import com.edupack.financial.Model.FinancialVotes;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import javax.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.billing.Model
 * @Date 12/11/2022
 */
@Getter
@Setter
@Entity
public class BillingService extends BaseEntity {
    /* Created by knowhow on 12/11/2022 */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false)
    private Boolean billable;


    @Column
    private Boolean taxable;

    @Column
    private String chart_sub_programme_id;

    @Column
    private String chart_programme_id;

//    @Column
//    private FinancialVotes vote;

    @Column
    private Boolean status;

    @Column
    private int weight;

    public static BillingService fromCommand(CreateBillingService createBillingService){
        if (createBillingService == null) {
            return null;
        }

        BillingService billingservice = new BillingService();
        billingservice.update(createBillingService);

        return billingservice;

    }

    private void update(CreateBillingService updateBillingService) {
        this.setTitle(updateBillingService.getTitle());
        this.setBillable(updateBillingService.getBillable());
        this.setTaxable(updateBillingService.getTaxable());
        this.setWeight(updateBillingService.getWeight());
        this.setDescription(updateBillingService.getDescription());
        this.setStatus(updateBillingService.getStatus());
    }
}
 