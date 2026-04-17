package uow.email.adapter.repository;


import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.stereotype.Repository;
import uow.email.adapter.domain.UeaTemplate;

import java.util.Optional;

@Repository
public interface EaTemplateRepository extends PagingAndSortingRepository<UeaTemplate, Long> {

    boolean existsByTenantIdAndTemplateId(int tenantId, long templateId);

    Optional<UeaTemplate> findByTenantIdAndTemplateId(int tenantId, long templateId);
}
