import { Table } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React, { useEffect, useState } from 'react';

const listService = service.meta.list;

export default function DetailModal({
  statusColumnRender,
  type,
  updateData,
  groupMap,
  id,
  onClose,
  actions,
  templateSendColumns,
}) {
  const {
    formatReport,
    getReports,
    queryMassSendList,
    queryScheduleList,
    removeMassSend,
  } = actions;
  const [data, setData] = useState();
  async function getSendList() {
    const { rows } = await queryMassSendList(1, 1000, { template: id });

    const reports = await getReports(rows.map((r) => r.id));
    return rows.map((record) => formatReport(record, reports));
  }

  async function getScheduleData() {
    const { rows } = await queryScheduleList(1, 1000, { template: id });
    return rows;
  }

  async function onGetData() {
    const data = await (type === 'send' ? getSendList() : getScheduleData());
    const idList = [];
    for (const r of data) {
      if (groupMap[r.listId]) {
        r.groupName = groupMap[r.listId].name;
      } else if (idList.indexOf(r.listId) === -1) {
        idList.push(r.listId);
      }
    }

    if (idList.length > 0) {
      const { rows } = await listService.getListByIds({ idList: idList.join(',') });

      for (const group of rows) {
        groupMap[group.id] = group;
      }

      for (const record of data) {
        if (groupMap[record.listId]) {
          record.groupName = groupMap[record.listId].name;
        }
      }
    }

    setData(data);
  }

  useEffect(() => {
    onGetData();
  }, []);

  let columns;
  if (type === 'send') {
    columns = templateSendColumns.concat({
      width: 100,
      title: '发送状态',
      key: 'status',
      dataIndex: 'status',
      render: statusColumnRender,
    });
  } else {
    const [batch, groupName, sendDate] = templateSendColumns;
    columns = [batch, groupName, { ...sendDate, dataIndex: 'scheduledDate' }].concat({
      title: '操作',
      key: 'status',
      dataIndex: 'status',
      render: (status, record) => (
        <Table.TableButton
          buttons={[
            {
              icon: 'close',
              danger: true,
              text: '取消定时',
              noIcon: true,
              popUp: {
                title: '确定取消该定时群发吗?',
                onConfirm: async () => {
                  await removeMassSend(record.id);
                  updateData();
                },
              },
            },
          ]}
        />
      ),
    });
  }

  return (
    <Modal closable onCancel={onClose} title="发送列表" size="large">
      <Table loading={!data} rowKey="id" columns={columns} dataSource={data} />
    </Modal>
  );
}
