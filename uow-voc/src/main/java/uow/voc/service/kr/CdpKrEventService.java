package uow.voc.service.kr;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import uow.voc.domain.KrBlacklist;
import uow.voc.dto.CdpKrEvent;
import uow.voc.repository.KrBlackListRepository;
import uow.voc.util.IntDateUtils;
import uow.voc.util.NumberUtils;
import uow.voc.util.StringUtils;

import java.util.Optional;

/**
 * @Author jitao
 * @create 2022/6/9 19:35
 */

@Service
public class CdpKrEventService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());
    private final int tenantId;
    private final KrBlackListRepository krBlackListRepository;

    public CdpKrEventService(@Value("${cdp.krTenantId}") int tenantId,
                             KrBlackListRepository krBlackListRepository) {
        this.tenantId = tenantId;
        this.krBlackListRepository = krBlackListRepository;
    }

    public void processDataMessage(CdpKrEvent cdpKrEvent) {
        //dealerID check
        if (StringUtils.isNullOrEmpty(cdpKrEvent.getPlaceId())) {
            logger.warn("krEvent 消息体错误:PlaceId= 空,不保存 cdpKrEvent={}", cdpKrEvent);
            return;
        }
        if (StringUtils.isNullOrEmpty(cdpKrEvent.getOneId())) {
            logger.warn("krEvent 消息体错误:oneId= 空,不保存 cdpKrEvent={}", cdpKrEvent);
            return;
        }

        //判断 "is_k_r_block":"1"
        int count = NumberUtils.toInt(cdpKrEvent.getContext().getOrDefault("is_k_r_block", -1), -1);
        if (count == -1) {
            logger.warn("krEvent 消息体错误:is_k_r_block= 非1 ，cdpKrEvent={}", cdpKrEvent);
            return;
        }
        Optional<KrBlacklist> opt = krBlackListRepository.findByTenantIdAndCdmIdAndDealerId(tenantId, cdpKrEvent.getOneId(), cdpKrEvent.getPlaceId());

        KrBlacklist krBlackList = opt.orElse(new KrBlacklist(tenantId,
                cdpKrEvent.getOneId(),
                cdpKrEvent.getPlaceId()));

        krBlackList.setPday(cdpKrEvent.getPday());
        krBlackList.setValid(1);
        //保存或更新，根据 id主键
        krBlackListRepository.save(krBlackList);

        logger.info("VocKrBlackList saved: {}", krBlackList);
    }

    public void processControlMessage(CdpKrEvent cdpKrEvent) {
        if (!"finished".equals(cdpKrEvent.getStatus())) {
            logger.warn("cdp topic krEvent Unknown status: {}", cdpKrEvent.getStatus());

            return;
        }
        //1.获取当天发送黑名单数量=context.count
        int count = NumberUtils.toInt(cdpKrEvent.getContext().getOrDefault("count", -1), -1);

        if (count == -1) {
            logger.warn("cdp topic krEvent Invalid count: {}", cdpKrEvent.getContext().getOrDefault("count", -1));

            return;
        }

        int mysqlCount = krBlackListRepository.countByTenantIdAndPdayAndValid(tenantId, cdpKrEvent.getPday(), 1);
        if(count != mysqlCount){
            logger.warn("cdp消息count数量和数据库pday不一致，pday={},tenantId={}，count={},mysqlCount={}",cdpKrEvent.getPday(),tenantId,count,mysqlCount);
        }
        // 检查数量

        //2.查询黑名单表 所有pday +valid=1的count数量，有差距打印error日志。
        //3. 更新黑名单表 set valid=0 where pday ！=$pday and valid=1
        krBlackListRepository.updateInvalidItems(tenantId, cdpKrEvent.getPday());

        logger.info("更新valid=0 Finished process blacklist for pday={}", cdpKrEvent.getPday());

        //4.清理KR黑名单 pday < 消息体pday - 3
        int old = IntDateUtils.minusDays(cdpKrEvent.getPday(), 3);
        krBlackListRepository.deleteOldItems(tenantId, old);
    }
}
