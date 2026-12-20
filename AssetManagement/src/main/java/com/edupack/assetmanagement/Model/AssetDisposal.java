package com.edupack.assetmanagement.Model;

import com.edupack.commons.jpa.Models.BaseEntity;
import com.edupack.financialcore.Model.JournalEntry;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;

@Entity
@Table(name = "asset_disposal")
@Getter
@Setter
public class AssetDisposal extends BaseEntity {

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "asset_id", nullable = false)
    private Asset asset;

    @Column(name = "date_disposed")
    private LocalDate dateDisposed;

    @Column(name = "disposal_type", length = 64)
    private String disposalType;

    @Column(name = "reason", length = 500)
    private String reason;

    @Column(name = "disposer", length = 120)
    private String disposer;

    @Column(name = "permission_path", length = 1000)
    private String permissionPath;

    @Column(name = "sale_proceeds", precision = 19, scale = 4)
    private BigDecimal saleProceeds = BigDecimal.ZERO;

    @Column(name = "buyer", length = 255)
    private String buyer;

    @Column(name = "net_book_value", precision = 19, scale = 4)
    private BigDecimal netBookValue;

    @Column(name = "gain_loss", precision = 19, scale = 4)
    private BigDecimal gainLoss;

    @Column(name = "journal_entry_id")
    private Long journalEntryId;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "journal_entry_id", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private JournalEntry journalEntry;

    @JsonProperty("journalEntry")
    public Map<String, Object> journalEntrySummary() {
        if (journalEntry == null) return null;
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("id", journalEntry.getId());
        map.put("entryNumber", journalEntry.getEntryNumber());
        map.put("status", journalEntry.getStatus());
        map.put("entryDate", journalEntry.getEntryDate());
        map.put("label", journalEntry.getEntryNumber());
        return map;
    }
}
