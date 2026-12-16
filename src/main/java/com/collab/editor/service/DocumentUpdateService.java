
package com.collab.editor.service;

import com.collab.editor.entity.DocumentUpdate;
import com.collab.editor.repository.DocumentUpdateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DocumentUpdateService {

    private final DocumentUpdateRepository repository;

    public DocumentUpdateService(DocumentUpdateRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void saveUpdate(Long documentId, String updateData) {
        DocumentUpdate update = new DocumentUpdate();
        update.setDocumentId(documentId);
        update.setUpdateData(updateData);
        repository.save(update);
    }

    public List<DocumentUpdate> getUpdates(Long documentId) {
        return repository.findByDocumentIdOrderByIdAsc(documentId);
    }
}
