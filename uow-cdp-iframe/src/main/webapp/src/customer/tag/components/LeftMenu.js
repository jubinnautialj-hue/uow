import './LeftMenu.less';
import React from 'react';
import { connect } from 'react-redux';
import { GroupMenu } from '@convertlab/uilib';
import {
  create_group,
  rename_group,
  delete_group,
  set_tags_sortable,
  selected_dimension,
  selected_tags,
  dimensionDragTo,
} from '../reducers/actions';
class LeftMenu extends React.Component {
  componentWillMount() {
    this.state = {
      selectedKey: 'all',
    };
  }
  onSelectNode = (selectedKeys, dimension) => {
    this.setState({ selectedKey: selectedKeys[0] });
    this.props.fetch_tags(selectedKeys[0]);
    this.props.set_selected_dimension(dimension);
    const ignores = ['全部', '未分组'];
    if (dimension.children.length == 0 && ignores.indexOf(dimension.name) < 0) {
      this.props.set_tags_sortable(true); //可排序
    } else {
      this.props.set_tags_sortable(false);
    }
    this.props.tags_selected([]);
  };

  onCreate = (data) => {
    this.props.create_group(data.name, data.parentKey);
    return true;
  };

  onDelete = (item) => {
    this.props.group_delete(item.id);
    return true;
  };

  onUpdate = (item, name) => {
    this.props.rename_group(item.id, name);
    return true;
  };

  onDropNode = (data) => {
    this.props.dimensionDragTo({
      dropToGap: data.dropToGap,
      fromDimensionKey: data.dragKey,
      toDimensionKey: data.dropKey,
      dropPosition: data.dropPosition,
    });
    return true;
  };

  render() {
    const { dimensions } = this.props;
    return (
      <GroupMenu
        style={{ width: 300 }}
        maxLevel={5}
        dataKey="dimensionKey"
        data={dimensions}
        selectedKeys={[this.state.selectedKey]}
        onSelect={this.onSelectNode}
        draggable={true}
        onDrop={this.onDropNode}
        onUpdateName={this.onUpdate}
        onAddChild={this.onCreate}
        onDelete={this.onDelete}
        editable={true}
      />
    );
  }
}

function mapStateToProps(state) {
  const { selected_dimension, rights } = state;
  return {
    selected_dimension,
    rights,
  };
}

const mapDispatchToProps = (dispatch) => {
  return {
    create_group: (name, parentKey) => dispatch(create_group(name, parentKey)),
    rename_group: (id, name) => dispatch(rename_group(id, name)),
    group_delete: (id) => dispatch(delete_group(id)),
    set_tags_sortable: (sortable) => dispatch(set_tags_sortable(sortable)),
    set_selected_dimension: (dimension) => dispatch(selected_dimension(dimension)),
    tags_selected: (tags) => dispatch(selected_tags(tags)),
    dimensionDragTo: (data) => dispatch(dimensionDragTo(data)),
  };
};

export default connect(mapStateToProps, mapDispatchToProps)(LeftMenu);
