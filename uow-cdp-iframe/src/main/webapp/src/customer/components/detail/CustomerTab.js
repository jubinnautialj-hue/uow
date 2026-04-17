import { Card, Icon, Tabs } from '@convertlab/c-design';
import { util } from '@convertlab/ui-common';
import React, { useState } from 'react';
import DataTable from '../../../udo/components/DataTable';
import AddressList from './AddressList';
import GoodsList from './GoodsList';
import IdentityChannel from './IdentityChannel';
import AppPushIdentity from './AppPushIdentity';
import OrderList from './OrderList';
import TaskList from './TaskList';
import Timeline from './Timeline';
const { GOODS_DISPLAY } = util;

const countDisplay = (count) =>
  count > 99 ? (
    <span>
      99<sup>+</sup>
    </span>
  ) : (
    count
  );

const TAB_TYPE = {
  TIMELINE: 'timeline',
  ORDER: 'order',
  GOODS: 'goods',
  TASK: 'task',
  ADDRESS: 'address',
  IDENTITY: 'identity',
  UDO: 'udo',
};

const Tab = ({ icon, total, title }) => (
  <span className="cl-icon-text">
    <Icon type={icon} />
    <span>
      {title}
      {total !== undefined ? `(${countDisplay(total)})` : ''}
    </span>
  </span>
);

export default function CustomerTab({
  id,
  touchPoints,
  pubAccountList,
  allMetas,
  systemStatistics,
  eventMeta,
  rights,
  eventSetting,
  customer,
  campaign,
  editable,
  stages,
  loadingStatistics,
  udoWidgets,
}) {
  const [tab, setTab] = useState(TAB_TYPE.TIMELINE);

  // todo: get total and show in Tab
  return (
    <Card>
      <Tabs type="card" activeKey={tab} onChange={setTab}>
        <Tabs.TabPane key={TAB_TYPE.TIMELINE} tab={<Tab title="时间轴" icon="share-alt" />}>
          <Timeline
            id={id}
            eventMeta={eventMeta}
            campaign={campaign}
            stages={stages}
            eventSetting={eventSetting}
            editable={editable}
          />
        </Tabs.TabPane>
        <Tabs.TabPane key={TAB_TYPE.IDENTITY} tab={<Tab title="客户身份" icon="idcard" />}>
          <IdentityChannel
            id={id}
            pubs={pubAccountList}
            touchPoints={touchPoints}
            rights={rights}
          />
          <AppPushIdentity id={id} />
        </Tabs.TabPane>
        <Tabs.TabPane key={TAB_TYPE.ORDER} tab={<Tab title="订单" icon="shopping-cart" />}>
          <OrderList id={id} statistics={systemStatistics} loading={loadingStatistics} />
        </Tabs.TabPane>

        {rights('feature.goods') && (
          <Tabs.TabPane
            key={TAB_TYPE.GOODS}
            tab={<Tab icon={GOODS_DISPLAY.icon || 'shopping-card'} title={GOODS_DISPLAY.name} />}
          >
            <GoodsList id={id} rights={rights} />
          </Tabs.TabPane>
        )}
        {rights('feature.udo') && (
          <Tabs.TabPane key={TAB_TYPE.UDO} tab={<Tab icon="cl:guanlianfenxi" title="关联对象" />}>
            {udoWidgets.map((widget, index) => {
              const { udoInfo, objId, name, fieldId } = widget;
              const sameObjRef = udoWidgets.filter((w) => w.objId === objId);
              let tableTitle = udoInfo.name;
              if (sameObjRef.length > 1) {
                tableTitle = `${tableTitle}-${name}`;
              }
              return (
                <DataTable
                  fieldName={name}
                  fieldId={fieldId}
                  dataSource={widget.data}
                  udoInfo={udoInfo}
                  fields={udoInfo.fields}
                  useIn={'customer'}
                  showDivider={index !== udoWidgets.length - 1}
                  tableTitle={tableTitle}
                  customerId={id}
                />
              );
            })}
          </Tabs.TabPane>
        )}
        {rights('task.read') && rights('feature.task') && (
          <Tabs.TabPane key={TAB_TYPE.TASK} tab={<Tab title="任务" icon="bars" />}>
            <TaskList id={id} rights={rights} customerName={customer.displayName} />
          </Tabs.TabPane>
        )}
        {rights('feature.customer_detail_address') && (
          <Tabs.TabPane tab={<Tab icon="environment-o" title="收货地址" />} key={TAB_TYPE.ADDRESS}>
            <AddressList id={id} />
          </Tabs.TabPane>
        )}
      </Tabs>
    </Card>
  );
}
