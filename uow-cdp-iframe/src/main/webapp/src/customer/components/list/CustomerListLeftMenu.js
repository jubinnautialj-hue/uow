/**
 * @author yue on 16/11/3.
 * @fileOverview 客户左侧导航栏。
 */

import * as React from 'react';
import { GroupMenu } from '@convertlab/uilib';
var CustomerService = require('@convertlab/ui-common').service.user.customer;

export default class CustomerListLeftMenu extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      items: this.setItems(props.list),
      selectedFilter: 'all',
    };
  }

  componentWillReceiveProps(nextProps) {
    this.setState({
      items: this.setItems(nextProps.list),
    });
  }

  findCriteria = (id) => this.props.list.find((x) => x.id == id);

  rename = (item, name) => {
    const criteria = this.findCriteria(item.id);

    const id = criteria.id;
    const data = { name, query: criteria.filters, simpleMode: false };

    CustomerService.filter.update(id, { id, criteria: data }).then(this.props.onRefreshList);
    return true;
  };

  remove = (item) => {
    CustomerService.filter.remove(item.id).then(this.props.onRefreshList);
    return true;
  };

  setItems = (list) => {
    const items = [
      {
        id: 'all',
        name: '所有客户',
        editable: false,
      },
    ];

    list.map((x) => {
      items.push({
        id: x.id,
        name: x.name,
        filters: x.filters,
        editable: true,
      });
    });

    return items;
  };

  onSelect = (keys, items) => {
    const key = keys[0];
    if (key === 'all' || key === '0') {
      this.props.onSelect();
    } else {
      const criteria = this.findCriteria(key);
      this.props.onSelect(criteria.filters);
    }
    this.setState({ selectedFilter: key });
  };

  render() {
    const { items, selectedFilter } = this.state;

    return (
      <GroupMenu
        maxLevel={0}
        excludeMap={{ all: true }}
        selectedKeys={[selectedFilter || 'all']}
        searchPlaceholder="搜索过滤器"
        dataKey="id"
        data={items}
        onSelect={this.onSelect}
        onUpdateName={this.rename}
        onDelete={this.remove}
        editable
      />
    );
  }
}
