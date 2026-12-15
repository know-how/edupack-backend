package com.edupack.vouchermanagement.Model;

import com.edupack.commons.jpa.Models.Stages;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "voucher_stage")
@Getter
@Setter
public class VoucherStage extends Stages {

    @Column(name = "allocation", length = 16)
    private String allocation = "Yes";
}
