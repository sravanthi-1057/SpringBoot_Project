
package com.collab.editor.repository;

import com.collab.editor.entity.Document;
import com.collab.editor.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentRepository
        extends JpaRepository<Document, Long> {

    List<Document> findByCreatedBy(User user);
}
