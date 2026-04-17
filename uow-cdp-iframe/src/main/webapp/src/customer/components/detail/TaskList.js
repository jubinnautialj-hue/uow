import React, { Component } from 'react';
import TaskTable from '../../../task/TaskTable';
import { DialogTypes, MENU_TYPE } from '../../../task/Constant';
import { service } from '@convertlab/ui-common';
const UserService = service.user.user;
const { CUSTOMER_ALL_TASK, CUSTOMER_TASK } = MENU_TYPE;

export default class TaskList extends Component {
  componentWillMount() {
    this.state = {
      activeList: CUSTOMER_ALL_TASK,
      total: 0,
    };

    const rights = this.props.rights;
    this.editable = rights('task.write');
    this.creatable = rights('task.create');
    this.deletable = rights('task.delete');
  }

  componentDidMount() {
    UserService.userInfo().then((user) => {
      this.setState({ user });
    });
  }

  toggleTask = () =>
    this.setState({
      activeList: this.state.activeList === CUSTOMER_ALL_TASK ? CUSTOMER_TASK : CUSTOMER_ALL_TASK,
    });

  setTotal = (total) => this.setState({ total });

  render() {
    const { user, activeList, total } = this.state;
    const { id, customerName } = this.props;

    const isAll = activeList === CUSTOMER_ALL_TASK;

    return (
      <TaskTable
        ref={(node) => (this.taskTable = node)}
        activeList={activeList}
        editable={this.editable}
        creatable={this.creatable}
        deletable={this.deletable}
        setTotal={this.setTotal}
        user={user}
        selectable={false}
        customerId={id}
        customerName={customerName}
        columnSetting={{
          hideColumnMap: {
            dateCreated: true,
            customerId: true,
          },
          hideActionMap: {
            edit: true,
            remove: true,
            reAssign: true,
          },
        }}
        renderTitle={[
          this.editable && {
            text: '新建任务',
            icon: 'plus',
            onClick: () => this.taskTable.setState({ dialog: { type: DialogTypes.EDIT } }),
          },
          {
            text: `${isAll ? '隐藏' : '显示'}完成任务`,
            icon: isAll ? ' fa fa-eye-slash' : ' fa fa-eye',
            onClick: this.toggleTask,
          },
        ]}
      />
    );
  }
}
