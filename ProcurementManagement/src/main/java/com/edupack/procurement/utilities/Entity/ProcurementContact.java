package com.edupack.procurement.utilities.Entity;

import com.edupack.procurement.utilities.commands.CreateProcurementContact;
import com.edupack.commons.jpa.BaseEntity;
import lombok.Getter;
import lombok.Setter;

import jakarta.persistence.*;

/**
 * @author knowhow
 * @Project IntelliJ IDEA
 * @Package com.edupack.procurement.common.Entity
 * @Date 17/11/2022
 */
@Getter
@Setter
@Entity
public class ProcurementContact extends BaseEntity {
    /* Created by knowhow on 17/11/2022 */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String telephone;

    @Column(nullable = false)
    private String mobile;

    public static ProcurementContact fromCommand(CreateProcurementContact createProcurementContact) {
        if (createProcurementContact == null) {
            return null;
        }

        ProcurementContact procurementContact = new ProcurementContact();
        procurementContact.update(createProcurementContact);
        return procurementContact;
    }

    public void update(CreateProcurementContact updateProcurementContact) {
        this.setEmail(updateProcurementContact.getEmail());
        this.setTelephone(updateProcurementContact.getTelephone());
        this.setMobile(updateProcurementContact.getMobile());
    }
}
 