import { Component } from 'react';
import { fetch_all_dimensions, getDeal, getContentTagGroup } from './reducers/actions';
import connect from 'react-redux/es/connect/connect';
import React from 'react';
import { MainMenu, TitleBar, urls } from '@convertlab/ui-common';
import { Spin, message, Button, Form, Divider, Card, Tabs, Layout } from '@convertlab/c-design';
import './ModelTagRules.less';
import Brand from './components/ModelBrand';
import OrderCustom from './components/ModelCustom';
import Content from './components/ModelContent';
import Score from './components/ModelScore';
import Rfm from './components/ModelRFM';
import Time from './components/ModelTime';
import Stat from './components/ModelStat';
import ModelGroup from './components/ModelGroup';
import ModelName from './components/ModelName';

var TagService = require('@convertlab/ui-common').service.user.tag;
var ComputeCircle = require('@convertlab/ui-common').ComputeCircle;
var Util = require('@convertlab/ui-common').computeUtil;

const Query = location.hash.split('query=')[1];
const ModelItems = {
  // model_stat: '内容偏好事件评分',
  model_brand_name: '品牌偏好',
  model_category: '品类偏好',
  model_rfm: 'RFM',
  model_order_custom: '自定义偏好标签',
  model_content_tag: '内容偏好标签',
  model_total_score: '活跃度模型标签',
  model_time: '时间段模型标签',
};

class ModelTag extends Component {
  constructor(props) {
    super(props);
    this.state = {
      type: 'model_brand_name',
      loading: true,
      showComputeCircle: false,
      rules: [],
    };
  }

  componentDidMount() {
    const { fetch_all_dimensions, getDeal, getContentTagGroup } = this.props;
    fetch_all_dimensions();
    getDeal();
    getContentTagGroup();
    this.loadData();
  }

  loadData = () => {
    TagService.getModelRules().then((res) => {
      let type = 'model_brand_name';
      if (Query) {
        const query = JSON.parse(decodeURI(Query));
        let _query = query;
        const { group_id, modelType, tagName } = query;
        if (group_id) {
          type = 'model_content_tag';
          _query = res.find((r) => r.modelType === 'model_content_tag') || {};
        } else if (modelType) {
          if (modelType.indexOf('model_score_') > -1) {
            type = 'model_total_score';
          } else if (modelType.indexOf('model_deal_') > -1) {
            type = 'model_order_custom';
          } else {
            type = modelType;
          }
        }
        const { intervalType, intervalValue, id, ruleId, dimension } = _query;
        const circleValue = Util.contaryDealCircles(intervalType, intervalValue);

        this.setState({
          showComputeCircle: true,
          rules: res.error ? [] : res,
          loading: false,
          type,
          circleValue,
          tagName,
          modelId: id,
          ruleId,
          dimension,
        });
      } else {
        this.setState({
          showComputeCircle: true,
          rules: res.error ? [] : res,
          loading: false,
          type,
        });
      }
    });
  };

  onMenuChange = (type) => {
    if (Query) {
      return;
    }
    this.setState({ type });
  };
  renderStat = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_stat' || loading) return <Spin key="model_stat" />;
    return <Stat key="model_stat" type={type} ref={(node) => (this[type] = node)} rules={rules} />;
  };
  renderBrand = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_brand_name' || loading) return <Spin key="model_brand_name" />;
    return (
      <Brand key="model_brand_name" type={type} ref={(node) => (this[type] = node)} rules={rules} />
    );
  };

  renderCategory = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_category' || loading) return <Spin key="model_category" />;
    return (
      <Brand key="model_category" type={type} ref={(node) => (this[type] = node)} rules={rules} />
    );
  };
  renderRFM = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_rfm' || loading) return <Spin key="model_rfm" />;
    return <Rfm key="model_rfm" type={type} ref={(node) => (this[type] = node)} rules={rules} />;
  };
  renderTime = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_time' || loading) return <Spin key="model_time" />;
    return <Time key="model_time" type={type} ref={(node) => (this[type] = node)} rules={rules} />;
  };
  renderCustom = () => {
    const { orderDeal } = this.props;
    const { loading, type, rules } = this.state;
    if (type !== 'model_order_custom' || loading || !(orderDeal.order && orderDeal.orderLine)) {
      return <Spin key="model_order_custom" />;
    }
    return (
      <OrderCustom
        key="model_order_custom"
        type={type}
        ref={(node) => (this[type] = node)}
        orderDeal={orderDeal}
        rules={rules}
      />
    );
  };

  renderContent = () => {
    const { contentTagDimensions, dimensions } = this.props;
    const { loading, type, rules } = this.state;
    if (type !== 'model_content_tag' || loading || !contentTagDimensions)
      return <Spin key="model_content_tag" />;
    return (
      <Content
        key="model_content_tag"
        type={type}
        ref={(node) => (this[type] = node)}
        contentTagDimensions={contentTagDimensions}
        rules={rules}
      />
    );
  };

  renderScore = () => {
    const { loading, type, rules } = this.state;
    if (type !== 'model_total_score' || loading) return <Spin key="model_total_score" />;
    return (
      <Score
        key="model_total_score"
        type={type}
        ref={(node) => (this[type] = node)}
        rules={rules}
      />
    );
  };

  onNameChange = (e) => this.setState({ tagName: e.target.value });
  onDimensionChange = (dimension) => {
    this.setState({ dimension });
  };
  getQuery = (definition) => {
    const { type, tagName, dimension, modelId, ruleId } = this.state;
    const multiValueFalse = ['model_rfm', 'model_total_score', 'model_time'];
    const multiValue = !multiValueFalse.find((e) => e === type);
    const circles = this.circle.onConfirm();
    const intervalObj = Util.dealCircles(circles);
    const data = {
      tagName,
      category: 'model_tag',
      definition,
      dimension: dimension === 'NA' ? '' : dimension,
      intervalType: intervalObj.intervalType,
      intervalValue: intervalObj.intervalValue,
      intervalDescription: circles.startStepName[0],
      valueType: 'Text',
      multiValue,
      ruleId,
    };

    const request = !Query
      ? TagService.addModelRule(data)
      : TagService.editModelRule(modelId, data);

    request
      .then((res) => {
        this.setState({ okDisabled: false });
        if (res.error) {
          message.error(res.error.message || '操作失败,请重新设置');
        } else {
          message.success('成功设置模型规则');
        }
      })
      .fail((err) => {
        this.setState({ okDisabled: false });
        message.error('操作失败,请重新设置');
      });
  };

  onSave = () => {
    const { type, rules } = this.state;

    if (!Query && rules.length >= 50) {
      return message.error('最多支持50个模型标签');
    }

    const definition = this[type].onConfirm();
    if (!definition) return message.error('请完整设置选项');
    this.setState({ okDisabled: true });

    this.getQuery(definition);
  };

  render() {
    const { dimensions, rights } = this.props;
    const { type, circleValue, showComputeCircle, tagName, dimension, okDisabled } = this.state;
    if (!rights('feature.model_score')) {
      delete ModelItems.model_total_score;
    }
    if (!rights('feature.modeltag')) {
      delete ModelItems.model_brand_name;
      delete ModelItems.model_category;
      delete ModelItems.model_rfm;
      delete ModelItems.model_order_custom;
      delete ModelItems.model_content_tag;
      delete ModelItems.model_time;
    }

    const menus = Object.keys(ModelItems);
    const contents = [
      this.renderStat(),
      this.renderBrand(),
      this.renderCategory(),
      this.renderRFM(),
      this.renderCustom(),
      this.renderContent(),
      this.renderScore(),
      this.renderTime(),
    ];
    return (
      <Layout>
        <Layout.Header>
          <MainMenu />
        </Layout.Header>
        <Layout>
          <Layout.Content>
            <Card
              style={{ width: 960, margin: '0 auto' }}
              actions={[
                <Button onClick={() => (window.location.pathname = urls.customer_tag)}>
                  取消
                </Button>,
                <Button primary onClick={this.onSave} disabled={okDisabled}>
                  确定
                </Button>,
              ]}
            >
              <Tabs onChange={this.onMenuChange} activeKey={type} type="card">
                {menus.map((menu, i) => {
                  return (
                    <Tabs.TabPane
                      tab={ModelItems[menu]}
                      key={menu}
                      disabled={Query && type !== menu}
                    >
                      <Form
                        layout="horizontal"
                        className="ant-form-middle"
                        labelCol={{ span: 4 }}
                        wrapperCol={{ span: 20 }}
                      >
                        <ModelName
                          type={type}
                          onChange={this.onNameChange}
                          name={tagName}
                          disabled={Query}
                        />
                        <Form.Item label=" " wrapperCol={{ span: 18 }}>
                          {showComputeCircle && (
                            <div>
                              <ComputeCircle
                                style={{ marginTop: '10px' }}
                                requireMoreLabel={false}
                                offset={0}
                                titleSpan={4}
                                circleValue={circleValue}
                                ref={(node) => (this.circle = node)}
                              />
                            </div>
                          )}
                        </Form.Item>
                        <Divider />
                        {contents.find((content, key) => content.key === type)}
                        <Divider />
                        <ModelGroup
                          type={type}
                          dimensions={dimensions}
                          dimension={dimension}
                          onChange={this.onDimensionChange}
                        />
                      </Form>
                    </Tabs.TabPane>
                  );
                })}
              </Tabs>
            </Card>
          </Layout.Content>
        </Layout>
      </Layout>
    );
  }
}

function mapStateToProps(state) {
  const { dimensions, orderDeal, contentTagDimensions } = state;

  return {
    dimensions,
    orderDeal,
    contentTagDimensions,
  };
}

const mapDispatchToProps = (dispatch, ownProps) => {
  return {
    fetch_all_dimensions: () => dispatch(fetch_all_dimensions()),
    getDeal: () => dispatch(getDeal()),
    getContentTagGroup: () => dispatch(getContentTagGroup()),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(ModelTag);
