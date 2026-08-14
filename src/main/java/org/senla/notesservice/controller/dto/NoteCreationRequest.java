package org.senla.notesservice.controller.dto;

import java.util.Set;

public record NoteCreationRequest(
        String title,
        String content,
        Set<String> tags
) {
}
