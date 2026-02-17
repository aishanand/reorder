package com.example.audiobooks.repository;

import com.example.audiobooks.entity.Audiobook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AudiobookRepository extends JpaRepository<Audiobook, Long> {

    /**
     * Returns all books sorted: pinned first (ascending readOrder), then unpinned (ascending readOrder).
     */
    @Query("SELECT a FROM Audiobook a ORDER BY a.pinned DESC, a.readOrder ASC")
    List<Audiobook> findAllOrdered();

    /**
     * Fetch the minimum readOrder among pinned rows (to place newly pinned rows before them).
     */
    @Query("SELECT COALESCE(MIN(a.readOrder), 1.0) FROM Audiobook a WHERE a.pinned = true")
    Double findMinPinnedOrder();

    /**
     * Fetch the maximum readOrder among pinned rows.
     */
    @Query("SELECT COALESCE(MAX(a.readOrder), 0.0) FROM Audiobook a WHERE a.pinned = true")
    Double findMaxPinnedOrder();

    /**
     * Fetch the minimum readOrder among unpinned rows.
     */
    @Query("SELECT COALESCE(MIN(a.readOrder), 101.0) FROM Audiobook a WHERE a.pinned = false")
    Double findMinUnpinnedOrder();

    /**
     * Count of pinned rows.
     */
    @Query("SELECT COUNT(a) FROM Audiobook a WHERE a.pinned = true")
    long countPinned();

    /**
     * Bulk-update pinned flag by id list.
     */
    @Modifying
    @Query("UPDATE Audiobook a SET a.pinned = :pinned WHERE a.id IN :ids")
    void updatePinnedByIds(@Param("ids") List<Long> ids, @Param("pinned") boolean pinned);
}
