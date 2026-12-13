package com.example.HelpDeskManagementSystem.Attachment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.Test;

class InMemoryAttachmentRepositoryTest {

    @Test
    void saveShouldAssignIdAndFindById() {
        InMemoryAttachmentRepository repository = new InMemoryAttachmentRepository();
        Attachment attachment = new Attachment(null, 42L, "a.pdf", "stored.pdf",
                "application/pdf", 10L, Instant.now());

        Attachment saved = repository.save(attachment);

        assertNotNull(saved.getId());
        assertEquals(saved, repository.findById(saved.getId()).orElseThrow());
    }

    @Test
    void findByTicketIdShouldMatchTicketIdNotAttachmentId() {
        InMemoryAttachmentRepository repository = new InMemoryAttachmentRepository();
        repository.save(new Attachment(null, 42L, "a.pdf", "a-stored.pdf",
                "application/pdf", 10L, Instant.now()));
        repository.save(new Attachment(null, 43L, "b.pdf", "b-stored.pdf",
                "application/pdf", 10L, Instant.now()));

        var result = repository.findByTicketId(42L);

        assertEquals(1, result.size());
        assertEquals(42L, result.get(0).getTicketId());
    }

    @Test
    void deleteShouldRemoveAttachment() {
        InMemoryAttachmentRepository repository = new InMemoryAttachmentRepository();
        Attachment saved = repository.save(new Attachment(null, 42L, "a.pdf", "a-stored.pdf",
                "application/pdf", 10L, Instant.now()));

        repository.delete(saved.getId());

        assertTrue(repository.findById(saved.getId()).isEmpty());
    }
}
