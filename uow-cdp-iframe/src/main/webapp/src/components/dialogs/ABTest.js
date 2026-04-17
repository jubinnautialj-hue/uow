/**
 * @author yue on 16/11/30.
 * @fileOverview 对目标组进行AB分组。
 * 需要参数
 * {
 *    group_id : 群组id
 *    group_name : 群组名称
 * }
 */

import React, { Component } from 'react';
import { Row, Col, Radio, Icon, InputNumber, Input, message } from 'antd';
var ListService = require('@convertlab/ui-common').service.meta.list;
import { Alert, Button, Form } from '@convertlab/c-design';
const RadioGroup = Radio.Group;

let id = 0;
const getId = () => new Date().getTime() + id++;

class SetProportion extends React.Component {
  componentWillMount() {
    this.state = {
      proValue: {
        name: '',
        value: 10,
      },
    };
  }
  setPercent = (e) => {
    const proValue = this.state.proValue;
    this.setState({
      proValue: {
        ...proValue,
        value: e,
      },
    });
  };
  setName = (e) => {
    const proValue = this.state.proValue;
    this.setState({
      proValue: {
        ...proValue,
        name: e.target.value,
      },
    });
  };
  getValue = () => {
    const { proValue } = this.state;
    return proValue;
  };
  render() {
    const { proValue } = this.state;
    const { onRemove } = this.props;
    return (
      <div>
        <Row gutter={5} type={'flex'} align={'middle'}>
          <Col span={10} className={'p-l-0'}>
            <Input placeholder="请输入群组名称" onChange={this.setName} className={'-line'}/>
          </Col>
          <Col span={6}>
            <InputNumber
              min={0}
              defaultValue={10}
              onChange={this.setPercent}
              formatter={(value) => `${value}%`}
              parser={(value) => value.replace('%', '')}
            />
          </Col>
          <Col><Button type="link" icon="minus-circle" onClick={onRemove} disabled={!onRemove} danger /></Col>
        </Row>
      </div>
    );
  }
}

export default class ABTest extends Component {
  componentWillMount() {
    this.state = {
      initial: true,
      loading: false,
      average: true,
      proportion: false,
      group: [],
    };
  }

  componentDidMount() {
    this.addProperty();
  }
  onConfirm = (callback) => {
    let data = {};

    if (this.state.average) {
      data = {
        listId: this.props.group_id,
        taskType: 'split_ab',
        taskDef: {
          name: this.props.group_name,
        },
      };
    } else {
      const lists = this.state.group.reduce((pre, x) => {
        return pre.concat(this[`lists_${x.uuid}`].getValue());
      }, []);
      const uniqLists = _.uniqBy(lists, 'name');
      if (uniqLists.length !== lists.length) {
        message.warning('群组名称不可相同！');
        return
      }
      const err = lists.find((a) => {
        if (!a.name) {
          message.warning('请输入群组名称');
          return true;
        }
      });
      if (err) {
        return;
      }
      const _lists = lists.map((a) => ({ name: a.name, value: a.value / 100 }));
      const check = lists.map((a) => a.value).reduce((a, b) => a + b);
      if (check > 100) {
        message.warning('分组的比例之和不能大于100%');
        return;
      }
      data = {
        listId: this.props.group_id,
        taskType: 'split_percentage',
        taskDef: { lists: _lists },
      };
    }
    ListService.createBatchTask(data).then((d) => {
      message.success(
        <span>
          操作成功，正在进行随机分组
          <br />
          完成分组可能需要一点时间
        </span>
      );
      callback && callback();
    });
  };
  onChange = (e) => {
    this.setState({
      average: e.target.value == 'average',
      proportion: e.target.value == 'proportion',
    });
  };
  addProperty = () => {
    this.setState({
      group: this.state.group.concat({ name: 'name', uuid: getId() }),
    });
  };
  removeProperty = (x) => {
    // console.log(x.uuid)
    const delFilter = this.state.group.filter((prop) => prop.uuid !== x.uuid);
    this.setState({
      group: delFilter,
    });
  };
  render() {
    const { total, group_name } = this.props;
    const { average, proportion, group } = this.state;
    return (
      <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }} className="target-group-ab-test">
        <Alert
          message="说明：当前群组被拆分后将生成多个新的群组，当前群组仍然存在不会被删除"
          info
        />
        <Form.Item label={'群组人数'}>{total}</Form.Item>
        <Form.Item label={'拆分方式'}>
          <RadioGroup defaultValue="average" onChange={this.onChange}>
            <Radio value={'average'}>平均拆分为2组</Radio>
            <Radio value={'proportion'}>按比例拆分为多组</Radio>
          </RadioGroup>
        </Form.Item>
        <Form.Item label={'拆分后的分组'}>
          <Row type={'flex'} align={'middle'}>
            {average && (
              <Col span={10}>
                <Col>{group_name}-A</Col>
                <Col>{group_name}-B</Col>
              </Col>
            )}
            {proportion && (
              <Col span={18}>
                {group.map((x) => (
                  <SetProportion
                    key={x.uuid}
                    onRemove={group.length > 1 && (() => this.removeProperty(x))}
                    ref={(node) => (this[`lists_${x.uuid}`] = node)}
                  />
                ))}
                {group.length < 8 && (
                  <Button icon="plus-circle" type="link" onClick={this.addProperty} size="small">
                    添加
                  </Button>
                )}
              </Col>
            )}
          </Row>
        </Form.Item>
      </Form>
    );
  }
}
