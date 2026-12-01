package cd.evacompta.repository;

import cd.evacompta.model.SiteContent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface SiteContentRepository extends JpaRepository<SiteContent, Long> {
    Optional<SiteContent> findByContentKey(String contentKey);
    boolean existsByContentKey(String contentKey);
    List<SiteContent> findAllByOrderByPageAscIdAsc();
}
