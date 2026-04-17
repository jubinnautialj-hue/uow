import { service } from '@convertlab/ui-common';
import { Select } from '@convertlab/uilib';
import React, { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react';

const MarketService = service.market.index;

let campaignListCache;
export default forwardRef(function CampaignSelector(props, ref) {
  const { campaignId, eventCampaignUuid, contentId, contentType } = props;
  const [campaignList, setCampaignList] = useState([]);
  const [campaignGroupList, setCampaignGroupList] = useState([]);
  const [relatedCampaignList, setRelatedCampaignList] = useState([]);
  const [campaignContentId, setCampaignContentId] = useState();
  const [uuid, setUuid] = useState(eventCampaignUuid);
  const [groupId, setGroupId] = useState(props.groupId);
  const initUuid = useRef(eventCampaignUuid);
  const initGroupId = useRef(groupId);

  useImperativeHandle(ref, () => ({
    isDirty() {
      return uuid != initUuid.current || groupId != initGroupId.current;
    },
    async saveCampaign(contentId) {
      if (!uuid) {
        if (campaignContentId) {
          await MarketService.marketContent.delete(campaignContentId);
        }

        return;
      }

      const data = {
        contentId,
        contentType,
        groupId: groupId || 0,
        eventCampaignUuid: uuid,
      };

      const campaign = relatedCampaignList.find((item) => item.campaignUuid == uuid);
      if (campaign) {
        data.campaignContentId = campaign.id;
        await MarketService.marketContent.update(data);
      } else {
        const campaign = campaignList.find((item) => item.uuid === uuid);
        data.campaignId = campaign?.id;
        await MarketService.marketContent.add(data);
      }
      return true;
    },
  }));

  async function getCampaignList() {
    if (!campaignListCache) {
      const params = {
        rows: 9999,
        folderId: -1,
        select: 'id,uuid,title',
        order: 'desc',
      };
      const { rows } = await MarketService.getList(params);
      campaignListCache = rows;
    }
    setCampaignList(campaignListCache);
  }

  async function getCampaignGroupList(campaignId) {
    setCampaignGroupList([]);
    if (!campaignId) {
      return;
    }
    const { rows: groups } = await MarketService.marketContent.groupList(campaignId);
    if (groups?.length > 0) {
      setCampaignGroupList([{ id: 0, name: '未分组' }].concat(groups));
    }
  }

  async function getRelatedCampaign(id) {
    const { rows } = await MarketService.marketContent.getContentRelateCampaign({
      contentType,
      contentId: id,
    });
    if (!rows) return;
    setRelatedCampaignList(rows);

    let eventCampaign;
    if (contentType === 'list' || contentType === 'storeGroup') {
      eventCampaign = rows[0];
    } else {
      eventCampaign = rows.find((item) => item.isEventCampaign);
    }

    if (!eventCampaign) return;

    setCampaignContentId(eventCampaign.id);
    getCampaignGroupList(eventCampaign.campaignId);
    setGroupId(eventCampaign.groupId);
    setUuid(eventCampaign.campaignUuid);

    initUuid.current = eventCampaign.campaignUuid;
    initGroupId.current = eventCampaign.groupId;
  }

  useEffect(() => {
    getCampaignList();
    if (contentId) {
      getRelatedCampaign(contentId);
    } else if (campaignId) {
      getCampaignGroupList(campaignId);
    }
  }, []);

  function onChangeCampaign(uuid, option) {
    getCampaignGroupList(option?.props?.data?.id);
    setGroupId();
    setUuid(uuid);
  }

  return (
    <>
      <Select
        className="-line-start"
        allowClear
        onChange={onChangeCampaign}
        options={campaignList}
        optionLabelKey="title"
        optionValueKey="uuid"
        placeholder="请选择"
        value={uuid}
      />
      {!!campaignGroupList.length && (
        <Select
          className="-line-start"
          allowClear
          placeholder="请选择分组"
          value={groupId}
          options={campaignGroupList}
          optionLabelKey="name"
          onChange={setGroupId}
          style={{ width: '100%' }}
        />
      )}
    </>
  );
});
