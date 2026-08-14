package org.senla.notesservice.controller.dto;

import java.time.LocalDateTime;
import java.util.UUID;

public record NoteCreationResponse(
        UUID noteId,
        LocalDateTime createdAt
) {
}
