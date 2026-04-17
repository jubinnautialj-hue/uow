/**
 * Created by huangling on 28/4/2018.
 */

import { service } from '@convertlab/ui-common';
import { Alert, Col, Empty, message, Pagination, Row, Spin } from 'antd';
import React, { Component } from 'react';
import './AddressList.less';
const ProductService = service.app.product;

const Record = (props) => {
  const { isDefault, name, phone, province, city, street, address } = props;
  const provinceAndcity = province !== city ? `${province} ${city}` : city;
  return (
    <div className={`address-block ${isDefault ? 'default' : ''}`}>
      <Row type="flex" gutter={16}>
        <Col>{name}</Col>
        <Col>{phone}</Col>
      </Row>
      <Row>{`${provinceAndcity || ''} ${street || ''} ${address || ''}`}</Row>
    </div>
  );
};

export default class AddressList extends Component {
  componentWillMount() {
    this.state = {
      records: [],
      page: 1,
      pageSize: 5,
      total: 0,
      loading: true,
    };
  }

  componentDidMount() {
    this.getData();
  }

  getData = (page = this.state.page) => {
    const { id } = this.props;
    const { pageSize } = this.state;
    ProductService.getAddress({ customerId: id, page: page, rows: pageSize }).then((result) => {
      if (result.error) {
        message.error('获取收获地址失败');
      } else {
        const records = [];
        result.rows.map((record) => {
          if (record.isDefault) {
            records.unshift(record);
          } else {
            records.push(record);
          }
        });

        this.setState({
          records,
          total: result.records,
          page,
          loading: false,
        });
      }
    });
  };

  render() {
    const { records, pageSize, total, page, loading } = this.state;

    return (
      <>
        <Alert
          showIcon
          type="info"
          message="DMHub不会自动整理订单中的收货地址，客户的收货地址信息需要对接获取"
        />
        <Spin spinning={loading}>
          {records.map((record, i) => (
            <Record {...record} key={i} />
          ))}
          {records.length === 0 && (
            <Empty image={Empty.PRESENTED_IMAGE_SIMPLE} description="暂无数据" />
          )}
        </Spin>
        {total > pageSize && (
          <Row type="flex" justify="end">
            <Pagination
              defaultPageSize={pageSize}
              total={total}
              current={page}
              onChange={this.getData}
            />
          </Row>
        )}
      </>
    );
  }
}
