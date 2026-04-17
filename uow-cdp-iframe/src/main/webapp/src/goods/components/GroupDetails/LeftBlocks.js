import React, { Component } from 'react';
import { Row, Card, Icon, Button, Form } from '@convertlab/c-design';
import { Filter } from '@convertlab/uilib';
import CheckingIcon from '../CheckingIcon';

const FilterShowBoard = Filter.FilterShowBoard;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const TIMEFORMAT = 'YYYY-MM-DD HH:mm:ss';

export class GroupDetail extends Component {
  componentWillMount() {
    const { data = {} } = this.props;
    this.state = {
      lastUpdated: data.lastUpdated,
      total: data.total,
    };
  }

  componentWillReceiveProps(nextProps) {
    const { data = {} } = nextProps;
    this.setState({
      lastUpdated: data.lastUpdated,
      total: data.total,
    });
  }

  render() {
    const { data = {}, showUpdateGroup, updateData, groupId, rights } = this.props;
    const { lastUpdated, total } = this.state;
    const formLayout = {
      labelCol: { span: 8 },
      wrapperCol: { span: 16 },
    };
    return (
      <Card title="群组详情" className="cl-section-card">
        <Form
          {...formLayout}
          className={`cl-form-readonly cl-form-property-list`}
          layout="horizontal"
        >
          <Form.Item label="群组名称">
            <div className="f-toe">
              {data.name}
              {/* segmentId存在则为cdp群组，cdp群组不能修改群组名称 */}
              {rights('goods.group.write') && data.isStatic && !data.segmentId && (
                <Button
                  type="link"
                  icon="edit"
                  tooltip="修改群组名称"
                  onClick={() => showUpdateGroup(data.name)}
                />
              )}
            </div>
          </Form.Item>
          <Form.Item label="类型">
            {(() => {
              return data.isStatic ? '静态群组' : '智能群组';
            })()}
          </Form.Item>
          <Form.Item label="Vehicle数">
            {data.isStatic || data.segmentId ? (
              total || 0
            ) : (
              <CheckingIcon
                status={data.segmentStatus || data.status}
                ref={(node) => (this.checkingIcon = node)}
                total={total}
                render={(btn, total, data, iconButtonArgs) => (
                  <Row>
                    <span className="font-size16">{total}&nbsp;</span>
                    <Button type="link" tooltip={iconButtonArgs.text} {...iconButtonArgs}>
                      {iconButtonArgs.text}
                    </Button>
                  </Row>
                )}
                id={groupId}
                onFinish={(total, data) => {
                  this.setState({ total, lastUpdated: data.lastUpdated });
                  updateData && updateData(data);
                }}
              />
            )}
          </Form.Item>
          <Form.Item label="最后更新时间">
            {lastUpdated && moment(lastUpdated).format(TIMEFORMAT)}
          </Form.Item>
          <Form.Item label="创建日期">
            {data.dateCreated && moment(data.dateCreated).format(TIMEFORMAT)}
          </Form.Item>
        </Form>
      </Card>
    );
  }
}

export class GroupCondition extends Component {
  render() {
    const { filters, conditions = [] } = this.props;

    return (
      <Card title="群组条件" className="cl-section-card">
        <Form
          wrapperCol={{ span: 24 }}
          labelCol={{ span: 24 }}
          className={`cl-form-readonly cl-form-property-list`}
          layout="horizontal"
        >
          <Form.Item label={`${GOODS_DISPLAY.name}筛选条件`}>
            <div style={{ textAlign: 'left' }}>
              <FilterShowBoard filters={filters} />
            </div>
          </Form.Item>
          <Form.Item label={`关联客户筛选条件`}>
            <div style={{ textAlign: 'center' }}>
              {conditions.length < 1 && '无筛选条件'}
              {conditions.length > 0 &&
                conditions.map((cdt) => {
                  let des = cdt.description || {};
                  return (
                    <div>
                      {des.property} {des.value}
                    </div>
                  );
                })}
            </div>
          </Form.Item>
        </Form>
      </Card>
    );
  }
}
