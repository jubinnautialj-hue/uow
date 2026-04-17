import React, { Component } from 'react';
import _ from 'lodash';
import moment from 'moment';
import {
  message,
  Tag,
  Icon,
  Alert,
  Spin,
  Row,
  Col,
  Tabs,
  Button,
  Popover,
  Modal,
  Radio,
  Input,
  Tree,
  Dropdown,
  Table,
  Form,
  Popconfirm,
  Modal as A_Modal,
} from '@convertlab/c-design';

import './TagTable.less';
import TagRename from './TagRename';
import { connect } from 'react-redux';
import {
  selected_tags,
  move_tages_to_group,
  delete_tags,
  set_tag_sequence,
  tag_update,
  removeTagRule,
  refreshTags,
  fetch_tags,
  getDeal,
} from '../reducers/actions';

var TagService = require('@convertlab/ui-common').service.user.tag;
import CreateTags from './CreateTags';
import TagStat from './TagStat';
import { urls } from '@convertlab/ui-common';
import TagValueDetail from './TagValueDetail';
import { Filter } from '@convertlab/uilib';
const FilterShowBoard = Filter.FilterShowBoard;
const EventLineFilterBoard = Filter.EventLineFilterBoard;
const Dialog = {
  CREATE_STATIC_TAGS: 'create_static_tags',
  CREATE_RULE_TAGS: 'create_rule_tags',
  UPDATE_STATIC_TAGS: 'update_static_tags',
  UPDATE_RULE_TAGS: 'update_rule_tags',
  COPY_RULE_TAGS: 'copy_rule_tags',
};

const typeTags = {
  static_tag: '静态标签',
  rule_tag: '智能标签',
  model_tag: '模型标签',
  external_tag: '外部标签',
};

class TagTable extends Component {
  componentWillMount() {
    this.state = {
      showEditModal: true,
      loading: true,
      selected_dimension: this.props.selected_dimension,
      filter: '',
      delete_visible: false,
      nodes: [],
      current: 1,
      selectedNodeKeys: [],
      groups: [],
      selectedRowKeys: [],
      processingIds: [],
      showDialog: null,
      tabValue: 'tagList',
      sidx: 'dateCreated',
      sord: 'desc',
      filterType: [],
      showTagDetail: false,
      valueTag: {},
      dataSource: [],
      showBatchDelDialog: false,
      delModelTags: [],
      delOtherTags: [],
    };
  }

  componentDidMount() {
    this.props.onRef(this);
    $('#sortable')
      .sortable({
        stop: (event) => {
          let names = [];
          const lis = event.target.children;
          for (var i = 0; i < lis.length; i++) {
            names.push(lis[i].dataset.name);
          }
          const data = {
            dimension: this.state.selected_dimension.dimensionKey,
            tags: names,
          };
          this.props.set_tag_sequence(data);
        },
      })
      .disableSelection();
    $('#sortable').sortable('disable');
    this.getProcessingTags();
    this.props.getDeal();
  }

  componentWillReceiveProps(nextProps) {
    if (nextProps.selected_dimension !== this.props.selected_dimension) {
      this.setState({
        selected_dimension: nextProps.selected_dimension,
        filter: '',
        current: 1,
        showTagDetail: false,
      });
      this.getProcessingTags();
    }
    if (nextProps.dimensions) {
      this.setState({
        nodes: this.setNodes(nextProps.dimensions, null),
      });
    }
    if (nextProps.rules != this.props.rules) {
      this.setState({});
    }
  }

  componentDidUpdate() {
    if (this.props.tags_sortable) {
      $('#sortable').sortable('enable');
    } else {
      $('#sortable').sortable('disable');
    }
  }

  getProcessingTags = () => {
    this.setState({ loading: true });
    TagService.processingTags()
      .done((json) => {
        const tagNames = json.tagIds;
        if (tagNames.length > 0) {
          const rows = tagNames.map((name) => {
            return { name: name, status: 'start' };
          });
          this.setState({ processingIds: rows }, () => {
            this.checkProcessingTags();
          });
        }
      })
      .always(() => this.setState({ loading: false }));
  };

  setNodes = (dimensions) => {
    dimensions = dimensions.filter((d) => d.dimensionKey !== 'NA');

    function generateNodes(dimensions, parentKey) {
      let nodes = [];
      dimensions.forEach((d) => {
        if (d.parentKey === parentKey) {
          const { id, name, dimensionKey, parentKey } = d;
          let node = {
            id,
            name,
            dimensionKey,
            parentKey,
            key: dimensionKey,
            value: dimensionKey,
            title: name,
          };
          node.children = generateNodes(dimensions, d.dimensionKey);
          nodes.push(node);
        }
      });
      return nodes;
    }

    let nodes = [];
    dimensions.map((d) => {
      if (d.parentKey == 'NA' || d.parentKey === 'all') {
        const { id, name, dimensionKey, parentKey } = d;
        let node = {
          id,
          name,
          dimensionKey,
          parentKey,
          key: dimensionKey,
          value: dimensionKey,
          title: name,
        };
        node.children = generateNodes(dimensions, node.dimensionKey);
        nodes.push(node);
      }
    });
    return nodes;
  };

  showCreateTags = (key) => {
    const dialog = {};
    if (key === 'staticTags') {
      dialog.type = Dialog.CREATE_STATIC_TAGS;
    } else if (key === 'ruleTags') {
      dialog.type = Dialog.CREATE_RULE_TAGS;
    } else {
      dialog.type = Dialog.CREATE_THIRD_TAGS;
    }
    this.setState({ showDialog: dialog });
  };

  batchDelete = () => {
    const { tags, rules, tags_access } = this.props;
    const { selectedRowKeys } = this.state;
    const dataSource = [],
      delModelTags = [],
      delOtherTags = [];
    selectedRowKeys.map((key) => {
      const item = tags.find((tag) => tag.idStr === key);
      if (item) {
        dataSource.push({
          name: item.name,
          count: item.count,
        });
        const obj = rules.find((r) => r.ruleId === item.ruleId) || {};
        const modelId = obj.id;
        if (modelId) {
          delModelTags.push(modelId);
        } else {
          delOtherTags.push(key);
        }
      }
    });
    var selectedTags = selectedRowKeys.filter(key => tags.find((tag) => tag.idStr === key));
    if (tags_access && (
      selectedTags.some(
        key => tags_access[
          tags.find((tag) => tag.idStr === key).name
        ] == 'read'
      )
    )) {
      Modal.warning({
        content: "选中的对象中包含您没有权限删除的对象。"
      });
      return;
    }
    this.setState({
      showBatchDelDialog: true,
      delModelTags,
      delOtherTags,
      dataSource,
    });
  };
  onOK = () => {
    const { delete_tags } = this.props;
    const {
      selectedRowKeys,
      delModelTags,
      delOtherTags,
      selected_dimension,
      processingIds,
      filterType,
      valueAble,
    } = this.state;
    const pi = selectedRowKeys.find((key) => {
      return processingIds.find((pi) => pi.id === key);
    });
    if (pi) {
      return message.error('标签正在计算，无法删除');
    }
    if (delModelTags.length > 0) {
      Promise.all(delModelTags.map((tag) => TagService.deleteModelRule(tag))).catch((err) =>
        message.error('模型标签删除失败')
      );
    }
    delete_tags(delOtherTags, {
      dimension: selected_dimension.dimensionKey,
      q: null,
      sidx: null,
      sord: null,
      filterType: filterType.join(','),
      valueAble,
    });
    this.setState({ showBatchDelDialog: false });
  };
  onDelete = (record) => {
    this.setState({
      delete_record: record,
      delete_visible: true,
      delete_count: record.count,
      delete_label: record.label,
      delete_id: record.idStr,
    });
  };
  onCopy = (record) => {
    const dialog = {
      type: Dialog.COPY_RULE_TAGS,
      data: { ...record, name: `复制_${record.label}`, dimensions: this.state.nodes },
    };
    this.setState({ showDialog: dialog });
  };
  onDeleteOnfirm = () => {
    const { rules, fetch_tags, delete_tags } = this.props;
    const {
      delete_id,
      delete_record,
      filterType,
      valueAble,
      selected_dimension,
      processingIds,
      delete_label,
    } = this.state;
    const obj = rules.find((r) => r.ruleId === delete_record.ruleId) || {};
    const modelId = obj.id;
    if (modelId) {
      TagService.deleteModelRule(modelId)
        .then((res) => {
          if (!res.error) {
            this.setState(
              { delete_visible: false },
              fetch_tags(
                selected_dimension.dimensionKey,
                1,
                null,
                null,
                null,
                filterType.join(','),
                valueAble
              )
            );
            message.success('删除成功');
          } else {
            message.error('删除失败');
          }
        })
        .fail((err) => {
          message.error('删除失败');
        });
    } else {
      const pi = processingIds.find((pi) => pi.name === delete_label);
      if (pi) {
        return message.error('标签正在计算，无法删除');
      }
      delete_tags([delete_id], {
        dimension: selected_dimension.dimensionKey,
        q: null,
        sidx: null,
        sord: null,
        filterType: filterType.join(','),
        valueAble,
      });
    }
  };
  updateTagByRecord = (record) => {
    let dialog = {};
    if (record.category === 'rule_tag') {
      dialog = {
        type: Dialog.UPDATE_RULE_TAGS,
        data: { tagId: record.idStr, name: record.label },
      };
    } else if (record.category === 'model_tag') {
      TagService.getModelByName(record.label).then((res) => {
        window.open(`${urls.model_tag}#/query=${JSON.stringify(res)}`, '_blank');
      });
    } else {
      dialog = {
        type: Dialog.UPDATE_STATIC_TAGS,
        data: { tagId: record.idStr, name: record.label },
      };
    }
    this.setState({ showDialog: dialog });
  };

  filterChange = (filter) => {
    this.setState({ filter, current: 1 }, this.updateTags);
  };

  updateTags = () => {
    const {
      selected_dimension,
      current,
      sidx,
      sord,
      filterType = [],
      valueAble,
      filter,
    } = this.state;
    this.props.fetch_tags(
      selected_dimension.dimensionKey,
      current,
      filter,
      sidx,
      sord,
      filterType.join(','),
      valueAble
    );
  };

  move_to_group = (selectedKeys) => {
    if (selectedKeys.length) {
      const dimensionKey = selectedKeys[0];
      let idList = this.state.selectedRowKeys;
      this.props.move_to_groups(idList, dimensionKey);
      this.setState({
        selectedNodeKeys: [],
        selectedRowKeys: [],
      });
    }
  };

  reCalc = (tagId, tagName) => {
    const pids = this.state.processingIds;
    if (pids.length >= 5) {
      return message.warning('最多同时计算5个标签！');
    }
    const newIds = [...pids, { id: tagId, name: tagName, status: 'start' }];
    this.setState({ processingIds: newIds }, () => {
      TagService.processTag(tagId)
        .fail(() => {
          message.error('重新计算标签失败！');
        })
        .done(() => {
          if (window.tag_timer) {
            clearTimeout(window.tag_timer);
          }
          setTimeout(this.checkProcessingTags, 2000);
        });
    });
  };

  checkProcessingTags = () => {
    TagService.processingTags().done((json) => {
      const processingIds = this.state.processingIds;
      const tagNames = json.tagIds;
      let processIds = [];

      let updates = [];
      processingIds.forEach((pi) => {
        if (pi.status === 'start' || tagNames.find((name) => pi.name === name)) {
          pi.status = 'process';
          processIds.push(pi);
        } else {
          updates.push(pi);
        }
      });
      this.setState({ processingIds: processIds });
      if (updates.length > 0) {
        Promise.all(updates.map((x) => TagService.getByKey(encodeURIComponent(x.name)))).then(
          (updatedRows) => {
            if (updatedRows.length > 0) {
              const tagIds = updatedRows.map((x) => x.idStr);
              TagService.getCustomerCountByTags(tagIds).then((countMap) => {
                updatedRows.forEach((x) => {
                  const data = {
                    id: x.idStr,
                    count: countMap[x.idStr] || 0,
                    lastUpdated: x.lastUpdated,
                  };
                  this.props.tagUpdate(data);
                });
              });
            }
          }
        );
      }
      if (processIds.length > 0 || tagNames.length > 0) {
        if (window.tag_timer) {
          clearTimeout(window.tag_timer);
        }
        window.tag_timer = setTimeout(this.checkProcessingTags, 3000);
      }
    });
  };

  handleEditStatic = (dialog) => {
    let name = this.state.tagName;
    const nameReg = /^[^!\@\$#%^&*+|/\\{}\[\]:;?<>`\'\"\=,]+$/;
    if (!name || !name.trim().length) {
      return message.warn('标签名称不能为空');
    }
    if (!nameReg.test(name)) {
      return message.warn('标签名称存在特殊符号');
    }
    const data = {
      id: dialog.data.tagId,
      name: name,
    };
    TagService.updateTagAndRule(data)
      .done((res) => {
        if (res.error) {
          message.error(res.error.message);
        } else {
          message.success('修改标签成功');
          this.setState({ current: 1 }, this.updateTags);
        }
        this.setState({ showDialog: null });
      })
      .fail(() => {
        message.error('修改标签出现异常');
      });
  };

  onChangeTagName = (e) => this.setState({ tagName: e.target.value });

  renderDialog = (dialog) => {
    switch (dialog.type) {
      case Dialog.CREATE_STATIC_TAGS:
        return <CreateTags onCancel={this.closeDialog} />;
      case Dialog.CREATE_RULE_TAGS:
        return (
          <TagRename
            reCalc={this.reCalc}
            onCancel={this.closeDialog}
            type={'create'}
            onUpdate={this.updateTags}
          />
        );
      case Dialog.UPDATE_STATIC_TAGS:
        return (
          <Modal
            // wrapClassName="static-edit-modal"
            title="编辑标签"
            visible={true}
            onOk={() => this.handleEditStatic(dialog)}
            onCancel={() => this.setState({ showDialog: null })}
            closable
          >
            <Form
              layout="horizontal"
              className="ant-form-middle"
              labelCol={{ span: 4 }}
              wrapperCol={{ span: 20 }}
            >
              <Form.Item label="标签名称">
                <Input defaultValue={dialog.data.name} onChange={this.onChangeTagName} />
              </Form.Item>
            </Form>
          </Modal>
        );
      case Dialog.UPDATE_RULE_TAGS:
        return (
          <TagRename
            {...dialog.data}
            reCalc={this.reCalc}
            onCancel={this.closeDialog}
            setCurrent={() => this.setState({ current: 1 })}
            onUpdate={this.updateTags}
            type={'edit'}
          />
        );
      case Dialog.COPY_RULE_TAGS:
        return (
          <TagRename
            {...dialog.data}
            reCalc={this.reCalc}
            onCancel={this.closeDialog}
            type={'copy'}
            onUpdate={this.updateTags}
          />
        );
    }
  };

  closeDialog = () => this.setState({ showDialog: null });

  onChangeSelectedRowKeys = (selectedRowKeys, selectedRows) => {
    this.setState({ selectedRowKeys });

    this.props.tags_selected(selectedRowKeys);
  };
  handleChange = (pagination, filters, sorter) => {
    const { filter } = this.state;
    const sidx = sorter.columnKey;
    const sord = sorter.order && (sorter.order.includes('desc') ? 'desc' : 'asc');
    const valueAble =
      filters.valueAble && (filters.valueAble.length > 1 ? undefined : filters.valueAble[0]);
    this.setState(
      {
        sidx,
        sord,
        current: pagination.current,
        filterType: filters.filterType || [],
        valueAble,
      },
      this.getProcessingTags
    );
    this.props.fetch_tags(
      this.state.selected_dimension.dimensionKey,
      pagination.current,
      filter,
      sidx,
      sord,
      filters.filterType.join(','),
      valueAble
    );
  };

  getColumns = () => {
    const { sidx, sord: sortOrder, filterType = [] } = this.state;
    const sord = sortOrder && (sortOrder.startsWith('desc') ? 'descend' : 'ascend');

    const filters = [
      { text: '静态标签', value: 'static' },
      { text: '模型标签', value: 'model_day,model_week,model_month,model_year' },
      { text: '外部标签', value: 'external_tag' },
      {
        text: '智能标签',
        value: 'rule',
        children: [
          {
            text: '全部',
            value: 'rule_day,rule_week,rule_month,rule_year',
          },
          {
            text: '按天',
            value: 'rule_day',
          },
          {
            text: '按周',
            value: 'rule_week',
          },
          {
            text: '按月',
            value: 'rule_month',
          },
          {
            text: '按年',
            value: 'rule_year',
          },
        ],
      },
    ];

    const typeFilters = [
      { text: '值标签', value: true },
      { text: '普通标签', value: false },
    ];

    return [
      {
        title: '标签名称',
        width: '30%',
        dataIndex: 'label',
        key: 'label',
        render: (text, item) => {
          let filters = (
            <span>
              标签规则：尚未指定（<a onClick={() => this.updateTagById(item.id)}>去指定</a>）
            </span>
          );
          if (item.category === 'rule_tag' && item.ruleInfo) {
            /*有内容 */
            let definition = item.ruleInfo.definition;
            if (item.ruleInfo.type === 'event_window') {
              let message = '';
              if (
                'membership_draw_coupon' === definition.preEvent &&
                'membership_redeem_coupon' === definition.postEvent
              ) {
                message = '用券率 = 该客户核销卡券次数 / 领券事件次数';
              }
              if (
                'sms_delivered' === definition.preEvent &&
                'click_link_in_sms' === definition.postEvent
              ) {
                message = '短信链接点击率 = 客户点击短信链接次数 / 收到短信次数';
              }
              filters = <Alert message={message} type="info" showIcon />;
            } else {
              filters = (
                <div>
                  <FilterShowBoard filters={definition} />
                  <EventLineFilterBoard filters={definition} />
                </div>
              );
            }
          }

          let tagUi = 'cl-tag cl-tag-static';
          if (item.category === 'model_tag') {
            tagUi = 'cl-tag cl-tag-model';
          } else if (item.valueAble) {
            tagUi = 'cl-tag cl-tag-external';
          }
          return (
            <div className="tag-rule">
              <div className="item">
                {item.category === 'rule_tag' && item.type !== 'n' && (
                  <Popover content={filters} trigger="click">
                    <Tag className="cl-tag cl-tag-smart" title={text}>{text}</Tag>
                  </Popover>
                )}
                {item.category === 'rule_tag' && item.type === 'n' && (
                  <Popover content={filters} trigger="click">
                    <Tag className="tagTypeN" title={text}>
                      <Icon type="cl:tijiaochenggong" style={{ paddingRight: '6px' }} />
                      {text}
                    </Tag>
                  </Popover>
                )}
                {item.category !== 'rule_tag' && (
                  <Tag
                    className={tagUi}
                    title={text}
                    onClick={
                      item.valueAble
                        ? () => window.open(`${urls.tag_value_detail}?${item.idStr}`, '_blank')
                        : null
                    }
                  >
                    {text}
                  </Tag>
                )}
              </div>
            </div>
          );
        },
      },
      {
        title: '分类',
        width: '10%',
        dataIndex: 'valueAble',
        key: 'valueAble',
        filters: typeFilters,
        render: (txt) => <span>{txt ? '值标签' : '普通标签'}</span>,
      },
      {
        title: '标签类型',
        width: '15%',
        dataIndex: 'type',
        key: 'filterType',
        filters: filters,
        filteredValue: filterType,
        render: (text, item) => {
          return (
            <div>
              <div>{typeTags[item.category]}</div>
              {item.category === 'rule_tag' && (
                <span style={{ color: '#999999' }}>
                  ({item.intervalDescription ? item.intervalDescription : '每天'}重算)
                </span>
              )}
              {item.category === 'model_tag' && (
                <span style={{ color: '#999999' }}>{item.intervalDescription}</span>
              )}
            </div>
          );
        },
      },
      {
        title: '标记人数',
        width: '15%',
        dataIndex: 'count',
        key: 'count',
        sorter: (a, b) => Number(a.count) - Number(b.count),
        sortOrder: sidx === 'count' && sord,
        render: (value, item) => {
          const { valueAble, label, valueType, category } = item;
          const getFilter = () => {
            const filters = {
              version: 2,
              logicalOperator: 'and',
              subFilters: [
                {
                  logicalOperator: 'and',
                  conditions: [
                    {
                      category: 'tag',
                      property: valueAble ? 'value_tag' : 'tag',
                      parameter: {
                        differentList: !valueAble ? true : undefined,
                        operator: valueAble ? 'not_empty' : 'one_of',
                        value: !valueAble ? encodeURIComponent(label) : '',
                      },
                      constraint: valueAble
                        ? {
                            tagId: item.idStr,
                          }
                        : {},
                      property_type: valueAble ? valueType : '',

                      display: {
                        category: 'tags',
                      },
                    },
                  ],
                },
              ],
            };
            const parameter = filters.subFilters[0].conditions[0].parameter;
            if (
              category === 'rule_tag' ||
              category === 'external_tag' ||
              category === 'model_tag'
            ) {
              parameter.value = undefined;
              parameter.value2 = encodeURIComponent(label);
            }
            return filters;
          };
          const url = `${urls.customer}?query=${JSON.stringify(getFilter())}`;
          let count = (
            <a target="_blank" href={url} style={{ fontSize: '13px' }}>
              {item.count}
            </a>
          );
          const pi = this.state.processingIds.find((pi) => pi.name === item.label);
          let calc = null;
          if (
            (item.category === 'rule_tag' && !_.isEmpty(item.ruleInfo)) ||
            (item.type && item.type.indexOf('model_score_') > -1)
          ) {
            if (pi) {
              calc = (
                <span style={{ color: '#f8ac59' }}>
                  <Icon type="clock-circle" />
                  &nbsp;
                </span>
              );
              count = <Spin size="small" />;
            } else {
              calc = (
                <a onClick={() => this.reCalc(item.idStr, item.label)}>
                  {item.category === 'rule_tag' && (
                    <span>
                      <Icon type="reload" />
                      &nbsp;
                    </span>
                  )}
                </a>
              );
            }
          }
          return (
            <div data-name={item.label} key={item.id}>
              <div className="tag-rule">
                <div className="item">{count}</div>
                <div className="item item-icon">{calc}</div>
              </div>
            </div>
          );
        },
      },
      {
        title: '创建时间/最后更新时间',
        width: '20%',
        dataIndex: 'dateCreated',
        key: 'dateCreated',
        render: (text, item) => {
          return (
            <div>
              创建于{moment(text).format('YYYY-MM-DD HH:mm:ss')}
              <br />
              更新于{moment(item.lastUpdated).format('YYYY-MM-DD HH:mm:ss')}
            </div>
          );
        },
      },
      {
        title: '操作',
        width: '10%',
        dataIndex: 'operation',
        key: 'operation',
        render: (text, record) => {
          const { editable, tags_access } = this.props;
          const buttons = [
            record.category === 'rule_tag' && {
              text: '复制',
              icon: 'copy',
              onClick: () => this.onCopy(record),
              disabled: !record.editable || !editable,
            },
            {
              text:
                (record.category === 'rule_tag' &&
                  !_.isEmpty(record.ruleInfo) &&
                  record.type === 'n') ||
                !record.editable
                  ? ''
                  : '编辑',
              icon: 'edit',
              onClick: () => this.updateTagByRecord(record),
              disabled:
                record.category === 'external_tag' ||
                (record.category === 'rule_tag' &&
                  !_.isEmpty(record.ruleInfo) &&
                  record.type === 'n') ||
                !record.editable ||
                !editable ||
                tags_access?.[record.name] == 'read',
            },
            {
              text: '删除',
              icon: 'delete',
              danger: true,
              onClick: () => this.onDelete(record),
              disabled: !editable || tags_access?.[record.name] == 'read',
              popUp: {
                title: (
                  <div>
                    是否确认删除该客户标签，删除后无法恢复
                    <div>标签名称：{this.state.delete_label}</div>
                    <p>标记人数：{this.state.delete_count}</p>
                  </div>
                ),
                onConfirm: () => this.onDeleteOnfirm(this.state.delete_id),
                destroyTooltipOnHide: true,
              },
            },
          ];
          return <Table.TableButton buttons={buttons} />;
        },
      },
    ];
  };

  showTagValue = (record) => {
    this.setState({ showTagDetail: true, valueTag: record });
  };

  switchTabHandle = (e) => this.setState({ tabValue: e });

  render() {
    const { selected_dimension, tags, tags_count, editable, orderDeal, selected_tags } = this.props;
    const {
      showDialog,
      selectedRowKeys,
      loading,
      current,
      nodes,
      selectedNodeKeys,
      tabValue,
      showTagDetail,
      valueTag,
      dataSource,
      showBatchDelDialog,
    } = this.state;
    const dataTags = tags.filter((tag) => !tag.deleting);
    const loopNode = (nodes) =>
      nodes.map((node) => {
        const { name, dimensionKey, children } = node;
        if (node.children.length > 0) {
          return (
            <Tree.TreeNode title={name} key={dimensionKey}>
              {loopNode(children)}
            </Tree.TreeNode>
          );
        }
        return <Tree.TreeNode title={name} key={dimensionKey} />;
      });
    const groupMenu = (
      <div id="groupPanel" style={{ maxHeight: '500px', overflowY: 'auto' }}>
        <Tree onSelect={this.move_to_group} selectedKeys={selectedNodeKeys} defaultExpandAll={true}>
          {nodes.map((node) => {
            const { name, dimensionKey, children } = node;
            return (
              <Tree.TreeNode key={dimensionKey} title={name}>
                {children.length > 0 && loopNode(children)}
              </Tree.TreeNode>
            );
          })}
        </Tree>
      </div>
    );

    return (
      <Spin spinning={loading}>
        {!showTagDetail && (
          <Tabs
            type="card"
            defaultActiveKey={tabValue}
            onChange={this.switchTabHandle}
            className="cl-tabs-page-level"
          >
            <Tabs.TabPane key="tagList" tab="标签列表">
              <Table
                rowSelection={{
                  selectedRowKeys: selected_tags,
                  onChange: this.onChangeSelectedRowKeys,
                  rowActions: [
                    <Dropdown overlay={groupMenu} trigger={['click']} placement="bottomCenter">
                      <Button type="link" icon="down" disabled={selectedRowKeys.length === 0}>
                        移到分组
                      </Button>
                    </Dropdown>,
                    <Button
                      onClick={this.batchDelete}
                      type="link"
                      icon="delete"
                      disabled={selectedRowKeys.length === 0 || !editable}
                    >
                      批量删除
                    </Button>,
                  ],
                }}
                tableActions={this.props.right_buttons}
                searchOptions={{
                  placeholder: '搜索标签',
                  onSearch: this.filterChange,
                }}
                rowKey={(record) => record.idStr}
                columns={this.getColumns()}
                dataSource={dataTags}
                pagination={{
                  current: current,
                  pageSize: 20,
                  showTotal: (total, range) => `${range[0]} - ${range[1]}条记录，共${total}条`,
                  total: tags_count,
                }}
                onChange={this.handleChange}
              />
            </Tabs.TabPane>
            <Tabs.TabPane key="tagStat" tab="标签统计">
              <TagStat tags={tags} selected_dimension={selected_dimension} />
            </Tabs.TabPane>
          </Tabs>
        )}
        {showTagDetail && (
          <TagValueDetail
            valueTag={valueTag}
            onReturn={() => this.setState({ showTagDetail: false })}
            orderDeal={orderDeal}
          />
        )}
        {showDialog && this.renderDialog(showDialog)}
        {showBatchDelDialog && (
          <Modal
            title="批量删除"
            visible
            closable
            onCancel={() => {
              this.setState({ showBatchDelDialog: false });
            }}
            onOk={this.onOK}
          >
            <Table
              style={{ margin: '20px 0 0 0' }}
              columns={[
                { title: '标签名称', dataIndex: 'name' },
                { title: '标记人数', dataIndex: 'count' },
              ]}
              dataSource={dataSource}
            />
          </Modal>
        )}
      </Spin>
    );
  }
}

function mapStateToProps(state) {
  const {
    selected_dimension,
    selected_tags,
    dimensions,
    tags,
    tags_count,
    tags_access,
    tags_sortable,
    loading,
    orderDeal,
  } = state;
  return {
    selected_dimension,
    selected_tags,
    dimensions,
    tags,
    tags_count,
    tags_access,
    tags_sortable,
    loading,
    orderDeal,
  };
}

const mapDispatchToProps = (dispatch, ownProps) => {
  return {
    tags_selected: (tags) => {
      dispatch(selected_tags(tags));
    },
    move_to_groups: (tag_ids, dimensionKey) => {
      dispatch(move_tages_to_group(tag_ids, dimensionKey));
    },
    delete_tags: (tag_ids, query) => {
      dispatch(delete_tags(tag_ids, query));
    },
    set_tag_sequence: (data) => {
      dispatch(set_tag_sequence(data));
    },
    tagUpdate: (data) => {
      dispatch(tag_update(data));
    },
    removeTagRule: (tagId) => {
      dispatch(removeTagRule(tagId));
    },
    refreshTags: () => {
      dispatch(refreshTags());
    },
    fetch_tags: (dimension, page, q, sidx, sord, filterType, valueAble) =>
      dispatch(fetch_tags(dimension, page, q, sidx, sord, filterType, valueAble)),
    getDeal: () => dispatch(getDeal()),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(TagTable);
