import { Alert, Col, message, Modal, Row, Table, Layout } from '@convertlab/c-design';
import { MainMenu, service, urls } from '@convertlab/ui-common';
import { Utils } from '@convertlab/uilib-ana';
import _ from 'lodash';
import React from 'react';
import DisplaySetting from './DisplaySetting';
import OrderFieldForm from './OrderFieldForm';
const UdoService = service.udo.list;
const MetaService = service.meta.meta;
const ReportService = service.report.report;
const { getDashCaseName } = Utils;
import './OrderSetting.less';

const LabelType = {
  String: '文本',
  Double: '数值',
  Integer: '数值',
  Date: '日期',
  DateTime: '时间',
  Relate: '关联对象',
  Long: '关联对象',
  Text: '关联对象',
};
const Type = {
  TEXT: 'String',
  DATE: 'Date',
  DATETIME: 'DateTime',
  DOUBLE: 'Double',
  RELATE: 'Relate',
  Long: 'Long',
  Text: 'Text',
};
const LimitCountMap = {
  [Type.TEXT]: 20,
  [Type.DOUBLE]: 10,
  [Type.DATE]: 10,
  [Type.DATETIME]: 10,
  // [Type.RELATE]: 2,
  [Type.Long]: 2,
  [Type.Text]: 2,
};
const ColumnKeyMap = {
  [Type.TEXT]: 'Attr',
  [Type.DOUBLE]: 'Num',
  [Type.DATE]: 'Date',
  [Type.DATETIME]: 'Date',
  [Type.RELATE]: 'RelateAttr',
  [Type.Long]: 'rn',
  [Type.Text]: 'rt',
};
const DialogType = {
  EDIT_HEAD_FIELD: 'head',
  EDIT_LINE_FIELD: 'line',
  HEAD_DISPLAY_SETTING: 'order',
  LINE_DISPLAY_SETTING: 'orderLine',
};
const DescMap = {
  [DialogType.EDIT_HEAD_FIELD]: '订单头',
  [DialogType.EDIT_LINE_FIELD]: '订单行',
};
//设置Column
const setColumn = (existsList, data, keyPrefix) => {
  const maxCount = LimitCountMap[data.type];
  // 如果是关联属性，取消column的前缀（ 订单头：d 和 订单行：l ）
  const key = ((data.type === 'Relate' || data.type === 'Text' || data.type === 'Long') ? '' : keyPrefix) + ColumnKeyMap[data.type];
  for (let i = 1; i <= maxCount; i++) {
    const column = key + i;
    if (!existsList.find((x) => x.column === column)) {
      data.column = column;
      break;
    }
  }
};
export default class OrderSetting extends React.Component {
  componentWillMount() {
    this.state = {
      showDialog: null,
      showSettingDialog: null,
      sysHeads: [],
      sysLines: [],
      cusHeads: [],
      cusLines: [],
      metaDeal: {},
      customerMeasuresList: [],
      relateList: []
    };
  }

  componentDidMount() {
    this.loadData();
    this.getAnaCustomMeasures();
    this.getUdoList()
  }
  // 获取udo列表
  getUdoList = () => {
    const getIdentity = MetaService.identity.getIdentity
    Promise.all([
      UdoService.getList({ withFields: true, withRelatedFields: true }),
      getIdentity(),
    ]).then(([udo, identity]) => {
      // udo列表+客户
      const relateList = [...[{ objId: 'customer', name: '客户', tblName: 'customer' }], ...udo.rows]
      this.setState({
        relateList
      })
    })
  }
  loadData = () => {
    MetaService.order.getDeal().then((res) => {
      const { order, orderLine } = res.rows;
      const sysHeads = [];
      const sysLines = [];
      const cusHeads = [];
      const cusLines = [];
      Object.values(order).map(function (x) {
        if (x.showInExcel) {
          if (x.isSystem) {
            sysHeads.push(x);
          } else {
            cusHeads.push(x);
          }
        }
      });
      Object.values(orderLine).map(function (x) {
        if (x.showInExcel) {
          if (x.isSystem) {
            sysLines.push(x);
          } else {
            cusLines.push(x);
          }
        }
      });

      this.setState({
        sysHeads: sysHeads,
        sysLines: sysLines,
        cusHeads: cusHeads,
        cusLines: cusLines,
        metaDeal: res.rows,
      });

      this.headLabelMap = {};
      this.headNameMap = {};
      cusHeads.map((x) => {
        this.headLabelMap[x.label] = x.label;
        this.headNameMap[x.name] = x.name;
      });

      this.lineLabelMap = {};
      this.lineNameMap = {};
      cusLines.map((x) => {
        this.lineLabelMap[x.label] = x.label;
        this.lineNameMap[x.name] = x.name;
      });
    });
  };
  getAnaCustomMeasures = () => {
    ReportService.getCustomMeasures().then((res) => {
      this.setState({
        customeMeasuresList: res.rows.filter((r) => r.subtype === 'deal' || 'deal_line'),
      });
    });
  };
  onSave = ({ type, action, data, checkLabel = false, checkName, callback }) => {
    const { cusHeads, cusLines } = this.state;

    const finalData = {
      head: cusHeads,
      line: cusLines,
    };

    let keyPrefix;
    if (type === DialogType.EDIT_HEAD_FIELD) {
      keyPrefix = 'd';
    } else {
      keyPrefix = 'l';
    }

    const existsData = finalData[type];
    const checkLabelMap = this[type + 'LabelMap'];
    const checkNameMap = this[type + 'NameMap'];

    const desc = DescMap[type];

    if (checkLabel && checkLabelMap[data.label]) {
      return message.warn(desc + '字段名称已经存在');
    }

    if (action === 'create' && checkName && checkNameMap[data.name]) {
      return message.warn(desc + '字段ID已经存在');
    }

    if (action === 'create') {
      setColumn(existsData, data, keyPrefix);
      existsData.push(data);
    } else {
      existsData.find((item) => {
        if (item.column === data.column) {
          setColumn(existsData, data, keyPrefix);
          item.label = data.label;
          item.name = data.name;
          item.meta = data.meta;
          item.column = data.column;
          item.objId = data.objId;
          item.type = data.type;
          item.tblName = data.tblName;

          return true;
        }
      });
    }

    this.closeDialog();
    this.setDeal(finalData.head, finalData.line, (data) => {
      callback && callback(data);
      message.success(`${action === 'create' ? '新增' : '修改'}${desc}字段成功`);
    });
  };

  onDelete = (row, type) => {
    const { label } = row;
    const { cusHeads, cusLines, customeMeasuresList } = this.state;
    const data = {
      head: cusHeads,
      line: cusLines,
    };

    const desc = DescMap[type];

    data[type] = data[type].filter((x) => x.label !== label);
    const anaMeasure = [];
    if (row.type === 'Double') {
      const name = getDashCaseName(row.column);
      customeMeasuresList.map((item) => {
        const measures = JSON.parse(item.measures);
        measures.map((m) => {
          if (m.name === name) {
            anaMeasure.push(item);
          }
        });
      });
    }
    if (anaMeasure.length > 0) {
      Modal.confirm({
        title: '删除字段',
        content:
          '检测到分析自定义指标中存在该字段，删除该字段会同时删除对应的自定义指标，确定是否删除。删除后无法恢复',
        onOk: () => {
          const promise = [];
          anaMeasure.map((item) => {
            promise.push(ReportService.delCustomMeasures(item.id));
          });
          Promise.all(promise).then((res) =>
            this.setDeal(data.head, data.line, () => {
              message.success(`删除${desc}字段成功`);
            })
          );
        },
      });
    } else {
      this.setDeal(data.head, data.line, () => {
        message.success(`删除${desc}字段成功`);
      });
    }
  };

  onUpdate = (record, type) => {
    this.setState({
      showDialog: {
        type: type,
        action: 'update',
        record: record,
        countMap: {},
      },
    });
  };

  onCreate = (type) => {
    const { cusLines, cusHeads } = this.state;
    let existsData = type === DialogType.EDIT_HEAD_FIELD ? cusHeads : cusLines;
    existsData = existsData.filter((x) => !x.isSystem);
    let textCount = 0;
    let dateCount = 0;
    let doubleCount = 0;
    let relateCount = 0;
    existsData.map((x) => {
      if (x.type === Type.TEXT) {
        textCount++;
      } else if (x.type === Type.DOUBLE) {
        doubleCount++;
      } else if (x.type === Type.DATE || x.type === Type.DATETIME) {
        dateCount++;
      } else if (x.type === Type.RELATE || x.type === 'Text' || x.type === 'Long') {
        relateCount++;
      }
    });
    const countMap = { textCount, dateCount, doubleCount, relateCount };
    this.setState({
      showDialog: {
        type: type,
        action: 'create',
        record: {},
        countMap: countMap,
      },
    });
  };

  setDeal = (cusHeads, cusLines, callback) => {
    const orderMap = {};
    cusHeads.forEach((x) => {
      orderMap[x.label] = x;
    });
    const orderLineMap = {};
    cusLines.forEach((x) => {
      orderLineMap[x.label] = x;
    });
    this.closeDialog();
    const data = { ...this.state.metaDeal, order: orderMap, orderLine: orderLineMap };
    MetaService.order.setDeal(data).done((result) => {
      setTimeout(() => {
        this.loadData();
      }, 1000);
      callback(result);
    });
  };

  renderDialog = (dialog) => {
    return (
      <OrderFieldForm
        onCancel={this.closeDialog}
        onOk={this.onSave}
        dialogType={dialog.type}
        dialogAction={dialog.action}
        countMap={dialog.countMap}
        record={dialog.record}
        relateList={this.state.relateList}
        isShow={this.props.isShow}
      />
    );
  };
  onDisplaySetting = (type) => {
    this.setState({
      showSettingDialog: {
        type: type,
      },
    });
  };
  renderSettingDialog = (dialog) => {
    const { cusHeads, cusLines, metaDeal, sysHeads, sysLines } = this.state;
    const heads = _.concat(
      _.sortBy(cusHeads, (o) => {
        return -1 * new Date(o.currentTime).getTime();
      }),
      sysHeads
    );
    const lines = _.concat(
      _.sortBy(cusLines, (o) => {
        return -1 * new Date(o.currentTime).getTime();
      }),
      sysLines
    );
    return (
      <DisplaySetting
        dialogType={dialog.type}
        onCancel={this.closeDialog}
        data={dialog.type === 'order' ? heads.filter((c) => c.column !== 'amountPaid') : lines}
        metaDeal={metaDeal}
      />
    );
  };

  closeDialog = () => this.setState({ showDialog: null, showSettingDialog: null });

  getColumns = (type) => {
    const columns = [
      {
        title: '字段名称',
        dataIndex: 'label',
      },
      {
        title: '字段ID',
        dataIndex: 'name',
      },
      {
        title: '类型',
        dataIndex: 'type',
        render: (val) => {
          return LabelType[val];
        },
      },
    ];
    const { editable } = this.props;

    if (editable) {
      return columns.concat({
        title: '操作',
        render: (val, row) => {
          if (row.isSystem) {
            return '--';
          } else {
            return (
              <Table.TableButton
                buttons={[
                  {
                    text: '编辑',
                    icon: 'edit',
                    onClick: () => this.onUpdate(row, type),
                  },
                  {
                    text: '删除',
                    danger: true,
                    icon: 'delete',
                    popUp: {
                      title: `确定删除${type}字段？`,
                      onConfirm: () => this.onDelete(row, type),
                    },
                  },
                ]}
              />
            );
          }
        },
      });
    } else {
      return columns;
    }
  };

  render() {
    const { editable } = this.props;
    const {
      showDialog,
      showSettingDialog,
      sysHeads,
      sysLines,
      cusHeads,
      cusLines,
      metaDeal,
    } = this.state;
    const heads = _.concat(
      _.sortBy(cusHeads, (o) => {
        return -1 * new Date(o.currentTime).getTime();
      }),
      sysHeads
    );
    const lines = _.concat(
      _.sortBy(cusLines, (o) => {
        return -1 * new Date(o.currentTime).getTime();
      }),
      sysLines
    );

    return (
      <Layout>
        <Layout.Header>
          {' '}
          <MainMenu />
        </Layout.Header>
        <Layout>
          <Layout.Content>
            <Alert
              showIcon
              type="info"
              style={{ marginBottom: '15px' }}
              message={
                <>
                  {`DM Hub支持接入多个渠道的客户订单，系统预设了一些订单字段信息，为了支持更多商城的订单信息收集，DM Hub也支持了用户自定义订单的字段信息。`}
                  <a
                    href={`${urls.help}?helpPath=/hc/kb/article/1162800`}
                    target="_blank"
                    className="cl-help"
                  >
                    如何设置
                  </a>
                </>
              }
            />
            <Row type="flex" gutter={16}>
              <Col span={12}>
                <Table
                  title="订单头字段"
                  tableActions={[
                    editable && {
                      text: '显示设置',
                      icon: 'setting',
                      disabled: !metaDeal.show,
                      onClick: this.onDisplaySetting.bind(this, DialogType.HEAD_DISPLAY_SETTING),
                    },
                    editable && {
                      text: '新建',
                      icon: 'plus-circle',
                      onClick: this.onCreate.bind(this, DialogType.EDIT_HEAD_FIELD),
                    },
                  ]}
                  rowKey="label"
                  dataSource={heads}
                  columns={this.getColumns(DialogType.EDIT_HEAD_FIELD)}
                  pagination={{ pageSize: 10 }}
                />
              </Col>
              <Col span={12}>
                <Table
                  title="订单行字段"
                  tableActions={[
                    editable && {
                      text: '显示设置',
                      icon: 'setting',
                      disabled: !metaDeal.show,
                      onClick: this.onDisplaySetting.bind(this, DialogType.LINE_DISPLAY_SETTING),
                    },
                    editable && {
                      text: '新建',
                      icon: 'plus-circle',
                      onClick: this.onCreate.bind(this, DialogType.EDIT_LINE_FIELD),
                    },
                  ]}
                  rowKey="label"
                  dataSource={lines}
                  columns={this.getColumns(DialogType.EDIT_LINE_FIELD)}
                  pagination={{ pageSize: 10 }}
                />
              </Col>
            </Row>
          </Layout.Content>
        </Layout>
        {showDialog && this.renderDialog(showDialog)}
        {showSettingDialog && this.renderSettingDialog(showSettingDialog)}
      </Layout>
    );
  }
}
