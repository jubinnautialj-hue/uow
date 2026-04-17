/**
 * Created by huangling on 27/2/2018.
 */

import React, { Component } from 'react';
import { Row, Col, Modal, message, Radio, Select } from 'antd';

var TagService = require('@convertlab/ui-common').service.user.tag;
var { getLazyData } = require('@convertlab/ui-common').filter.waitData;
import { Form } from '@convertlab/c-design';

const WechatService = require('@convertlab/ui-common').service.content.wechat;
const urls = require('@convertlab/ui-common').urls;
const RadioGroup = Radio.Group;
const Option = Select.Option;
const TAG_TYPE = {
  CUSTOMER: 'customer',
  WECHAT: 'wechat',
};

export default class TagEditDialogContent extends Component {
  componentWillMount() {
    this.state = {
      operator: 'add',
      selected: [],
      loading: false,
      wechatTagId: [],
    };
  }

  getWechatAccounts = () => {
    if (!this.state.wechatPubs) {
      this.setState({ loading: true });

      getLazyData(['event.wechat']).then((dataLists) => {
        this.setState({
          wechatPubs: dataLists.wechatPub.filter((w) => w.id),
          loading: false,
        });
      });
    }
  };

  onTagsChange = (selected) => this.setState({ selected });
  onOperatorChange = (operator) => this.setState({ operator });

  onConfirm = (callback) => {
    const { operator, selected, type, wechatTagId, wechatAccount, loading } = this.state;
    if (loading) {
      return;
    } else if (!type) {
      message.error('请选择标签类型');
      return;
    } else {
      if (type === TAG_TYPE.CUSTOMER && selected.length === 0) {
        message.error('请选择标签');
        return;
      } else if (type === TAG_TYPE.WECHAT) {
        if (!wechatAccount) {
          message.error('请选择公众号');
          return;
        } else if (!wechatTagId) {
          message.error('请选择标签');
          return;
        }
      }
    }

    this.setState({ loading: true });
    const { onAdd, onRemove } = this.props;

    const data = { type };
    if (type === TAG_TYPE.WECHAT) {
      data.wechatAccount = wechatAccount;
      data.tagId = wechatTagId;
    } else {
      data.tags = selected.join(',');
    }

    if (operator === 'add') {
      onAdd(data).then((d) => {
        Modal.success({
          title: '添加成功',
          content: '添加的标签可能需要一段处理时间才能最终在界面显示出来,请耐心等待...',
        });
        callback && callback();
      });
    } else if (operator === 'remove') {
      onRemove(data).then((d) => {
        Modal.success({
          title: '删除成功',
          content: '删除标签可能需要一小段时间,请耐心等待...',
        });
        callback && callback();
      });
    }
  };

  searchTag = (name) => {
    this.setState({ loading: true });
    const queryData = {
      q: name,
      page: 1,
      rows: 200,
      category: 'static_tag',
      type: false,
    };
    TagService.query(queryData).then((data) => {
      this.setState({
        tags: _.uniqBy(
          data.rows
            .map((d) => ({
              label: d.name,
              value: d.name,
            }))
            .concat(this.state.tags),
          'value'
        ),
        loading: false,
      });
    });
  };

  onSearch = (value) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      this.searchTag(value);
    }, 300);
  };

  onTypeChange = (e) => {
    const type = e.target.value;
    if (type === TAG_TYPE.CUSTOMER) {
      if (!this.state.tags) {
        this.searchTag();
      }
    } else {
      this.getWechatAccounts();
    }

    this.setState({ type });
  };

  onWechatTagChange = (wechatTagId) => this.setState({ wechatTagId });

  getWechatTags(wechatAccount) {
    this.setState({ loading: true });
    WechatService.tag.list(wechatAccount).then((data) => {
      this.setState({
        wechatTagOptions: data.filter((tag) => tag.status !== 'lost'),
        loading: false,
      });
    });
  }

  onWechatAccountChange = (wechatAccount) => {
    this.setState({ wechatAccount, wechatTagId: '' });
    this.getWechatTags(wechatAccount);
  };

  render() {
    const {
      tags = [],
      operator,
      selected,
      loading,
      type,
      wechatAccount,
      wechatPubs = [],
      wechatTagId,
      wechatTagOptions = [],
    } = this.state;

    return (
      <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
        <Form.Item label={' '}>
          <RadioGroup value={type} onChange={this.onTypeChange}>
            <Radio value={TAG_TYPE.CUSTOMER}>增减客户标签</Radio>
            <Radio value={TAG_TYPE.WECHAT}>增减微信标签</Radio>
          </RadioGroup>
        </Form.Item>
        {type === TAG_TYPE.CUSTOMER && (
          <Form.Item label={' '}>
            <Row gutter={5}>
              <Col span={8}>
                <Select value={operator} onChange={this.onOperatorChange} className={'-line'}>
                  <Option value={'add'}>添加</Option>
                  <Option value={'remove'}>删除</Option>
                </Select>
              </Col>
              <Col span={10}>
                <Select
                  className={'-line'}
                  value={selected}
                  loading={loading}
                  onSearch={this.onSearch}
                  showSearch
                  mode="multiple"
                  optionFilterProp="children"
                  notFoundContent="没有找到"
                  onChange={this.onTagsChange}
                >
                  {tags
                    .filter((tag) => tag && tag.value)
                    .map((tag) => (
                      <Option value={tag.value}>{tag.label}</Option>
                    ))}
                </Select>
              </Col>
            </Row>
          </Form.Item>
        )}
        {type === TAG_TYPE.WECHAT && (
          <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
            <Form.Item label={'选择公众号'}>
              <Select loading={loading} value={wechatAccount} onChange={this.onWechatAccountChange}>
                {wechatPubs.map((pubs) => (
                  <Option value={pubs.id}>{pubs.name}</Option>
                ))}
              </Select>
            </Form.Item>
            <Form.Item label="选择标签" className={'cl-form-item-first-line-input'}>
              <Row gutter={5}>
                <Col span={8}>
                  <Select value={operator} onChange={this.onOperatorChange} className={'-line'}>
                    <Option value={'add'}>添加</Option>
                    <Option value={'remove'}>删除</Option>
                  </Select>
                </Col>
                <Col span={16}>
                  <Select value={wechatTagId} onChange={this.onWechatTagChange} className={'-line'}>
                    {wechatTagOptions.map((option) => (
                      <Option value={option.tagId}>{option.name}</Option>
                    ))}
                  </Select>
                </Col>
              </Row>
            </Form.Item>
            <Form.Item label={' '}>
              <a target="_blank" href={`${urls.wechat}#/tag`}>
                管理微信标签
              </a>
            </Form.Item>
          </Form>
        )}
      </Form>
    );
  }
}
