import React, { Component } from 'react';
import { Button, Row, Col, message, Spin, InputNumber, Form, Select } from '@convertlab/c-design';
import './ModelScore.less';
var TagService = require('@convertlab/ui-common').service.user.tag;
const Query = location.hash.split("query=")[1];

const Options = [
  { label: "客户活跃度", id: "model_score_totalScore" },
  { label: "客户7天活跃度", id: "model_score_latest7daysScore" },
  { label: "客户30天活跃度", id: "model_score_latest30daysScore" },
];

export default class TotalScore extends Component {
  componentWillMount() {
    this.state = {
      loading: false,
      category: "model_score_totalScore",
      range: [0, 10, 20],
      showCount: false,
      scoreCount: [],
    };
  }

  componentDidMount() {
    if (Query) {
      const query = JSON.parse(decodeURI(Query));
      const { definition: { range }, modelType } = query;
      this.setState({ range, category: modelType });
    }
  }

  getTotalScoreCount = () => {
    const { category, range } = this.state;
    const data = {
      category,
      range,
      version: 1
    };
    this.setState({ loading: true, showCount: true });
    TagService.getTotalScoreCount(data).then(res => {
      this.setState({ loading: false, scoreCount: res.data });
    }).fail(err => {
      return message.error("计算失败");
    });
  };
  onTypeChange = e => {
    this.setState({ category: e }, this.getState);
  };
  onAdd = () => {
    this.state.range.push(undefined);
    this.setState({ range: this.state.range });
  };
  onRangeChange = (e, index) => {
    const { range } = this.state;
    range[index] = e;
    this.setState({ range });
  };
  onDel = (index) => {
    const range = this.state.range.filter((r, i) => i !== index);
    this.setState({ range });
  };
  onConfirm = () => {
    const { range, category } = this.state;
    const err = range.includes(null);
    if (err) {
      return false
    }
    return {
      category,
      version: 1,
      range,
    };
  };

  render() {
    const { loading, category, range, scoreCount, showCount } = this.state;
    return (
      <Row >
        <Form.Item label=" " wrapperCol={{ span: 18 }}>
          使用该模型标签需要计算人数超过100人。
        </Form.Item>
        <Form.Item label=" " wrapperCol={{ span: 18 }}>
          该模型按照活跃度的排名从高到低进行排列，客户可以根据排名进行活跃度标签的设置。
        </Form.Item>
        <Form.Item label="选择计算的活跃度类型" wrapperCol={{ span: 6 }}>
          <Select
            disabled={Query}
            value={category}
            options={Options}
            onChange={this.onTypeChange}
            style={{ width: 310 }}
          >
            {
              Options.map(item => (
                <Select.Option key={item.id} value={item.id}>
                  {item.label}
                </Select.Option>
              ))
            }
          </Select>
        </Form.Item>
        <Form.Item label="标签设置">
          <a  onClick={this.getTotalScoreCount} >显示区间对应活跃度</a>
        </Form.Item>
        {range.map((r, index) => {
          const currentCount = scoreCount.find((s, i) => i === index - 1);
          if (index > 0) {
            const min = range[index - 1] || 0;
            return (
              <Form.Item label={'区间' + index} className="cl-form-item-first-line-input" wrapperCol={{ span: 12 }}>
                <Row type="flex" align="middle" justify="space-between">
                  <Col >
                    <span style={{ width:150,display:"inline-block" }}>活跃度排名前{index > 1 && `${min} % ~ `}</span>
                    <InputNumber
                      min={min + 1}
                      value={r}
                      onChange={(e) => this.onRangeChange(e, index)}
                    />
                    <span>%</span> 
                  </Col>

                  {showCount &&
                    <Spin spinning={loading} >
                      <Col >
                        {!loading && currentCount && `活跃度分数：${currentCount.start} ~ ${currentCount.end}`}
                      </Col>
                    </Spin>
                  }
                  {index > 1 ?
                    <Button
                      danger
                      type="link"
                      icon="minus-circle"
                      size="small"
                      onClick={() => this.onDel(index)}
                    /> : <div className="fix-width24"> </div>
                  }
                </Row>

              </Form.Item>
            )
          }
        })}
        {range.length <= 5 &&
          <Button
            type="link"
            style={{ paddingLeft: "18%" }}
            icon="plus-circle-o"
            both
            size="small"
            onClick={this.onAdd}
          >增加区间</Button>}
      </Row>
    );
  }
}