/**
 * @author yue on 16/12/23.
 * @fileOverview 群组右侧面板
 */

import React, { Component } from 'react';
import { Col, message, Row } from 'antd';
import CustomerList from './CustomerList';
import { Button, Card } from '@convertlab/c-design';
var Filters = require('@convertlab/ui-common').filter.Filters;
var ListService = require('@convertlab/ui-common').service.meta.list;

export default class ViewRightPanelComponent extends Component {
  constructor(props) {
    super(props);

    this.state = {};
  }

  componentDidMount() {
    this.onSearch();
  }

  loadCustomer = () => this.customerTable.loadCustomerByProps();

  onSearch = () => {
    let filters = this.filters.onConfirm();
    if (!filters) {
      return;
    }

    const filter = {
      category: 'list',
      property: '',
      parameter: {
        operator: 'in',
        value: this.props.id,
      },
      constraint: {},
    };

    const condition = {
      conditions: [filter],
      logicalOperator: 'and',
    };

    // 如果原来的条件是 group_a & group_b 就简单的再加一个group, 否则很难处理。
    if (filters.logicalOperator === 'and') {
      filters.subFilters = filters.subFilters.concat(condition);
    } else {
      //TODO
      message.error('条件组之间只支持[且]操作!');
      return;
    }

    this.setState(
      { filters }, 
      this.loadCustomer
    );
  };

  copyToGroup = async (groupId, filters, task) => {
    const task_data = {
      listId: this.props.id,
      criteria: filters,
      taskType: task,
      taskDef: {
        listId: groupId,
      },
    };
    const msg = task === 'move_to' ? '移动' : '复制';
    await ListService.createBatchTask(task_data);
    message.success(`${msg}服务已启动，请稍候查看结果。`);
  };

  showDialog = (dialogType) => {
    const filters = this.filters.onConfirm();
    if (!filters) {
      return;
    }

    // 如果原来的条件是 group_a & group_b 就简单的再加一个group, 否则很难处理。
    if (filters.logicalOperator === 'and') {
      const filter = {
        category: 'list',
        property: '',
        parameter: {
          operator: 'in',
          value: this.props.id,
        },
        constraint: {},
      };

      const condition = {
        conditions: [filter],
        logicalOperator: 'and',
      };

      filters.subFilters = filters.subFilters.concat(condition);
    } else {
      message.error('条件组之间只支持[且]操作!');
      return true;
    }

    const { showDialog, group } = this.props;
    showDialog(dialogType, {
      onOk: async (id, type) => await this.copyToGroup(id, filters, type),
      filters: filters,
      group,
    });
  };

  renderButtons = () => {
    const { group, writable, DIALOG } = this.props;
    // segmentId存在则为cdp群组
    const isCdpGroup = group.segmentId;
    const buttons = [];
    if (group.isStatic && writable && !isCdpGroup) {
      buttons.push({
        onClick: () => this.showDialog(DIALOG.MOVE_OUT),
        text: '移出群组',
      });
    }
    if (writable && !isCdpGroup) {
      buttons.push({
        onClick: () => this.showDialog(DIALOG.COPY_LIST),
        text: '复制到群组',
      });
    }

    buttons.push({
      onClick: this.onSearch,
      text: '查询',
      primary: true,
    });

    return buttons.map((b, index) => (
      <Button key={index} onClick={b.onClick} primary={b.primary}>
        {b.text}
      </Button>
    ));
  };
  render() {
    const { group, writable, DIALOG, router, disableQueryOptimization } = this.props;
    const { filters } = this.state;

    let simpleMode = false;
    if (filters) {
      const { subFilters } = filters;
      simpleMode = subFilters.length === 1;
    }

    return (
      <div className="tg-view-right-panel">
        <Card actions={this.renderButtons()} className={'customer-filter'}>
          <Row className="first-line cl-description">
            * 您可以使用以下条件对该群组进行进一步筛选。
          </Row>
          <Row>
            <Filters minCount={{ conditions: 0 }} ref={(node) => (this.filters = node)} />
          </Row>
        </Card>
        {filters && (
          <CustomerList
            disableQueryOptimization={disableQueryOptimization}
            filters={filters}
            onShowCustomer={(id) => router.push(`/view/${group.id}/${id}`)}
            simpleMode={simpleMode}
            ref={(node) => (this.customerTable = node)}
            loadWithOutFilter={(props) => {
              const { rows, sinceId, select } = props;
              return ListService.quickQuery({
                listId: group.id,
                sinceId,
                rows,
                select,
                isStatic: group.isStatic,
              });
            }}
            loadWithOutFilterGetTotal={() => {
              return ListService.getCounts([group.id]).then((data) => {
                return data[0] ? data[0].count : 0;
              });
            }}
          />
        )}
      </div>
    );
  }
}
