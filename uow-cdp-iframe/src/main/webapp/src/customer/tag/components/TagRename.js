import {
  Alert,
  Col,
  Form,
  Input,
  message,
  Radio,
  Row,
  TreeSelect,
  Spin,
} from '@convertlab/c-design';
import {
  ComputeCircle,
  computeUtil as Util,
  filter,
  FilterDeptsAlert,
  service,
} from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React, { Component } from 'react';
import { connect } from 'react-redux';
import { refreshTags } from '../reducers/actions';
const EventLineFilters = filter.EventLineFilters;

const TagService = service.user.tag;

const RadioGroup = Radio.Group;

class TagRename extends Component {
  componentWillMount() {
    const { name, dimension } = this.props;
    this.state = {
      loading: true,
      okDisabled: false,
      name,
      showComputeCircle: false,
      groupType: 'current',
      dimension,
    };
  }

  componentDidMount() {
    const { tagId, type } = this.props;
    if (type === 'edit') {
      TagService.getById(tagId).then((tag) => {
        const { ruleId, intervalType, intervalValue } = tag;
        const circleValue = Util.contaryDealCircles(intervalType, intervalValue);
        if (ruleId) {
          TagService.getRule(ruleId).then((rule) => {
            this.setState({
              circleValue,
              showComputeCircle: true,
              loading: false,
              filters: rule.definition,
            });
          });
        } else {
          this.setState({ circleValue, showComputeCircle: true, loading: false });
        }
      });
    } else if (type === 'copy') {
      const { intervalType, intervalValue, ruleInfo, dimensions } = this.props;
      const circleValue = Util.contaryDealCircles(intervalType, intervalValue);
      this.setState({
        circleValue,
        filters: ruleInfo.definition,
        treeData: dimensions,
        showComputeCircle: true,
        loading: false,
      });
    } else {
      this.setState({ showComputeCircle: true, filters: {}, loading: false });
    }
  }

  onOk = () => {
    const { reCalc, onCancel, tagId, type, dimension: currentDimension, onUpdate } = this.props;
    const { name, dimension, groupType } = this.state;
    const nameReg = /^[^!\@\$#%^&*+|/\\{}\[\]:;?<>`\'\"\=,]+$/;
    if (!name || name.trim().length === 0) {
      message.warn('标签名称不能为空');
      return true;
    }
    if (!nameReg.test(name)) {
      message.warn('标签名称存在特殊符号');
      return true;
    }

    if (Util.getCharLength(name) > 60) {
      message.error('标签名称超过60个字符！');
      return true;
    }

    const circles = this.circle.onConfirm();
    if (circles.num < 1) {
      return true;
    }
    const intervalObj = Util.dealCircles(circles);

    const filters = this.advanceMode.onConfirm();
    if (!filters) {
      return true;
    }
    const data = {
      dimension:
        type === 'copy' ? (groupType === 'current' ? currentDimension : dimension) : undefined,
      name: name,
      definition: JSON.stringify(filters),
      category: 'rule_tag',
      intervalType: intervalObj.intervalType,
      intervalValue: intervalObj.intervalValue,
      intervalDescription: circles.startStepName[0],
    };
    if (filters.subFilters.length === 0) {
      return message.warn('规则不能为空');
    }
    this.setState({ okDisabled: true });
    if (type === 'create' || type === 'copy') {
      TagService.createIntelliTag(data)
        .done((res) => {
          if (res.error) {
            message.error(res.error.message);
          } else {
            if (res.ruleId) {
              reCalc(res.idStr, res.name);
            }
            message.success('操作成功');
            onUpdate && onUpdate();
            onCancel();
          }
          this.setState({ okDisabled: false });
        })
        .fail(() => {
          this.setState({ okDisabled: false });
          message.error('操作失败');
        });
    } else if (type === 'edit') {
      data.id = tagId;
      TagService.updateTagAndRule(data)
        .done((res) => {
          if (res.error) {
            message.error(res.error.message);
          } else {
            if (res.ruleId) {
              reCalc(res.idStr, res.name);
            }
            message.success('操作成功');
            onUpdate();
            this.props.setCurrent();
            onCancel();
          }
          this.setState({ okDisabled: false });
        })
        .fail(() => {
          this.setState({ okDisabled: false });
          message.error('操作失败');
        });
    }
    return true;
  };

  onChangeName = (e) => this.setState({ name: e.target.value });
  onDimensionChange = (value) => this.setState({ dimension: value });

  render() {
    const { type } = this.props;
    const {
      filters,
      okDisabled,
      name,
      circleValue,
      showComputeCircle,
      groupType,
      treeData,
      dimension,
      loading,
    } = this.state;
    let title;
    if (type === 'create') {
      title = '新建智能标签';
    } else if (type === 'edit') {
      title = '修改智能标签';
    } else if (type === 'copy') {
      title = '复制智能标签';
    }
    return (
      <Modal
        title={title}
        okDisabled={okDisabled}
        onOk={this.onOk}
        onCancel={this.props.onCancel}
        size="large"
        okText="确定"
        cancelText="取消"
        width={770}
        maskClosable={false}
        bodyStyle={{ maxHeight: '600px', overflowY: 'auto' }}
        closable
      >
        <Form
          layout="horizontal"
          className="ant-form-middle"
          labelCol={{ span: 4 }}
          wrapperCol={{ span: 20 }}
        >
          <Form.Item label=" ">
            <Alert
              message="点击确定按钮后会为满足规则的客户打上对应的标签，之后将根据计算周期定期重算，你也可以手动重算"
              type="info"
              showIcon
            />
          </Form.Item>
          <Form.Item required={true} label="标签名称">
            <Input
              placeholder="请输入标签名"
              maxLength={60}
              style={{ width: '100%', marginRight: '2px' }}
              value={name}
              onChange={this.onChangeName}
            />
          </Form.Item>

          {showComputeCircle && (
            <Form.Item label=" ">
              <ComputeCircle
                circleValue={circleValue}
                ref={(node) => (this.circle = node)}
                limitType="rule_tag"
                createMode={type === 'create' || type === 'copy'}
              />
            </Form.Item>
          )}
          <Form.Item required={true} direction="left" label="标签规则">
            <FilterDeptsAlert
              resourceType={'tags'}
              resourceCode={type === 'edit' ? name : ''}
              type={type}
            />
            {loading ? (
              <Spin />
            ) : (
              <EventLineFilters
                filters={filters}
                ref={(node) => (this.advanceMode = node)}
                excludeMap={{
                  tag: true,
                }}
              />
            )}
          </Form.Item>
          {type === 'copy' && (
            <Form.Item label="复制到分组">
              <RadioGroup
                style={{ width: '100%' }}
                value={groupType}
                onChange={(e) => this.setState({ groupType: e.target.value })}
              >
                <Row type="flex" align="middle">
                  <Col span={4}>
                    <Radio value={'current'}>当前分组</Radio>
                  </Col>
                  <Col span={4}>
                    <Radio value={'other'}>其他分组</Radio>
                  </Col>
                  {groupType === 'other' && (
                    <Col span={8}>
                      <TreeSelect
                        style={{ width: '100%' }}
                        value={dimension}
                        dropdownStyle={{ maxHeight: 400, overflow: 'auto' }}
                        treeData={treeData}
                        onChange={this.onDimensionChange}
                      />
                    </Col>
                  )}
                </Row>
              </RadioGroup>
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}

function mapStateToProps(state) {
  const { selected_dimension, user, selected_tags } = state;
  return { selected_dimension, user, selected_tags };
}

const mapDispatchToProps = (dispatch) => {
  return {
    refreshTags: () => {
      dispatch(refreshTags());
    },
  };
};
export default connect(mapStateToProps, mapDispatchToProps)(TagRename);

// 给搜索结果页面用
export { TagRename as NoRedux };
