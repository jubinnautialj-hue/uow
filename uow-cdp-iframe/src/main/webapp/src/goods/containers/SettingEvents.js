import React, { Component } from 'react';
import { Table, Card, Layout, message } from '@convertlab/c-design';

import { connectComponent } from '../store/reduxUtility';
import EventsEditor from '../components/EventsEditor';
import { urls } from '@convertlab/ui-common';
import './SettingEvents.less';

const TableButton = Table.TableButton;

var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

class SettingEvents extends Component {
  constructor(props) {
    super(props);

    this.state = {
      loading: false,
      confirmLoading: false,
      dialogVisible: false,
      dialogArgs: {
        eventName: '',
        event: '',
        props: [],
        forUpdate: false,
      },
      dataList: [],
      rightBtns: [],
    };
  }

  componentDidMount() {
    this.renderMainMenu();
    this.updateList();
  }

  componentWillUnmount() {
    this.props.setMainMenu({
      title: null,
      rightBtns: [],
    });
  }

  updateList = () => {
    const {
      goods: { events = [] },
      setGoodsEvents,
    } = this.props;
    if (events.length > 0) {
      let list = events.map((v) => v);
      this.setState({
        dataList: list.reverse(),
      });
      return false;
    }

    this.setState({ loading: true });
    GoodsService.getGoodsMetas('event')
      .then((res) => {
        if (!res.error) {
          setGoodsEvents(res.rows.map((v) => v));
          this.setState({
            dataList: res.rows.reverse(),
          });
        }
        this.setState({ loading: false });
      })
      .catch((err) => {
        this.setState({ loading: false });
      });
  };

  renderMainMenu = () => {
    const { setMainMenu } = this.props;
    let title = `${GOODS_DISPLAY.name}事件设置`;
    let rightBtns = [];
    rightBtns.push({
      text: '新建',
      icon: 'plus-circle-o',
      disabled: false,
      onClick: () => {
        this.setState({
          dialogVisible: true,
          dialogArgs: {
            eventName: '',
            event: '',
            props: [],
            forUpdate: false,
          },
        });
      },
    });

    this.setState({
      rightBtns,
    });

    setMainMenu({
      title,
    });
  };

  getColumns = () => {
    const columns = [
      {
        title: '事件名称',
        dataIndex: 'label',
      },
      {
        title: '事件属性',
        className: 'w60p',
        dataIndex: 'props',
        key: 'props',
        render: (props, record) => {
          if (['refund_order', 'cancel_order', 'make_order'].indexOf(record.name) > -1) {
            return '--';
          }
          props = props || [];
          return props
            .filter((p) => p.isAttr)
            .map((p) => p.label)
            .join('、');
        },
      },
      {
        title: '事件ID',
        dataIndex: 'name',
      },
      {
        title: '操作',
        render: (record) => {
          const buttons = [
            {
              text: '编辑',
              icon: 'edit',
              disabled: record.isSystemMeta,
              onClick: () => this.showEdit(record),
            },
            {
              icon: 'delete',
              text: '删除',
              danger: true,
              disabled: record.isSystemMeta,
              popUp: {
                title: '确定删除该事件吗?',
                onConfirm: () => this.onDelete(record),
              },
            },
          ];
          return <TableButton buttons={buttons} />;
        },
      },
    ];
    return columns;
  };

  showEdit = (item) => {
    this.setState({
      dialogVisible: true,
      dialogArgs: {
        eventName: item.label,
        event: item.name,
        props: item.props,
        forUpdate: true,
      },
    });
  };

  onDelete = (record) => {
    this.setState({
      loading: true,
    });
    GoodsService.delGoodsMetas('event', record).then((res) => {
      this.setState({
        loading: false,
      });
      if (res.error) {
        message.error('操作失败');
        return;
      }

      let { dataList } = this.state;
      dataList = dataList.filter((item) => item !== record);

      const list = dataList.map((v) => v).reverse();
      this.props.setGoodsEvents(list);
      this.setState({ dataList });

      message.success('操作成功');
    });
  };

  onSaveEvents = (data) => {
    let params = {
      summary: '',
      engaged: true,
      score: 0,
      stage: 'None',
      showInFilter: true,
      showInFlow: true,
      isManual: true,
      name: data.eventId,
      label: data.eventName,
      showInTimeline: true,
      props: [],
    };
    if (data.props) {
      params.props = data.props.map((item) => {
        return {
          column: item.column,
          name: item.name,
          label: item.label,
          isAttr: true,
          type: item.type,
          showInTimeline: true,
          showInFilter: true,
          showInFlow: item.type !== 'Date' && item.type !== 'DateTime',
        };
      });
    }
    // console.log(item);
    this.setState({
      confirmLoading: true,
    });

    GoodsService.setGoodsMetas('event', params)
      .then((res) => {
        if (!res.error) {
          let list = res.rows.map((v) => v);
          this.props.setGoodsEvents(list);
          this.setState({
            dataList: res.rows.reverse(),
            dialogVisible: false,
          });
          message.success('保存成功');
        } else {
          message.error('保存失败');
        }
        this.setState({
          confirmLoading: false,
        });
      })
      .catch((err) => {
        message.error('保存失败');
        this.setState({
          confirmLoading: false,
        });
      });
  };

  render() {
    const {
      loading,
      confirmLoading,
      dialogVisible,
      dialogArgs = {},
      dataList,
      rightBtns,
    } = this.state;
    return (
      <Layout.Content>
        {dialogVisible && (
          <EventsEditor
            onClose={() => {
              this.setState({
                dialogVisible: false,
              });
            }}
            confirmLoading={confirmLoading}
            onConfirm={this.onSaveEvents}
            events={dataList}
            {...dialogArgs}
          />
        )}
        <Card className="mb20">
          <p>
            在用商品事件是描述客户正在用使用的这款商品发生的一些事件，
            以汽车为例，事件有：汽车保养、汽车维修、行驶里程达5000/10000公里等等。（点击查看
            <a href={`${urls.help}?helpPath=/hc/kb/article/1285393`} target="_blank">
              详细说明
            </a>
            ）
          </p>
        </Card>
        <Table
          title={`${GOODS_DISPLAY.name}事件列表`}
          rowKey="id"
          loading={loading}
          columns={this.getColumns()}
          dataSource={dataList}
          tableActions={rightBtns}
        />
      </Layout.Content>
    );
  }
}

export default connectComponent({
  component: SettingEvents,
  stateProps: ['goods'],
  actionProps: ['setMainMenu', 'setGoodsEvents'],
});
