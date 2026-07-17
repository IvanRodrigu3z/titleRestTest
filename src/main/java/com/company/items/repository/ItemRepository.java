package com.company.items.repository;

import com.company.items.model.entity.Item;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Persistence access for {@link Item}.
 *
 * <p>The method {@link #findItemsWithAverageRatingLowerThan(Double)} is implemented with a single
 * JPQL query using {@code LEFT JOIN}, {@code GROUP BY} and {@code HAVING}. This design:
 * <ul>
 *   <li>Computes the average rating entirely in the database (one round-trip)</li>
 *   <li>Avoids the N+1 problem by never loading reviews per item in a loop</li>
 *   <li>Treats items without reviews as average {@code 0} via {@code COALESCE(AVG(...), 0)}</li>
 * </ul>
 */
@Repository
public interface ItemRepository extends JpaRepository<Item, Long>, JpaSpecificationExecutor<Item> {

    /**
     * Returns every item whose average review rating is strictly lower than {@code rating}.
     *
     * <p>Why JPQL + LEFT JOIN + GROUP BY + HAVING:
     * <ol>
     *   <li>{@code LEFT JOIN} includes items with zero reviews (inner join would exclude them)</li>
     *   <li>{@code AVG(r.rating)} aggregates in SQL — no in-memory averaging over collections</li>
     *   <li>{@code COALESCE(..., 0)} maps NULL average (no reviews) to 0 as required</li>
     *   <li>{@code HAVING} filters after aggregation in one query — no second pass / N+1</li>
     * </ol>
     *
     * <p>Hibernate 6 generates a single SQL statement similar to:
     * <pre>
     * SELECT i.id, i.title, i.description
     * FROM items i
     * LEFT JOIN reviews r ON r.item_id = i.id
     * GROUP BY i.id, i.title, i.description
     * HAVING COALESCE(AVG(r.rating), 0) &lt; ?
     * </pre>
     */
    @Query("""
            SELECT i
            FROM Item i
            LEFT JOIN i.reviews r
            GROUP BY i.id, i.title, i.description
            HAVING COALESCE(AVG(r.rating), 0) < :rating
            """)
    List<Item> findItemsWithAverageRatingLowerThan(@Param("rating") Double rating);

    @Query("""
            SELECT i.title
            FROM Item i
            LEFT JOIN i.reviews r
            GROUP BY i.id, i.title
            HAVING COALESCE(AVG(r.rating), 0) < :rating
            """)
    List<String> findTitlesWithAverageRatingLowerThan(@Param("rating") Double rating);

    Page<Item> findAll(Specification<Item> specification, Pageable pageable);
}
