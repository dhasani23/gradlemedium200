package com.gradlemedium200.ordermanagement.repository;

import com.gradlemedium200.ordermanagement.model.Discount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Discount entity operations.
 */
@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {
    
    /**
     * Find a discount by its code.
     *
     * @param code the discount code
     * @return an Optional containing the discount if found
     */
    Optional<Discount> findByCode(String code);
    
    /**
     * Find all active discounts.
     *
     * @return a list of active discounts
     */
    List<Discount> findByActiveTrue();
    
    /**
     * Find all discounts that have not expired yet.
     *
     * @param currentDate the date to check against
     * @return a list of non-expired discounts
     */
    List<Discount> findByExpirationDateAfterOrExpirationDateIsNull(LocalDate currentDate);
    
    /**
     * Find all active and non-expired discounts.
     *
     * @param currentDate the date to check against
     * @return a list of active and non-expired discounts
     */
    List<Discount> findByActiveTrueAndExpirationDateAfterOrActiveTrueAndExpirationDateIsNull(
            LocalDate currentDate, LocalDate sameDate);
    
    /**
     * Find discounts applicable to a specific product category.
     *
     * @param categoryId the category ID
     * @return a list of discounts applicable to the category
     */
    List<Discount> findByCategoryId(Long categoryId);
}