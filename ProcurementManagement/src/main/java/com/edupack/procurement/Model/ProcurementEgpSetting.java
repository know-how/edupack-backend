package com.edupack.procurement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "procurement_egp_setting")
@Getter
@Setter
public class ProcurementEgpSetting extends BaseEntity {

    @Column(nullable = false)
    private boolean enabled = true;

    @Column(name = "simulation_mode", nullable = false)
    private boolean simulationMode = true;

    @Column(length = 32)
    private String environment = "SANDBOX";

    @Column(name = "base_url", length = 255)
    private String baseUrl = "https://egp.gov.zw/api/v1";

    @Column(name = "api_key", length = 500)
    private String apiKey;

    @Column(name = "entity_code", length = 64)
    private String entityCode;

    @Column(name = "entity_name", length = 255)
    private String entityName;

    @Column(name = "publish_path", length = 255)
    private String publishPath = "/tenders/publish";

    @Column(name = "default_currency", length = 8)
    private String defaultCurrency = "USD";

    @Column(name = "default_category", length = 120)
    private String defaultCategory = "Goods";

    @Column(name = "timeout_seconds")
    private Integer timeoutSeconds = 30;
}
