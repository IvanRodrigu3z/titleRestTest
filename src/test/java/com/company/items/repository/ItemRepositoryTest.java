package com.company.items.repository;

import com.company.items.model.entity.Item;
import com.company.items.model.entity.Review;
import com.company.items.model.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@Testcontainers(disabledWithoutDocker = true)
@ActiveProfiles("test")
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class ItemRepositoryTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("itemsdb_test")
            .withUsername("items")
            .withPassword("items");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "none");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanBusinessData() {
        // Flyway seeds demo data; clear for isolated repository assertions
        entityManager.getEntityManager().createQuery("DELETE FROM Review").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM Item").executeUpdate();
        entityManager.getEntityManager().createQuery("DELETE FROM User").executeUpdate();
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    @DisplayName("findItemsWithAverageRatingLowerThan uses single aggregated query semantics")
    void findItemsWithAverageRatingLowerThan() {
        User alice = persistUser("alice", "alice@test.com");
        User bob = persistUser("bob", "bob@test.com");

        Item low = persistItem("Low Rated", "avg 2.5");
        Item high = persistItem("High Rated", "avg 5.0");
        Item none = persistItem("No Reviews", "avg 0");

        persistReview(2.0, alice, low);
        persistReview(3.0, bob, low);
        persistReview(5.0, alice, high);
        entityManager.flush();
        entityManager.clear();

        List<Item> result = itemRepository.findItemsWithAverageRatingLowerThan(4.5);

        assertThat(result)
                .extracting(Item::getTitle)
                .containsExactlyInAnyOrder("Low Rated", "No Reviews")
                .doesNotContain("High Rated");
    }

    @Test
    @DisplayName("items without reviews are treated as average 0")
    void itemsWithoutReviewsCountAsZero() {
        persistItem("Orphan Item", "no reviews");
        entityManager.flush();
        entityManager.clear();

        List<Item> belowOne = itemRepository.findItemsWithAverageRatingLowerThan(1.0);
        List<Item> belowZero = itemRepository.findItemsWithAverageRatingLowerThan(0.0);

        assertThat(belowOne).extracting(Item::getTitle).contains("Orphan Item");
        assertThat(belowZero).extracting(Item::getTitle).doesNotContain("Orphan Item");
    }

    private User persistUser(String username, String email) {
        return entityManager.persist(User.builder().username(username).email(email).build());
    }

    private Item persistItem(String title, String description) {
        return entityManager.persist(Item.builder().title(title).description(description).build());
    }

    private void persistReview(double rating, User user, Item item) {
        entityManager.persist(Review.builder().rating(rating).comment("c").user(user).item(item).build());
    }
}
