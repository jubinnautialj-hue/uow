import { Table, Typography, Row } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import React, { useEffect, useState } from 'react';
import IconBlock from '../../../implementation_guide/IconBlock';
const AppService = service.app.app;
const { Text } = Typography;

export default function AppPushIdentity({ id }) {
  const [identities, setIdentities] = useState([]);

  async function getAppPushIdentity() {
    if (id) {
      const { rows } = await AppService.appNotificationIdentity(id);
      setIdentities(rows);
    } else {
      setAppPushIdentity([]);
    }
  }

  useEffect(() => {
    getAppPushIdentity();
  }, [id]);

  return (
    identities.length > 0 && (
      <Table
        dataSource={identities}
        columns={[
          {
            dataIndex: 'appName',
            title: '推送应用',
            render: (appName) => {
              return (
                <Row type="flex" align="middle">
                  <IconBlock bgcolor="rgb(254, 179, 77)" icon="cl:appxiaoxituisong" />
                  <Text style={{ marginLeft: 5 }}>{appName}</Text>
                </Row>
              );
            },
          },
          {
            dataIndex: 'providerLabel',
            title: '推送渠道',
          },
          { dataIndex: 'osLabel', title: '操作系统' },
          {
            dataIndex: 'pushId',
            title: 'Push Id',
          },
        ]}
      />
    )
  );
}
