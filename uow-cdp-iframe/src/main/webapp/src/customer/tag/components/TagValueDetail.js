import React, { Component } from 'react';
import {
  message,
  Icon,
  Spin,
  Row,
  Col,
  Button,
  Form,
  Card,
  Modal,
  Table,
  Layout,
  Divider,
} from '@convertlab/c-design';
import { MainMenu, colors, urls } from '@convertlab/ui-common';
import moment from 'moment';
var MetaService = require('@convertlab/ui-common').service.meta.meta;
var TagService = require('@convertlab/ui-common').service.user.tag;
import './TagValueDetail.less';
import TagValueChart from './TagValueChart';

const AvailableIcons = [
  { icon: 'bar-chart', type: 'bar' },
  { icon: 'line-chart', type: 'line' },
  { icon: 'pie-chart', type: 'pie' },
  { icon: 'table', type: 'table' },
];

const PIEoptions = {
  title: {
    text: '总数',
    subtext: '',
    x: 'center',
    y: 'center',
  },
  tooltip: {
    trigger: 'item',
    formatter: '{a} <br/>{b}: {c} ({d}%)',
  },
  legend: {
    orient: 'vertical',
    x: 'left',
    itemHeight: 8,
    itemWidth: 8,
    data: [],
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true,
  },
  series: [
    {
      name: '',
      type: 'pie',
      radius: ['55%', '60%'],
      avoidLabelOverlap: false,
      label: {
        normal: {
          show: false,
          position: 'center',
        },
      },
      labelLine: {
        normal: {
          show: false,
        },
      },
      data: [],
    },
  ],
};

const Options = {
  title: {},
  tooltip: {
    trigger: 'axis',
    axisPointer: {
      // 坐标轴指示器，坐标轴触发有效
      type: 'shadow', // 默认为直线，可选为：'line' | 'shadow'
    },
  },
  legend: {
    itemHeight: 8,
    itemWidth: 8,
    data: [],
  },
  xAxis: [
    {
      type: 'category',
      axisLine: {
        show: false,
      },
      axisTick: {
        alignWithLabel: true,
        show: false,
      },
      name: '无',
      data: [],
    },
  ],
  yAxis: {
    type: 'value',
    axisLine: {
      show: false,
    },
    axisTick: {
      show: false,
    },
    nameTextStyle: {
      color: '#a7b2bc',
    },
  },
  series: [
    {
      itemStyle: {
        normal: {
          color: '#56D1DB',
        },
      },
    },
  ],
  textStyle: {
    color: 'grey',
  },
};

export default class TagValueDetail extends Component {
  componentWillMount() {
    this.state = {
      chartType: 'table',
      data: [],
      options: {},
      loading: true,
      rule: {},
      ruleLoading: true,
      totalNum: 0,
      valueTag: {},
      tagName: '',
      orderDeal: {},
    };
  }

  componentDidMount() {
    const tagId = window.location.search.substr(1);
    Promise.all([
      TagService.getTagDetail(tagId),
      TagService.getCustomerCountByTags([tagId], 'dynamic'),
      MetaService.order.getDeal(),
    ]).then(([tag, tagCount, metaDeal]) => {
      tag.count = tagCount[tagId];
      const { category, name } = tag;
      if (category === 'model_tag') {
        TagService.getModelByName(name)
          .then((res) => {
            this.setState({ rule: res, ruleLoading: false });
          })
          .fail((err) => {
            message.error('数据获取失败');
          });
      }
      this.loadData(tag);
      this.setState({
        valueTag: tag,
        tagName: tag.name,
        orderDeal: metaDeal.rows,
      });
    });
  }

  loadData = (valueTag) => {
    const { valueType = 'Text', idStr: id } = valueTag;
    TagService.getRuleValue(id, valueType)
      .then((res) => {
        const totalNum = res.data.reduce((total, currentValue) => {
          return total + currentValue.customer_num;
        }, 0);
        this.setState({ loading: false, data: res.data, totalNum });
      })
      .fail((err) => {
        message.error('数据获取失败');
      });
  };

  getColumns = () => {
    const { totalNum, valueTag } = this.state;
    const columns = [
      {
        title: '标签值',
        dataIndex: 'value',
        render: (txt, record) => {
          const { valueType } = valueTag;
          if (valueType === 'Date') {
            return <span>{moment(txt).format('YYYY-MM-DD')}</span>;
          } else if (valueType === 'DateTime') {
            return <span>{moment(txt).format('YYYY-MM-DD HH:mm:ss')}</span>;
          }
          return <span>{txt || '未知'}</span>;
        },
      },
      {
        title: '标记人数',
        dataIndex: 'customer_num',
        render: (text, item) => {
          const {
            rule,
            valueTag: { idStr, valueType },
          } = this.state;
          const { modelType } = rule;

          let { value } = item;
          if (valueType === 'Date') {
            value = moment(value).utc().format('YYYY-MM-DD');
          }
          const filters = {
            version: 2,
            logicalOperator: 'and',
            subFilters: [
              {
                logicalOperator: 'and',
                conditions: [
                  {
                    category: 'tag',
                    property: 'value_tag',
                    parameter: {
                      operator: 'equal',
                      value,
                      dateType:
                        valueType === 'Date' || valueType === 'DateTime' ? 'static' : undefined,
                    },
                    constraint: {
                      tagId: idStr,
                    },
                    property_type: valueType,
                    display: {
                      category: 'tags',
                    },
                  },
                ],
              },
            ],
          };
          const url = `${urls.customer}?query=${JSON.stringify(filters)}`;
          return valueType === 'DateTime' ||
            (modelType && modelType.indexOf('model_score_') > -1) ? (
            <span> {text}</span>
          ) : (
            <a target="_blank" href={url} style={{ fontSize: '13px' }}>
              {text}
            </a>
          );
        },
      },
      {
        title: '标记人数占比',
        dataIndex: 'percent',
        render: (txt, record) => {
          const num = ((record.customer_num / totalNum) * 100).toFixed(2) + '%';
          return <span>{num}</span>;
        },
      },
    ];
    return columns;
  };

  onSelectType = (type) => {
    const { data } = this.state;
    const options = type === 'pie' ? { ...PIEoptions } : { ...Options };
    if (type !== 'table') {
      const seriesData = [];
      if (type === 'pie') {
        data.map((d, i) => {
          seriesData.push({
            name: d.value,
            value: d.customer_num,
            itemStyle: { normal: { color: colors[i] } },
          });
        });
      } else {
        const xAxisData = [];
        data.map((d) => {
          seriesData.push(d.customer_num);
          xAxisData.push(d.value);
        });
        options.xAxis[0].data = xAxisData;
      }
      options.series[0].type = type;
      options.series[0].data = seriesData;
    }
    this.setState({ chartType: type, options });
  };
  onDelete = () => {
    const {
      rule: { id },
      valueTag: { category, idStr },
    } = this.state;
    Modal.confirm({
      title: '确定删除?',
      onOk: () => {
        if (category === 'model_tag') {
          TagService.deleteModelRule(id)
            .then((res) => {
              if (!res.error) {
                message.success('删除成功');
                setTimeout(() => window.close(), 1000);
              } else {
                message.error('删除失败');
              }
            })
            .fail((err) => message.error('删除失败'));
        } else {
          TagService.delete_tags([idStr])
            .then((res) => {
              console.log(res);
              if (res.error) {
                message.error('删除失败');
              } else {
                message.success('删除成功');
                setTimeout(() => window.close(), 1000);
              }
            })
            .fail((err) => message.error('删除失败'));
        }
      },
    });
  };

  render() {
    const {
      chartType,
      data,
      options,
      loading,
      ruleLoading,
      rule,
      valueTag,
      tagName,
      orderDeal,
    } = this.state;
    const { count, name, category } = valueTag;
    const { modelType, definition = {} } = rule;
    const {
      category: ruleCate = '',
      date_interval,
      group_name,
      times,
      filters,
      rules,
    } = definition;
    const { order = {}, orderLine = {} } = orderDeal;
    const orderOptions = Object.values(order).concat(Object.values(orderLine));
    let tagStartName = '';
    if (ruleCate === 'model_brand_name') {
      tagStartName = '品牌偏好';
    } else if (ruleCate === 'model_category') {
      tagStartName = '品类偏好';
    } else if (ruleCate.indexOf('model_deal_') > -1) {
      const target = modelType.split('model_deal_')[1];
      const obj = orderOptions.find((e) => e.name === target) || {};
      tagStartName = obj.label;
    }

    return (
      <Layout>
        <Layout.Header>
          <MainMenu />
        </Layout.Header>
        <Layout.Content>
          <Row gutter={[20, 20]}>
            <Form
              layout="horizontal"
              labelAlign="left"
              className="ant-form-small cl-form-readonly"
              labelCol={{ span: 4 }}
              wrapperCol={{ span: 20 }}
            >
              <Col span={24}>
                <Card className="tag-value-detail">
                  <Row style={{ height: 32, lineHeight: '32px' }} gutter={10}>
                    <Col style={{ color: '#5281b6' }} span={4}>
                      <Icon type="cl:biaoqian" style={{ marginRight: 10 }} />
                      <span>标签概况</span>
                    </Col>
                    <Col span={20}>
                      <Row gutter={20}>
                        <Col span={6}>标签名称：{name}</Col>
                        <Col span={8}>标记人数：{count}</Col>
                        <Col span={10} className="tag-rule-operator tag-value-detail-icon">
                          <Button
                            type="link"
                            tooltip="编辑"
                            onClick={() =>
                              window.open(
                                `${urls.model_tag}#/query=${JSON.stringify(rule)}`,
                                '_blank'
                              )
                            }
                            icon="edit"
                            disabled={category === 'external_tag'}
                          />
                          <Button
                            type="link"
                            tooltip="删除"
                            icon="delete"
                            danger
                            onClick={this.onDelete}
                          />
                        </Col>
                      </Row>
                    </Col>
                  </Row>
                  {category === 'model_tag' && (
                    <Row gutter={10}>
                      <Col style={{ color: '#5281b6' }} span={4}>
                        <Icon type="cl:biaoqian" style={{ marginRight: 10 }} />
                        <span>标签规则</span>
                      </Col>
                      {ruleLoading ? (
                        <Spin />
                      ) : (
                        <Col span={20}>
                          <Row gutter={20}>
                            {modelType === 'model_content_tag' && (
                              <Col span={6}>
                                <span>客户身上属于</span>
                                <span className="color-blue">【{group_name}】</span>
                                <span>分组的内容标签，在最近</span>
                                <span className="color-blue">
                                  {date_interval && date_interval.fromDate.value.split('-')[0]}
                                </span>
                                <span>天内标记次数最多且至少被标记</span>
                                <span className="color-blue">{times}</span>
                                <span>次的将转化为客户标签</span>
                              </Col>
                            )}
                            {modelType === 'model_rfm' && <Col span={6}>RFM模型</Col>}
                            {tagStartName && (
                              <>
                                <Col span={6} className="model-rule-type">
                                  <span>计算偏好的字段：</span>
                                  <span>{tagStartName}</span>
                                </Col>
                                <Col span={8}>
                                  选择的计算模型：模型{definition.model === 1 ? '一' : '二'}
                                </Col>
                              </>
                            )}
                            {modelType && modelType.indexOf('model_score_') > -1 && (
                              <Col>活跃度模型</Col>
                            )}
                            {modelType === 'model_time' && (
                              <>
                                <Col span={6}>
                                  选择计算的事件：{filters.subFilters[0].conditions[0].to_string}
                                </Col>
                                <Col span={8}>
                                  时间区间设置：
                                  <div>
                                    {rules.map((rule) => {
                                      const { label, start, end } = rule;
                                      return (
                                        <div>
                                          <span>{label}</span>
                                          <span>
                                            {start} : 00 - {end} : 00
                                          </span>
                                        </div>
                                      );
                                    })}
                                  </div>
                                </Col>
                              </>
                            )}
                          </Row>
                        </Col>
                      )}
                    </Row>
                  )}
                </Card>
              </Col>
              <Col span={24}>
                <Card
                  bodyStyle={{ paddingTop: 0 }}
                  title="标签值人数分布"
                  extra={AvailableIcons.map((btn, index) => {
                    const { icon, type: iconType } = btn;
                    return (
                      <Button
                        type="link"
                        key={index}
                        icon={icon}
                        style={{ padding: 5 }}
                        className={chartType === iconType ? 'chart-icon active' : 'chart-icon'}
                        onClick={() => this.onSelectType(iconType)}
                      />
                    );
                  })}
                >
                  <Divider />
                  <Spin spinning={loading}>
                    {chartType === 'table' ? (
                      <Table
                        title="分布表"
                        columns={this.getColumns()}
                        dataSource={data}
                        className="tag-value-detail-table-wrapper"
                      />
                    ) : (
                      <TagValueChart option={options} chartType={chartType} />
                    )}
                  </Spin>
                </Card>
              </Col>
            </Form>
          </Row>
        </Layout.Content>
      </Layout>
    );
  }
}
