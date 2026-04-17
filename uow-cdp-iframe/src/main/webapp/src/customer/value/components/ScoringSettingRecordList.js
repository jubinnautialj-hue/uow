import { Button, Menu, message } from '@convertlab/c-design';
import { Collapse } from 'antd';
import moment from 'moment';
import React from 'react';
import ScoringSettingRecordItem from './ScoringSettingRecordItem';
import './ScoringSettingRecordList.less';
const Panel = Collapse.Panel;

export default class ScoringSettingRecordList extends React.Component {
  constructor(props) {
    super(props);
  }

  componentDidMount() {}

  onAdd = () => {
    const {
      rights,
      addScoringSettingRecord,
      scoringSettingDraftRecord,
      scoringSettingRecord,
    } = this.props;
    const isWrite = rights('settingCenter.customerSetting.write');

    if (!isWrite) {
      message.warning('没有新建打分规则的权限');
      return;
    }

    if ('draft' === scoringSettingRecord.status) {
      message.warning('请先保存草稿状态的打分规则');
      return;
    }

    let item = Object.assign({}, scoringSettingDraftRecord, {
      id: 0,
      dateCreated: moment().toISOString(),
      lastUpdated: moment().toISOString(),
    });

    addScoringSettingRecord(item);
    this.onSelect(0);
  };

  onSelect = (id, originId) => {
    const {
      scoringSettingRecordID = 0,
      selectScoringSettingRecordID,
      scoringSettingRecord,
    } = this.props;
    if (id == scoringSettingRecordID) {
      return;
    }
    if ('draft' === scoringSettingRecord.status) {
      message.warning('请先保存草稿状态的打分规则');
      return;
    }

    selectScoringSettingRecordID(id, originId);
  };

  onCopy = (id) => {
    const {
      scoringSettingRecord,
      customerScoreRule,
      selectScoringSettingRecordID,
      scoringSettingDraftRecord,
    } = this.props;

    if ('draft' === scoringSettingRecord.status) {
      message.warning('请先保存草稿状态的打分规则');
      return;
    }

    let originItem = customerScoreRule.list.filter((s) => s.id == id)[0];
    let item = Object.assign({}, originItem, {
      id: 0,
      createdByName: scoringSettingDraftRecord.createdByName,
      dateCreated: moment().toISOString(),
      updatedByName: scoringSettingDraftRecord.updatedByName,
      lastUpdated: moment().toISOString(),
      originId: originItem.id,
      status: 'draft',
    });

    this.props.copyScoringSettingRecord(item);
    selectScoringSettingRecordID(0, originItem.id);
  };

  onDelete = (id) => {
    this.props.deleteScoringSettingRecord(id);
  };

  render() {
    const { rights, scoringSettingRecordID = 0, customerScoreRule } = this.props;

    const list = customerScoreRule.list.sort((a, b) => {
      return moment(b.lastUpdated) - moment(a.lastUpdated);
    });

    const hasDraft = list.filter((f) => f.status == 'draft').length > 0;
    const isWrite = rights('settingCenter.customerSetting.write');
    return (
      <div className="scoring-setting-record-list">
        <Button icon="plus-circle" type="link" disabled={hasDraft} onClick={this.onAdd}>
          新建打分规则
        </Button>
        <Menu selectedKeys={[scoringSettingRecordID + '']} mode="vertical">
          {list
            .filter((f) => f.status === 'active')
            .map((data) => {
              return (
                <Menu.Item key={data.id}>
                  <ScoringSettingRecordItem
                    {...data}
                    scoringSettingRecordID={scoringSettingRecordID}
                    onSelect={this.onSelect}
                    onCopy={this.onCopy}
                    onDelete={this.onDelete}
                    isWrite={isWrite}
                  />
                </Menu.Item>
              );
            })}
        </Menu>
        <Collapse defaultActiveKey={['1']}>
          <Panel header="草稿状态" key="1">
            <Menu selectedKeys={[scoringSettingRecordID + '']} mode="vertical">
              {list
                .filter((f) => f.status !== 'active' && f.status !== 'inactive')
                .map((data) => {
                  return (
                    <Menu.Item key={data.id}>
                      <ScoringSettingRecordItem
                        {...data}
                        scoringSettingRecordID={scoringSettingRecordID}
                        onSelect={this.onSelect}
                        onCopy={this.onCopy}
                        onDelete={this.onDelete}
                        isWrite={isWrite}
                      />
                    </Menu.Item>
                  );
                })}
            </Menu>
          </Panel>
          <Panel header="停止状态" key="2">
            <Menu selectedKeys={[scoringSettingRecordID + '']} mode="vertical">
              {list
                .filter((f) => f.status === 'inactive')
                .slice(0, 5)
                .map((data) => {
                  return (
                    <Menu.Item key={data.id}>
                      <ScoringSettingRecordItem
                        {...data}
                        scoringSettingRecordID={scoringSettingRecordID}
                        onSelect={this.onSelect}
                        onCopy={this.onCopy}
                        onDelete={this.onDelete}
                        isWrite={isWrite}
                      />
                    </Menu.Item>
                  );
                })}
            </Menu>
          </Panel>
        </Collapse>
      </div>
    );
  }
}
