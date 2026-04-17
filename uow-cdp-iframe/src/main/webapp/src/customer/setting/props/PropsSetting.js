import { Card, Layout, Typography } from '@convertlab/c-design';
import { MainMenu, service } from '@convertlab/ui-common';
import React, { Component } from 'react';
import CustomerInfo from '../../components/detail/CustomerInfo';
import DragSortingTable from './DragSortingTable';
const MetaService = service.meta.meta;
var UdoService = require('@convertlab/ui-common').service.udo.list;
const { Paragraph } = Typography;
const FakeCustomer = {
  displayName: '程心',
  email: 'sample@convertlab.com',
  mobile: '13612345678',
  emailVerified: true,
  mobileVerified: true,
  gender: 2,
  birthday: '1989-12-31',
  country: '中国',
};

export default class PropsSetting extends Component {
  constructor(props) {
    super(props);

    this.state = {
      metas: [],
      mores: [],
      originData: { metas: [], mores: [] },
      lookupOptions: [],
    };
  }

  componentDidMount() {
    this.fetchData();
    this.getUdo();
  }

  fetchData = async () => {
    const { isMember } = this.props;
    const data = await MetaService.customer.get();
    const metas = [];
    const mores = [];

    data.props.filter((m) => {
      if ((isMember || !m.inLoyalty) && m.inDetailView && m.name !== 'displayName') {
        if (m.regular) {
          metas.push(m);
        } else {
          mores.push(m);
        }
        return true;
      }
    });

    const originData = {
      metas: metas.sort((a, b) => a.order - b.order),
      mores: mores.sort((a, b) => a.order - b.order),
    };

    const newState = this.getFilteredData(this.state.query, originData);

    this.setState({
      ...newState,
      originData,
      loading: false,
    });
  };

  getUdo = () => {
    UdoService.getList({ withFields: true, withRelatedFields: true }).then((res) => {
      const options = res.rows.map((l) => {
        l.fields = l.fields || [];
        l.relatedFields = l.relatedFields || [];
        l.disabled = l.fields.find((f) => f.type === 'BelongRef') || l.relatedFields.length === 5;
        return l;
      });
      this.setState({ lookupOptions: options });
    });
  };

  getFilteredData = (query, originData) => {
    if (query) {
      try {
        const reg = new RegExp(query);
        return {
          metas: originData.metas.filter((n) => n.label.match(reg) || n.name.match(reg)),
          mores: originData.mores.filter((n) => n.label.match(reg) || n.name.match(reg)),
        };
      } catch (e) {
        return {
          metas: originData.metas.filter(
            (n) => n.label.indexOf(query) > -1 || n.name.indexOf(query) > -1
          ),
          mores: originData.mores.filter(
            (n) => n.label.indexOf(query) > -1 || n.name.indexOf(query) > -1
          ),
        };
      }
    } else {
      return {
        metas: originData.metas,
        mores: originData.mores,
      };
    }
  };

  onSearch = (query) => {
    const newState = this.getFilteredData(query, this.state.originData);
    newState.query = query;
    this.setState(newState);
  };

  render() {
    const { editable, udoEnable } = this.props;
    const { mores, metas, originData, loading, lookupOptions } = this.state;

    return (
      <Layout>
        <Layout.Header>
          <MainMenu />
        </Layout.Header>
        <Layout>
          <Layout.Sider width="380px" slideable={false} collapsible={false}>
            <CustomerInfo
              allMetas={originData.metas
                .concat(originData.mores)
                .map((meta) => ({ ...meta, value: FakeCustomer[meta.name] }))}
              customer={FakeCustomer}
              propsOnly
            />
          </Layout.Sider>
          <Layout.Content>
            <Paragraph>
              <Card>
                <div className="cl-subtitle">
                  客户属性主要是利用一些字段来完善客户名片信息，你可以根据企业实际营销场景添加新的属性。
                  支持的属性字段类型主要有文本类型、数字类型和日期类型，系统提供的默认属性不允许修改。
                </div>
                <div className="cl-subtitle">
                  如左图所示，常用的属性将直接展示，而未被设为常用的属性将被折叠到『显示更多属性』中，需要通过展开的方式查看。（部分属性如姓名、手机号、客户阶段将直接显示在显著位置）
                </div>
              </Card>
            </Paragraph>
            <DragSortingTable
              loading={loading}
              metas={metas}
              mores={mores}
              loadData={this.fetchData}
              updateMeta={this.updateMeta}
              editable={editable}
              udoEnable={udoEnable}
              onSearch={this.onSearch}
              lookupOptions={lookupOptions}
            />
          </Layout.Content>
        </Layout>
      </Layout>
    );
  }
}
