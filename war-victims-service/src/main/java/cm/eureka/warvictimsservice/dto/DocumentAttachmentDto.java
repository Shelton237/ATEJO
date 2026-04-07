package cm.eureka.warvictimsservice.dto;

import cm.eureka.warvictimsservice.entities.DocumentAttachment;

import java.util.Base64;

public record DocumentAttachmentDto(
        String fileName,
        String contentType,
        long size,
        String data
) {

    public static DocumentAttachmentDto fromEntity(DocumentAttachment attachment) {
        if (attachment == null) {
            return new DocumentAttachmentDto(null, null, 0, null);
        }
        byte[] blob = attachment.getData();
        long computedSize = blob != null ? blob.length : 0;
        String base64 = blob != null && blob.length > 0 ? Base64.getEncoder().encodeToString(blob) : null;
        return new DocumentAttachmentDto(
                attachment.getFileName(),
                attachment.getContentType(),
                computedSize,
                base64
        );
    }
}
