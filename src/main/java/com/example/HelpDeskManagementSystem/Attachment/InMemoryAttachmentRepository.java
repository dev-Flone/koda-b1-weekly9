package com.example.HelpDeskManagementSystem.Attachment;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicLong;

import org.springframework.stereotype.Repository;

@Repository
public class InMemoryAttachmentRepository implements AttachmentRepository {

    private final ConcurrentNavigableMap<Long, Attachment> attachments = new ConcurrentSkipListMap<>();

    private final AtomicLong lastId = new AtomicLong(0);

    @Override
    public Attachment save(Attachment attachment) {

        if (attachment.getId() == null) {
            attachment.setId(lastId.incrementAndGet());
        } else {
            lastId.accumulateAndGet(attachment.getId(), Math::max);
        }

        attachments.put(attachment.getId(), attachment);

        return attachment;
    }

    @Override
    public Optional<Attachment> findById(Long id) {

        return Optional.ofNullable(attachments.get(id));
    }

    @Override
    public List<Attachment> findByTicketId(Long ticketId) {

        return attachments.values()
                .stream()
                .filter(attachment -> ticketId.equals(attachment.getTicketId()))
                .toList();
    }

    @Override
    public void delete(Long id) {

        attachments.remove(id);
    }

}
