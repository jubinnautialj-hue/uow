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
    const { record } = this.props;
    this.state = {
      record,
      massSendList: [] // 群发记录
    };

  }

  componentDidMount() {
    const templateId = this.state.record.id;
    this.getMassSend(templateId);
  }

  componentWillReceiveProps(nextProps) {
    // if(nextProps.record !== this.state.record){
    //   this.setState({
    //     record:nextProps.record
    //   });
    // }
  }

  // 获取群发记录列表
  getMassSend = (templateId) => {
    MmsService.getMassSend(templateId).then(res => {
      this.setState({ massSendList: res });
    });
  };


  render() {
    const { massSendList } = this.state;
    this.columns = [
      {
        title: '发送对象', dataIndex: 'groupName', width: '25%',
        render: (_, record) => {
          // const { meta,listId } = record;
          // let groupName = JSON.parse(meta).groupName
          // return <a href={`/application/targetgroup/index.html#/view/${listId}`} target="_blank">{groupName}</a>
        }
      },
      {
        title: '发送时间', dataIndex: 'scheduledDate', width: '25%',
        render: (_, record) => {
          let sendTime;
          sendTime = record.sentDate;
          return (
            <Row gutter={8}>
              {sendTime ? moment(sendTime).format('YYYY-MM-DD HH:mm:ss') : ''}
            </Row>
          );
        },
      },
      {
        title: '发送人数', dataIndex: 'sentCount',
        render: (_, record) => {
          return <span>{record.sentCount}</span>
        }
      },
      {
        title: '发送成功数', dataIndex: 'deliveredCount',
        render: (_, record) => {
          return <span>{record.deliveredCount}</span>
        },
      },
      {
        title: '发送状态或操作',
        render: (value, record) => {
          // todo 等待xcc接口确认
          if(record.status === 'sending'){
            return (
              <span>正在发送</span>
            );
          }else if(record.status === 'ready'){
            return (
              <span>正在发送</span>
            );
          }else{
            return (
             <span>已发送</span>
            );
          }
        },
      }
    ];

    return (
      <Table
        size="small"
        rowKey="rowId"
        columns={this.columns}
        dataSource={massSendList}
        pagination={massSendList.length > 10 && {
          size: 'small'
        }}
      />
    );
  }
}
