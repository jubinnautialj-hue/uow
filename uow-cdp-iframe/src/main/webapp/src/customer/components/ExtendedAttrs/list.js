import React, { Component } from 'react';
import { message, Table, Layout } from '@convertlab/c-design';
import moment from 'moment';
const MetaService = require('@convertlab/ui-common').service.meta.meta;
var CustomerService = require('@convertlab/ui-common').service.user.customer;

const DataType = {
  string: '文字',
  double: '数值',
  date: '日期',
  dateTime: '日期和时间',
};
export default class ExtendedAttrs extends Component {
  componentWillMount() {
    this.state = {
      id: 0,
      displayName: '客户',
      rows: [],
      query: '',
      loading: false,
    };
  }
  componentDidMount() {
    const { params } = this.props;
    if (params.id) {
      this.setState({ loading: true });
      Promise.all([
        CustomerService.get(params.id),
        MetaService.extendedAttrs.list(1, 2000, false),
        MetaService.extendedAttrs.getCustomerExtendedAttr(params.id),
      ]).then(([customerInfoResult, extendedAttrsResult, extendedAttrValsResult]) => {
        this.setState({ loading: false });

        if (customerInfoResult.error) {
          message.error('获取客户信息失败');
        }
        if (extendedAttrsResult.error) {
          message.error('获取客户信息失败');
        }
        if (extendedAttrValsResult.error) {
          message.error('获取客户信息失败');
        }
        if (
          !customerInfoResult.error &&
          !extendedAttrsResult.error &&
          !extendedAttrValsResult.error
        ) {
          const extendedAttrs = extendedAttrsResult.rows;

          const allVals = [];
          for (var key in extendedAttrValsResult) {
            allVals.push({ column: key, value: extendedAttrValsResult[key] });
          }
          console.log(allVals)
          console.log(extendedAttrs)
          allVals.map((v) => {
            let extendedAttr = extendedAttrs.find((a) => a.column == v.column);
            if (extendedAttr) {
              extendedAttr.value = v.value;
              extendedAttr.hasVal = true;
            }
          });

          this.setState({
            id: customerInfoResult.id,
            displayName: customerInfoResult.displayName || '佚名',
            extendedAttrs: extendedAttrs,
          });
        }
      });
    }
  }

  getColumns = () => {
    return [
      {
        title: '名称',
        dataIndex: 'name',
        key: 'name',
        width: '25%',
        render: (name, item) => {
          return name;
        },
      },
      {
        title: 'ID',
        dataIndex: 'externalId',
        key: 'externalId',
        width: '25%',
      },
      {
        title: '类型',
        dataIndex: 'dataType',
        key: 'dataType',
        width: '25%',
        render: (dataType) => {
          return <div style={{ minWidth: '100px' }}>{DataType[dataType]}</div>;
        },
      },
      {
        title: '属性值',
        dataIndex: 'value',
        key: 'value',
        width: '25%',
        render: (_, item) => {
          const { dataType, value } = item;
          let content = value;
          if (dataType === 'dateTime') {
            content = moment(value).format('YYYY-MM-DD HH:mm:ss');
          } else if (dataType === 'date') {
            content = moment(value).format('YYYY-MM-DD');
          }
          return <div style={{ minWidth: '100px' }}>{content}</div>;
        },
      },
    ];
  };

  onSearch = (query) => {
    this.setState({ query });
  };

  render() {
    const { displayName, loading, extendedAttrs = [], query } = this.state;
    const rows = [];
    const allShow = extendedAttrs
      .filter((attr) => attr.hasVal)
      .filter(
        (attr) => !query || attr.name.indexOf(query) > -1 || attr.externalId.indexOf(query) > -1
      );

    rows.push(...allShow);

    return (
      <Layout.Content>
        <Table
          title={`客户名称：${displayName}`}
          rowKey="id"
          loading={loading}
          dataSource={rows}
          columns={this.getColumns()}
          searchOptions={{
            placeholder: '搜索扩展属性名称或ID',
            onSearch: this.onSearch,
          }}
        />
      </Layout.Content>
    );
  }
}
