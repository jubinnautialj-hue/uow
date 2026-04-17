import { Card, Tag } from '@convertlab/c-design';
import { service, urls } from '@convertlab/ui-common';
import { Select } from '@convertlab/uilib';
import React, { Component } from 'react';
import ItemListBlock from './ItemListBlock';
const ListService = service.meta.list;

export default class TargetGroup extends Component {
  onDeselect = (value) => {
    const { refreshGroups, groups, id } = this.props;
    const group = groups.find((g) => g.name == value);
    if (group) {
      ListService.removeFromList(id, group.id).then(refreshGroups);
    } else {
      console.log('can not find group: ' + value);
    }
  };

  onSelect = (value) => {
    const member = {
      customerId: this.props.id,
      listId: value,
    };
    ListService.addMember([member]).then(this.props.refreshGroups);
  };

  render() {
    const { staticGroups, disabled, groups } = this.props;

    const staticList = [],
      smartList = [];
    groups.forEach((g) => {
      if (g.isStatic) {
        staticList.push(g.name);
      } else {
        smartList.push(g);
      }
    });

    return (
      <div
        data-step="2"
        data-intro="客户所在的分组（群组），标签以及基本属性信息"
        data-position="right"
        className="target-group"
      >
        <ItemListBlock title="所在智能群组" className="cl-block-smart-group">
          {smartList.map((group) => (
            <a key={group.id} target="_blank" href={urls.customer_group + '#/view/' + group.id}>
              <Tag className="cl-tag-smart-group">{group.name}</Tag>
            </a>
          ))}
        </ItemListBlock>

        <ItemListBlock title="所在静态群组" editable className="cl-block-static-group">
          <Select
            mode="multiple"
            plain
            disabled={disabled}
            searchPlaceholder="搜索"
            placeholder="请输入静态群组搜索"
            filterOption={(input, option) =>
              option.props.children &&
              option.props.children.toLowerCase().indexOf(input.toLowerCase()) >= 0
            }
            showSearch
            optionFilterProp="children"
            notFoundContent="没有找到"
            onDeselect={this.onDeselect}
            onSelect={this.onSelect}
            value={staticList}
            optionLabelKey="name"
            options={staticGroups}
          />
        </ItemListBlock>
      </div>
    );
  }
}
