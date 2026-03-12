package com.example.bankcards.repository;

import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.CardStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardRepository extends JpaRepository<Card, Long> {

    Page<Card> findByOwnerId(Long ownerId, Pageable pageable);

    Page<Card> findByOwnerIdAndStatus(Long ownerId, CardStatus status, Pageable pageable);

    @Query("SELECT c FROM Card c WHERE c.owner.id = :ownerId AND " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:search IS NULL OR LOWER(c.holderName) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Card> findByOwnerWithFilters(@Param("ownerId") Long ownerId,
                                      @Param("status") CardStatus status,
                                      @Param("search") String search,
                                      Pageable pageable);

    @Query("SELECT c FROM Card c WHERE " +
            "(:ownerId IS NULL OR c.owner.id = :ownerId) AND " +
            "(:status IS NULL OR c.status = :status) AND " +
            "(:search IS NULL OR LOWER(c.holderName) LIKE LOWER(CONCAT('%', :search, '%')) OR " +
            "LOWER(c.owner.username) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Card> findAllWithFilters(@Param("ownerId") Long ownerId,
                                  @Param("status") CardStatus status,
                                  @Param("search") String search,
                                  Pageable pageable);

    boolean existsByCardNumberLast4AndOwnerId(String last4, Long ownerId);
}
