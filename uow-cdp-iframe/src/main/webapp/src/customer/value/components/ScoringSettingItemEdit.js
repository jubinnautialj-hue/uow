import { Button, Col, Form, Input, message, Modal, Row } from '@convertlab/c-design';
import { CustomerValueInput, filter } from '@convertlab/ui-common';
import React from 'react';
import { withRouter } from 'react-router';
import { connectComponent } from '../store/reduxUtility';
import SwitchInputNumber from './SwitchInputNumber';

const { OPERATORs } = filter.Constants;

class ScoringSettingItemEdit extends React.Component {
  constructor(props) {
    super(props);
  }

  onChangeDescription = (e) => {
    this.props.setScoringSettingItemDescription(e.target.value);
  };

  onChangeValue = (value) => {
    this.props.updateScoreDefinationValue(0, value);
  };

  onChangeItemValue = (index, value) => {
    this.props.updateScoreDefinationValue(index, value);
  };

  addFilter = () => {
    const { category, name, innerType } = this.props.scoringSettingItem;
    let operator = innerType === 'Boolean' ? 'equal_true' : 'not_empty';

    let filter = {
      value: 1,
      definition: {
        logicalOperator: 'and',
        subFilters: [
          {
            conditions: [
              {
                category: category,
                property: name,
                property_type: innerType,
                constraint: {},
                parameter: {
                  operator: operator,
                  value: '',
                  dateFrom: '',
                  dateTo: '',
                  dateType: '',
                },
              },
            ],
            logicalOperator: 'and',
          },
        ],
        version: 2,
      },
    };

    this.props.addScoreDefination(filter);
  };

  updateProp = (index, prop) => {
    this.props.updateScoreDefinationProp(index, prop);
  };

  updateConstraint = (index, constraint) => {
    this.props.updateScoreDefinationConstraint(index, constraint);
  };

  updateParameter = (index, parameter) => {
    this.props.updateScoreDefinationParameter(index, parameter);
  };

  deleteFilter = (index) => {
    this.props.deleteScoreDefination(index);
  };

  onOk = () => {
    const { scoringSettingItem } = this.props;
    if ($('.has-error').length > 0) {
      message.warning('请正确设置评分规则的参数');
      return;
    }
    this.props.saveScoringSettingItem(scoringSettingItem);
    this.props.deselectScoringSettingItem();
  };

  onCancel = () => {
    this.props.deselectScoringSettingItem();
  };

  render() {
    const { showType, scoringSettingItem, scoringSettingRecord, rights } = this.props;

    if (!scoringSettingItem) {
      return null;
    }

    const isWrite = rights('settingCenter.customerSetting.write');

    let {
      name = '',
      label = '',
      description = '',
      type = '',
      scoreDefinations = [],
      isDropdown = false,
    } = scoringSettingItem;

    const isEvent = showType === 'events';
    const labelTitle = isEvent ? '事件名称' : '属性';
    const nameTitle = isEvent ? '事件ID' : '属性';
    const isEdit = ['draft', 'pending'].indexOf(scoringSettingRecord.status) > -1;

    if (name == 'birthday') {
      isDropdown = false;
    }

    const operators = OPERATORs[type];

    if (name == 'email') {
      if (!operators.find((p) => p.name == 'personal_email')) {
        operators.push({
          label: '个人邮箱',
          name: 'personal_email',
          style: 'none',
        });
      }

      if (!operators.find((p) => p.name == 'enterprise_email')) {
        operators.push({
          label: '企业邮箱',
          name: 'enterprise_email',
          style: 'none',
        });
      }
    }

    return (
      <Modal
        visible={true}
        width="800px"
        title="配置规则"
        onCancel={this.onCancel}
        onOk={this.onOk}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={labelTitle}>
            <Input placeholder={labelTitle} value={label} disabled={true} />
          </Form.Item>
          <Form.Item label={nameTitle}>
            <Input placeholder={nameTitle} value={name} disabled={true} />
          </Form.Item>
          <Form.Item label="备注">
            <Input
              placeholder="备注"
              value={description}
              disabled={!isEdit}
              onChange={this.onChangeDescription}
            />
          </Form.Item>
          {isEvent && (
            <Form.Item label="评分标准">
              <SwitchInputNumber
                disabled={!isEdit}
                value={scoreDefinations[0].value}
                onChange={this.onChangeValue}
              />
            </Form.Item>
          )}
          {isEvent ? (
            <Form.Item label="评分标准">
              <SwitchInputNumber
                disabled={!isEdit}
                value={scoreDefinations[0].value}
                onChange={this.onChangeValue}
              />
            </Form.Item>
          ) : (
              isWrite &&
              (
                <Form.Item label="评分规则" labelLineHeight="35px">
                  {scoreDefinations.map((rule, ruleIndex) => (
                    <Row type="flex" align="middle" key={`rule_${ruleIndex}`}>
                      <Col span={1}>
                        <span>{ruleIndex + 1}</span>
                      </Col>
                      <Col span={17}>
                        <CustomerValueInput
                          disabled={!(isEdit && isWrite)}
                          operators={operators}
                          updateProp={this.updateProp.bind(this, ruleIndex)}
                          updateConstraint={this.updateConstraint.bind(this, ruleIndex)}
                          updateParameter={this.updateParameter.bind(this, ruleIndex)}
                          scoringSettingItem={this.props.scoringSettingItem}
                          filter={rule.definition.subFilters[0].conditions[0]}
                        />
                      </Col>
                      <Col span={5}>
                        <SwitchInputNumber
                          disabled={!(isEdit && isWrite)}
                          value={rule.value}
                          onChange={this.onChangeItemValue.bind(this, ruleIndex)}
                        />
                      </Col>
                      <Col span={1}>
                        {isWrite &&  (
                          <Button
                            type="link"
                            icon="delete"
                            danger
                            disabled={!(isEdit && isWrite)}
                            tooltip="删除该规则"
                            onClick={this.deleteFilter.bind(this, ruleIndex)}
                          />
                        )}
                      </Col>
                    </Row>
                  ))}
                  {isWrite && (
                    <Button icon="plus-circle" type="link" onClick={this.addFilter} disabled={!(isEdit && isWrite)}>
                      新加一个规则
                    </Button>
                  )}
                </Form.Item>
              )
            )}
        </Form>
      </Modal>
    );
  }
}
export default connectComponent({
  component: withRouter(ScoringSettingItemEdit),
  stateProps: ['scoringSettingItem', 'scoringSettingRecord', 'rights'],
  actionProps: [
    'deselectScoringSettingItem',
    'deleteScoringSettingRecord',
    'setScoringSettingItemDescription',
    'addScoreDefination',
    'deleteScoreDefination',
    'updateScoreDefinationValue',
    'updateScoreDefinationParameter',
    'updateScoreDefinationConstraint',
    'updateScoreDefinationProp',
    'saveScoringSettingItem',
  ],
});
