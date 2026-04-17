import React from 'react';
import moment from 'moment';
import { Table, message, Icon, Row, Spin } from 'antd';
var WechatService = require('@convertlab/ui-common').service.content.wechat;
var ListService = require('@convertlab/ui-common').service.meta.list;
import { urls } from '@convertlab/ui-common';
import { Modal, IconButton } from '@convertlab/uilib';
import MmsService from "../services/mms";
var getFakeProcess = require('@convertlab/ui-common').util.fakeProcess;

const ListMap = {};
export default class MassSendCmp extends React.Component {
  componentWillMount() {
    const { sendRecords, sendable } = this.props;
    this.state = {
      sendRecords,
    };

    this.columns = [
      {
        title: '发送对象', dataIndex: 'groupName', width: '25%',
        render: (_, record) => {
          const { meta,listId } = record;
          let groupName = JSON.parse(meta).groupName
          return <a href={`/application/targetgroup/index.html#/view/${listId}`} target="_blank">{groupName}</a>
        }
      },
      {
        title: '发送时间', dataIndex: 'sentDate', width: '25%',
        render: (_, record) => {
          let icon, sendTime;
          let timeType = JSON.parse(record.meta).timeType
          if (record.status === 'ready' && timeType != "now") {
            sendTime = record.scheduledDate;
            icon = ' fa fa-clock-o';
          } else {
            sendTime = record.sentDate || record.scheduledDate;
            icon = ' fa fa-paper-plane-o';
          }

          return (
            <Row gutter={8}>
              <Icon type={icon} />
              {sendTime ? moment(sendTime).format('YYYY-MM-DD HH:mm:ss') : ''}
            </Row>
          );
        },
      },
      {
        title: '发送人数', dataIndex: 'sendCount',
        render:(_, record) => {
          return <span>{record.sendCount}</span>
        },
      },
      {
        title: '发送成功数', dataIndex: 'deliveredCount',
        render:(_, record) => {
          return <span>{record.deliveredCount}</span>
        },
      },
      {
        title: '发送状态或操作',
        render: (value, record) => {
          let timeType = JSON.parse(record.meta).timeType
          if(record.status === 'ready' && timeType != "now"){
            return (
              <IconButton
                text="取消发送"
                danger
                noIcon
                // disabled={!sendable}
                popUp={{
                  title: '确定取消该定时群发吗?',
                  onConfirm: () => {
                    MmsService.cancelScheduled(record.id).then(res => {
                      if(res.code == "success"){
                        message.success("成功取消！")
                      }
                    })
                  }
                }}
              />
            );
          }else if(record.status === 'sending'){
            return (
              <span>正在发送</span>
            );
          }else if(record.status === 'ready' && timeType == "now"){
            return (
              <span>正在发送</span>
            );
          }else{
            return (
             <span>已发送</span>
            );
          }
        },
      },
    ];
  }

  componentWillReceiveProps(nextProps){
    if(nextProps.sendRecords !== this.state.sendRecords){
      this.setState({
        sendRecords:nextProps.sendRecords
      });
    }
  }

  shouldComponentUpdate(preProps, preState) {
    return preState.sendRecords !== this.state.sendRecords;
  }

  updateDownloadStatus = (id, props) => {
    this.setState({
      sendRecords: this.state.sendRecords.map(r => {
        if (r.id === id) {
          return { ...r, ...props };
        }
        return r;
      })
    });
  };

  stopExport = (id, props) => {
    const { error } = props;
    if (error) {
      message.error('导出数据失败');
    }

    this.updateDownloadStatus(id, { ...props, downloading: false });
  };

  exportResult = (record) => {
    this.updateDownloadStatus(record.id, { downloading: '正在创建导出任务...' });
    WechatService.template.exportTemplate(record.uuid).done(data => {
      if (data.res) {
        this.updateDownloadStatus(record.id, { downloading: '正在导出...' });
        record.fakeProcess.start({
          isFinished: (data) => {
            if (data.status === 'finished' && data.attachmentId > 0) {
              location.href = `/file/download/${data.attachmentId}`;
              this.stopExport(record.id, { attachmentId: data.attachmentId });
              return true;
            } else if (data.status === 'failed') {
              this.stopExport(record.id, { error: true });
              return true;
            }
          },
          getStatus: () => ListService.getBatchTask(data.res.id),
          onFail: () => {
            this.stopExport(record.id, { error: true });
          },
          timeout: 10 * 1000 * 60,
          unit: 5 * 1000,
          mode: 'fixed'
        });
      } else {
        message.warning('没有明细数据可下载');
        this.updateDownloadStatus(record.id, { downloading: false });
      }
    });
  };

  render() {
    const { sendRecords, loading } = this.state;

    return (
      <Table
        size="small"
        rowKey="rowId"
        columns={this.columns}
        dataSource={sendRecords}
        pagination={sendRecords.length > 10 && {
          size: 'small'
        }}
      />
    );
  }
}
