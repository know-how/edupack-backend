package com.edupack.assetmanagement.events;

import java.time.LocalDate;

public record AssetDisposedEvent(Long assetId, LocalDate disposalDate) {
}
