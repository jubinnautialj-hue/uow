
package uow.voc.repository;


import org.springframework.data.jdbc.repository.query.Modifying;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import uow.voc.config.TableNames;
import uow.voc.domain.KrBlacklist;

import java.util.Optional;

@Repository
public interface KrBlackListRepository extends PagingAndSortingRepository<KrBlacklist, Long> {

    boolean existsByCdmIdAndDealerIdAndTenantId(String cdmId, String dealerId, int tenantId);

    boolean existsByCdmIdAndDealerId(String cdmId, String dealerId);

    Optional<KrBlacklist> findByCdmIdAndDealerId(String cdmId, String dealerId);

    Optional<KrBlacklist> findByCdmIdAndDealerIdAndValid(String cdmId, String dealerId, int valid);

    int countByPdayAndValid(int pday, int valid);


    Optional<KrBlacklist> findByTenantIdAndCdmIdAndDealerId(int tenantId, String cdmId, String dealerId);

    int countByTenantIdAndPdayAndValid(int tenantId, int pday, int valid);

    @Modifying
    @Query("update " + TableNames.KR_BLACKLIST + " set valid=0 where tenant_id=:tenantId and valid=1 and pday!=:pday")
    void updateInvalidItems(@Param("tenantId") int tenantId,
                            @Param("pday") int pday);

    @Modifying
    @Query("delete from " + TableNames.KR_BLACKLIST + " where tenant_id=:tenantId and pday<=:old")
    void deleteOldItems(@Param("tenantId") int tenantId,
                        @Param("old") int old);
}