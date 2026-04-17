import { Button, Card, Col, Popconfirm, Row, Typography, Tag } from '@convertlab/c-design';
import React, { Component } from 'react';
import { ruleOption } from './const';
const { Text } = Typography;

export default class RuleList extends Component {
  render() {
    const { mergeRules, editPropRule, deletePropRule } = this.props;
    return (
      <Row type="flex" justify="center" align="middle">
        {mergeRules.map((v) => (
          <Card className="rule-list-item">
            <Row type="flex" justify="start" align="middle">
              <Col className="rule-list-item-index">
                {String(v.index + 100).slice(-2)}
              </Col>
              <Col>
                <Row type="flex" justify="start" align="middle">
                  <Text strong>{v.label}</Text>
                </Row>
                <Row type="flex" justify="start" align="middle">
                  {Array.isArray(v.rule) ? (
                    v.rule.map((item) => <Tag className="rule-list-item-tag">{item}</Tag>)
                  ) : (
                    <span>{ruleOption[v.rule]}</span>
                  )}
                </Row>
              </Col>
              <div className="merge-rule-icon">
                <Button onClick={() => editPropRule(v)} type="link" icon="edit" />
                <Popconfirm
                  title="确定删除该规则吗？"
                  onConfirm={() => deletePropRule(v)}
                  okText="确认"
                  cancelText="取消"
                >
                  <Button icon="delete" danger type="link" />
                </Popconfirm>
              </div>
            </Row>
          </Card>
        ))}
      </Row>
    );
  }
}
