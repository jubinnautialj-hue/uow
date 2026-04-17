import React, { Component } from 'react';
import {
  Radio,
  Popover,
  Icon,
  InputNumber,
  Row,
  Col,
  Tooltip,
  Checkbox,
  Form,
  Divider,
  Card,
} from '@convertlab/c-design';
import { DateSelection } from '@convertlab/uilib';
import './ModelBrand.less';

const { getDateFromInterval, getDateInterval } = DateSelection;
const Query = location.hash.split('query=')[1];

export default class Brand extends Component {
  componentWillMount() {
    const { type, categoryName } = this.props;
    let targetName;
    if (type === 'model_brand_name') {
      targetName = '品牌';
    } else if (type === 'model_category') {
      targetName = '品类';
    } else {
      targetName = categoryName;
    }
    this.state = {
      model: 1,
      date: 300,
      prefer_most: 1,
      buy_count: 4,
      r_interval: 60,
      r_range: [30, 60, 120, 180],
      showAddition: false,
      targetName,
      ...this.getState(),
    };
  }

  componentWillReceiveProps(nextProps, nextContext) {
    if (nextProps.type !== this.props.type) {
      this.setState({ targetName: nextProps.categoryName });
    }
  }

  getState = () => {
    if (!Query) {
      return;
    }
    const query = JSON.parse(decodeURI(Query));
    if (query && query.definition) {
      const {
        definition: {
          model,
          date_interval,
          prefer_most,
          buy_count,
          r_interval,
          category_count,
          start_count,
          weight = {},
          r_range,
          max_limit,
        },
      } = query;
      const date = getDateFromInterval(date_interval).dateFrom.split('-')[0];
      return {
        date,
        model,
        prefer_most,
        buy_count,
        checked_r_interval: r_interval !== undefined,
        r_interval,
        checked_category_count: category_count !== undefined,
        category_count,
        checked_start_count: start_count !== undefined,
        start_count,
        max_limit,
        ...weight,
        r_range: r_range || [30, 60, 120, 180],
      };
    }
  };

  onSwitch = (type) => {
    const model = type === 'model1' ? 1 : 2;
    this.setState({ model });
  };
  onConfirm = () => {
    const { type } = this.props;
    const {
      model,
      date,
      prefer_most,
      buy_count,
      checked_r_interval,
      r_interval,
      checked_category_count,
      category_count,
      checked_start_count,
      start_count,
      time,
      amount,
      r_range,
      max_limit,
    } = this.state;
    const date_interval = getDateInterval({ dateFrom: `${date}-day`, dateTo: '0-day' });
    let definition = {
      version: 1,
      category: type,
      date_interval,
      model,
    };
    let valuesArr = [];
    if (model === 1) {
      valuesArr = [
        date,
        prefer_most,
        prefer_most ? 0 : buy_count,
        checked_r_interval ? r_interval : 0,
        checked_category_count ? category_count : 0,
      ];
      definition = {
        ...definition,
        prefer_most,
        buy_count: prefer_most ? undefined : buy_count,
        r_interval: checked_r_interval ? r_interval : undefined,
        category_count: checked_category_count ? category_count : undefined,
      };
    } else if (model === 2) {
      valuesArr = [
        date,
        checked_start_count ? start_count : 0,
        time,
        buy_count,
        amount,
        ...r_range,
        max_limit,
      ];
      definition = {
        ...definition,
        start_count: checked_start_count ? start_count : undefined,
        weight: {
          time,
          buy_count,
          amount,
        },
        r_range,
        max_limit,
      };
    }
    const err = valuesArr.includes(null) || valuesArr.includes(undefined);
    if (err) return false;
    return definition;
  };
  updateState = (valueName, value) => this.setState({ [valueName]: value });
  onRangeChange = (e, index) => {
    const { r_range } = this.state;
    r_range[index] = e;
    this.setState({ r_range });
  };

  render() {
    const { type } = this.props;
    const {
      showAddition,
      targetName,
      model,
      date,
      prefer_most,
      buy_count,
      checked_r_interval,
      r_interval,
      checked_category_count,
      category_count,
      max_limit,
      r_range = [],
      time,
      amount,
      checked_start_count,
      start_count,
    } = this.state;
    const percent = amount + buy_count + time === 100;
    const content = (
      <Form
        layout="horizontal"
        labelAlign="left"
        className="ant-form-middle"
        labelCol={{ span: 4 }}
        wrapperCol={{ span: 12 }}
      >
        <Form.Item label="R值（时间衰减）">
          最后一次购买该品类的时间距离今天的天数。
          R值越小代表客户近期对该品类关注度高，为活跃状态，给予高分值。
        </Form.Item>
        {r_range.map((r, index) => {
          const min = r_range[index - 1] || 0;
          const score = (1 - 0.2 * index).toFixed(index ? 1 : 0);
          return (
            <Form.Item
              label={'R值位于区间  ' + min + '天 ~'}
              className="cl-form-item-first-line-input"
            >
              <InputNumber min={min + 1} value={r} onChange={(e) => this.onRangeChange(e, index)} />
              <span>天为{score}分</span>
            </Form.Item>
          );
        })}
      </Form>
    );
    return (
      <Row>
        <Form.Item label="选择偏好模型" wrapperCol={{ span: 18 }}>
          <Row gutter={[20, 20]}>
            <Col span={12}>
              <Card
                selected={model === 1}
                onClick={() => this.onSwitch('model1')}
                title="偏好模型一"
                style={{ cursor: 'pointer' }}
                className="cl-card-hoverable"
              >
                指定时间内，根据客户购买次数最多的【{targetName}
                】或根据购买次数设定临界值，为客户打上【{targetName}】偏好标签。
              </Card>
            </Col>
            <Col span={12}>
              <Card
                className="cl-card-hoverable"
                style={{ cursor: 'pointer' }}
                selected={model === 2}
                onClick={() => this.onSwitch('model2')}
                title="偏好模型二"
              >
                根据每个客户指定时间段内的购买数量，金额，购买的时间远近综合计算，生成客户的【
                {targetName}】偏好模型。
              </Card>
            </Col>
          </Row>
        </Form.Item>
        {model === 1 && (
          <>
            <Divider />
            <Form.Item
              label="计算窗口期"
              wrapperCol={{ span: 18 }}
              className="cl-form-item-first-line-input"
            >
              <Col span={18}>
                过去
                <InputNumber value={date} min={1} onChange={(e) => this.updateState('date', e)} />天
                <span>(标签计算的数据为选择窗口期内的订单数据)</span>
              </Col>
            </Form.Item>
            <Form.Item label="计算规则选择" wrapperCol={{ span: 18 }}>
              <Col span={18}>
                <Radio.Group
                  onChange={(e) => this.updateState('prefer_most', e.target.value)}
                  value={prefer_most}
                >
                  <div>
                    <Radio value={1}>客户购买次数最多{targetName}将作为偏好标签打到客户身上</Radio>
                  </div>
                  <div>
                    <Radio value={0}>
                      &nbsp;客户购买次数 &gt;
                      <InputNumber
                        min={1}
                        value={buy_count}
                        onChange={(e) => this.updateState('buy_count', e)}
                      />
                      次的{targetName}将被标记为偏好标签
                    </Radio>
                  </div>
                </Radio.Group>
              </Col>
            </Form.Item>
            <Form.Item
              label={
                <div>
                  <span>附加条件选择</span>
                  <Icon
                    style={{ margin: '0 5px' }}
                    type={showAddition ? 'up-circle' : 'down-circle'}
                    onClick={() => this.setState({ showAddition: !this.state.showAddition })}
                  />
                </div>
              }
              className="cl-form-item-first-line-input"
              wrapperCol={{ span: 18 }}
            >
              {showAddition && (
                <Col span={18}>
                  <div>
                    <Checkbox
                      checked={checked_r_interval}
                      onChange={(e) => this.updateState('checked_r_interval', e.target.checked)}
                    />
                    且在最近
                    <InputNumber
                      min={1}
                      value={r_interval}
                      disabled={!checked_r_interval}
                      onChange={(e) => this.updateState('r_interval', e)}
                    />
                    天以内有购买的{targetName}才可以被标记为偏好标签
                  </div>
                  <div>
                    <Checkbox
                      checked={checked_category_count}
                      onChange={(e) => this.updateState('checked_category_count', e.target.checked)}
                    />
                    且购买{targetName}种类 &gt;
                    <InputNumber
                      min={1}
                      value={category_count}
                      disabled={!checked_category_count}
                      onChange={(e) => this.updateState('category_count', e)}
                    />
                    种的客户才可以被打上偏好标签
                  </div>
                </Col>
              )}
            </Form.Item>
          </>
        )}
        {model === 2 && (
          <>
            <Divider />
            <Form.Item
              label="STEP01 权重设置"
              wrapperCol={{ span: 20 }}
              className="cl-form-item-first-line-input"
            >
              <Col span={18}>
                <Row>
                  <Col span={3} style={{ lineHeight: '44px', width: 'auto' }}>
                    {' '}
                    计算窗口期：
                  </Col>
                  <Col span={20}>
                    <div>
                      过去
                      <InputNumber
                        value={date}
                        min={1}
                        onChange={(e) => this.updateState('date', e)}
                      />
                      天<span>(标签计算的数据为选择窗口期内的订单数据)</span>
                    </div>
                    <div>
                      <Checkbox
                        checked={checked_start_count}
                        onChange={(e) => this.updateState('checked_start_count', e.target.checked)}
                      />
                      窗口期内购买{targetName}种类数大于
                      <InputNumber
                        min={1}
                        value={start_count}
                        disabled={!checked_start_count}
                        onChange={(e) => this.updateState('start_count', e)}
                      />
                      才进行偏好标签的计算
                    </div>
                  </Col>
                </Row>
                <Row className="pd-top-10">
                  请设置偏好的因子权重及时间衰减参数：
                  <Tooltip
                    placement="bottomRight"
                    title="系统会根据权重公式计算客户购买每个品类的分值，权重值高的指标对偏好标签的计算影响大，若某项指标不想参与偏好的计算，可将其权重设置为0."
                  >
                    <Icon type="question-circle" />
                  </Tooltip>
                </Row>
                <Row className="pd-top-10">
                  <Popover content={content} trigger="hover">
                    <a>时间衰减</a>
                  </Popover>{' '}
                  *
                  <InputNumber min={0} value={time} onChange={(e) => this.updateState('time', e)} />
                  % + 购买次数 *
                  <InputNumber
                    min={0}
                    value={buy_count}
                    onChange={(e) => this.updateState('buy_count', e)}
                  />
                  % + 购买金额 *
                  <InputNumber
                    min={0}
                    value={amount}
                    onChange={(e) => this.updateState('amount', e)}
                  />{' '}
                  %
                </Row>
                {!percent && (
                  <div style={{ color: '#5BB3DE' }}>
                    注：权重加和需为100%，如某项不参与模型计算可设权重为0%。
                  </div>
                )}
              </Col>
            </Form.Item>
            <Divider />
            <Form.Item
              label="STEP02 标签数量"
              wrapperCol={{ span: 18 }}
              className="cl-form-item-first-line-input"
            >
              <Col span={18}>
                根据权重设定及分值阈值排名前
                <InputNumber
                  min={1}
                  value={max_limit}
                  onChange={(e) => this.updateState('max_limit', e)}
                />
                的{targetName}将被标记为偏好标签
              </Col>
            </Form.Item>
          </>
        )}
      </Row>
    );
  }
}
