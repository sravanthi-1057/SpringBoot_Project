
package com.collab.editor.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.collab.editor.entity.DocumentPermission;

public interface DocumentPermissionRepository
        extends JpaRepository<DocumentPermission, Long> {

    List<DocumentPermission> findByDocument_Id(Long documentId);

    List<DocumentPermission> findByUser_Id(Long userId);

    Optional<DocumentPermission> findByDocument_IdAndUser_Id(
            Long documentId, Long userId);

    boolean existsByDocument_IdAndUser_Id(
            Long documentId, Long userId);
}
