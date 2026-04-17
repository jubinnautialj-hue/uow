import { Button, Badge, Popconfirm, Row } from '@convertlab/c-design';
import moment from 'moment';
import 'moment/locale/zh-cn';
import React from 'react';
moment.locale('zh-cn');

export default class ScoringSettingRecordItem extends React.Component {
  constructor(props) {
    super(props);
  }

  onConfirmDelete = () => this.setState({ isDelete: true });

  onCancelDelete = () => this.setState({ isDelete: false });

  onSelectClick = () => this.props.onSelect(this.props.id, this.props.originId);

  onCopyClick = () => this.props.onCopy(this.props.id);

  onDeleteClick = () => this.props.onDelete(this.props.id);

  render() {
    const { scoringSettingRecordID, id, status, lastUpdated, createdByName, isWrite } = this.props;

    const scoringSettingRecordStates = {
      draft: 'warning', //黄色
      pending: 'warning', //黄色
      applying: 'success', //绿色
      failed: 'error', //红色
      active: 'success', //绿色
      inactive: 'default ', //灰色
    };

    const statusCss = scoringSettingRecordStates[status] || 'default';

    return (
      <Row onClick={this.onSelectClick}>
        <Row type="flex" align="middle" justify="space-between">
          <Badge status={statusCss} text={`打分规则 ${status == 'draft' ? '[草稿]' : ''}`} />
          {isWrite && scoringSettingRecordID == id && (
            <Row>
              {status !== 'draft' && (
                <Button tooltip="复制" icon="copy" type="link" onClick={this.onCopyClick} />
              )}
              {['draft', 'pending', 'inactive'].indexOf(status) > -1 && (
                <Popconfirm
                  placement="top"
                  title="确定删除这个打分规则记录吗？"
                  onConfirm={this.onDeleteClick}
                  onCancel={this.onCancelDelete}
                >
                  <Button
                    tooltip="删除"
                    icon="delete"
                    type="link"
                    danger
                    onClick={this.onConfirmDelete}
                  />
                </Popconfirm>
              )}
            </Row>
          )}
        </Row>
        <Row>{(lastUpdated ? moment(lastUpdated) : moment()).format('YYYY-MM-DD HH:mm:ss')}</Row>
        <Row>{createdByName}</Row>
      </Row>
    );
  }
}
