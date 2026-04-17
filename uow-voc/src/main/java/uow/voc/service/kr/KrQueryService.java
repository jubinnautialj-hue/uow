package uow.voc.service.kr;


import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uow.voc.domain.KrBlacklist;
import uow.voc.dto.KrWebhookRequest;
import uow.voc.repository.KrBlackListRepository;
import uow.voc.service.dmhub.DmHubApiService;
import uow.voc.util.TimeUtils;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class KrQueryService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Autowired
    private final ObjectMapper objectMapper;
    private final KrBlackListRepository krBlackListRepository;
    private final DmHubApiService dmHubApiService;


    public KrQueryService(ObjectMapper objectMapper,
                          KrBlackListRepository krBlackListRepository,
                          DmHubApiService dmHubApiService) {
        this.objectMapper = objectMapper;
        this.krBlackListRepository = krBlackListRepository;
        this.dmHubApiService = dmHubApiService;
    }

    public void queryAndAddEvents(KrWebhookRequest request) {
        logger.info("query  begin .....");
        String cdmId = request.getCdmId();
        String dealerId = request.getPlaceId();

        KrBlacklist res = this.findByCdmIdAndDealerIdAndVliad(cdmId, dealerId, 1);
        Map<String, Object> eventMap = new HashMap<>();
        eventMap.put("customerId", request.getCustomerId());
        eventMap.put("event", "c_k_r_result");
        eventMap.put("c_brand", request.getBrand());
        eventMap.put("c_retail_id", request.getRetailId());
        eventMap.put("c_dealer_name", request.getDealerName());
        eventMap.put("c_placeid", dealerId);
        eventMap.put("campaign", request.getCampaign());
        eventMap.put("date", TimeUtils.format(TimeUtils.cstNow()));
        if (res != null) {
            eventMap.put("c_k_r_block", "是");
        } else {
            eventMap.put("c_k_r_block", "否");
        }
        addEvents(eventMap);
        try {
            logger.info("findByCdmIdAndDealerId：{}。", objectMapper.writeValueAsString(res));
        } catch (JsonProcessingException e) {
            logger.error("findByCdmIdAnddelearId异常", e);
        }
    }

    private void addEvents(Map eventMap) {
        Optional<Map> resultOpt = dmHubApiService.batchPushEvents(eventMap);
        Map resultMap = resultOpt.get();
        try {
            logger.info("kr query 增加事件结果：{}。", objectMapper.writeValueAsString(resultMap));
        } catch (JsonProcessingException e) {
            logger.error("kr query 增加事件返回值转化异常", e);
        }
    }

    /**
     *
     */
    public boolean existsByCdmIdAndDealerId(String cdmId, String dealerId) {
        return krBlackListRepository.existsByCdmIdAndDealerId(cdmId, dealerId);
    }

    /**
     *
     */
    public KrBlacklist findByCdmIdAndDealerId(String cdmId, String dealerId) {
        Optional<KrBlacklist> opt = krBlackListRepository.findByCdmIdAndDealerId(cdmId, dealerId);
        if (!opt.isPresent()) {
            return null;
        }
        logger.info("find end...");
        return opt.get();
    }

    public KrBlacklist findByCdmIdAndDealerIdAndVliad(String cdmId, String dealerId, Integer valid) {
        Optional<KrBlacklist> opt = krBlackListRepository.findByCdmIdAndDealerIdAndValid(cdmId, dealerId, valid);
        if (!opt.isPresent()) {
            return null;
        }
        logger.info("find end...");
        return opt.get();
    }
}
