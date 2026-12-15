package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.Stages;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_requisition_stage")
@Getter
@Setter
public class ProcurementRequisitionStage extends Stages {
}
