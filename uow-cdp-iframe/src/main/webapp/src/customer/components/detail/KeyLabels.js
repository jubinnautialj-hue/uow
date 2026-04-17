import { Button, Col, Dropdown, Icon, Menu, Row, Spin, Empty } from '@convertlab/c-design';
import { customer } from '@convertlab/ui-common';
import React, { Component } from 'react';
import './KeyLabels.less';
var StatisticCard = require('@convertlab/ui-common').StatisticCard;

const Dict = customer.setting.dict;

export default class KeyLabels extends Component {
  goCustomerStage = () => {
    window.open('/application/implementation_guide/stage.html', '_blank');
  };

  goCustomerStat = () => {
    window.open('/application/setting/statcustomer.html', '_blank');
  };

  render() {
    const { statistics, updateCustomer, writePermission, customer, stages, loading } = this.props;

    const stage = Dict.getLabel(stages, customer.stage) || '未知';

    return (
      <Row
        data-step="3"
        data-position="bottom"
        className="key-labels"
        data-intro="通过对客户行为的捕捉和观察，可以自动或手动将客户划分到不同阶段，并对活跃度进行打分"
        type="flex"
      >
        <Col style={{ width: 280, marginRight: 20 }}>
          <StatisticCard
            icon="cl:kehujieduan"
            title="客户阶段"
            className="customer-statistic-stage"
            value={
              writePermission ? (
                <Dropdown
                  overlay={
                    <Menu onClick={(key) => updateCustomer({ stage: key.key })}>
                      {stages.map(({ value, label }) => (
                        <Menu.Item key={value}>{label}</Menu.Item>
                      ))}
                    </Menu>
                  }
                  trigger={['click']}
                >
                  <div style={{ fontSize: 16 }}>
                    <span
                      style={{
                        cursor: 'pointer',
                        maxWidth: 120,
                        display: 'inline-block',
                        verticalAlign: 'middle',
                      }}
                      className="ellipsis"
                      title={stage}
                    >
                      {stage}
                    </span>
                    &nbsp;
                    <Icon type="down" />
                  </div>
                </Dropdown>
              ) : (
                stage
              )
            }
            color="#f16b6f"
          >
            <Button
              onClick={this.goCustomerStage}
              icon="setting"
              type="link"
              className="editable"
            />
          </StatisticCard>
        </Col>
        <Col style={{ flex: 1 }}>
          <Spin spinning={loading}>
            <StatisticCard
              icon="cl:jiangbei"
              color="#75ccf0"
              contents={statistics.map(({ name: title, value = '- -' }) => ({ title, value }))}
              spanPerContent={4}
            >
              <Button
                onClick={this.goCustomerStat}
                icon="setting"
                type="link"
                className="editable"
              />
            </StatisticCard>
          </Spin>
        </Col>
      </Row>
    );
  }
}
