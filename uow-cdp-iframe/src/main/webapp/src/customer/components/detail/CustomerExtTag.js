import React, { Component } from 'react';
import { Table, Spin, Layout } from '@convertlab/c-design';
import { MainMenu, TitleBar, urls, service } from '@convertlab/ui-common';
import moment from 'moment';

const TagService = service.user.tag;

export default class CustomerExtTag extends Component {
  constructor(props) {
    super(props);
    this.state = {
      valueTags: [],
      loading: true,
      selectedKey: 'all',
    };
  }

  componentDidMount() {
    const customerId = window.location.search.substr(1);
    TagService.getSingleCustomerTags(customerId).then((customerTags) => {
      const valueTags = [];
      const extTags = customerTags.filter((v) => v.category === 'external_tag');
      extTags.map((tag, index) => {
        if (tag.valueAble) {
          tag.values.map((value, i) => {
            valueTags.push({
              ...tag,
              value,
              key: `${index}_${i}`,
            });
          });
        } else {
          valueTags.push({
            ...tag,
            value: '-',
            key: index,
          });
        }
      });
      this.setState({
        valueTags,
        loading: false,
      });
    });
  }

  getColumns = () => {
    return [
      { title: '标签名称', dataIndex: 'tagName' },
      {
        title: '标签值',
        dataIndex: 'value',
        render: (txt, record) => {
          const { valueType } = record;
          if (valueType === 'Date') {
            return <span>{moment(Number(txt)).format('YYYY-MM-DD')}</span>;
          } else if (valueType === 'DateTime') {
            return <span>{moment(Number(txt)).format('YYYY-MM-DD HH:mm:ss')}</span>;
          }
          return <span>{txt || '未知'}</span>;
        },
      },
      {
        title: '分类',
        dataIndex: 'valueAble',
        key: 'valueAble',
        render: (txt) => <span>{txt ? '值标签' : '普通标签'}</span>,
      },
    ];
  };
  onSelectNode = (keys) => {
    this.setState({ selectedKey: keys[0] });
  };
  render() {
    const { valueTags, loading, selectedKey } = this.state;
    const data =
      selectedKey === 'all' ? valueTags : valueTags.filter((tag) => tag.dimension === selectedKey);
    return (
      <Layout>
        <Layout.Header>
          <MainMenu />

        </Layout.Header>

        {/* <TitleBar
          parentTitle={{ txt: `客户详情`, url: urls.customer }}
          title={{ txt: '查看更多标签' }}
        /> */}
        <Layout.Content>
          <Spin spinning={loading}>
            <Table columns={this.getColumns()} dataSource={data} />
          </Spin>
        </Layout.Content>
      </Layout>


    );
  }
}
