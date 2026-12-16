
package com.collab.editor.repository;

import com.collab.editor.entity.DocumentUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentUpdateRepository
        extends JpaRepository<DocumentUpdate, Long> {

    List<DocumentUpdate> findByDocumentIdOrderByIdAsc(Long documentId);
}
