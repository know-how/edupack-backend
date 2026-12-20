package com.edupack.assetmanagement.services.commands;

public record RejectAssetTransferCommand(String rejectedBy, String reason) {
}
