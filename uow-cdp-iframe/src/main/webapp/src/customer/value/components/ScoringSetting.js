import { Col, InputNumber, Radio, Row, Table, Layout } from '@convertlab/c-design';
import React from 'react';
const RadioButton = Radio.Button;
const RadioGroup = Radio.Group;
import { urls } from '@convertlab/ui-common';

export default class ScoringSetting extends React.Component {
  constructor(props) {
    super(props);
  }

  onChangeType = (e) => {
    this.props.changeShowType(e.target.value);
  };

  onChangeFator = (value) => {
    this.props.changeFactor(value);
  };

  onEdit = (item) => {
    this.props.selectScoringSettingItem(item);
  };

  getColumns = (isEdit, isWrite) => {
    const { showType = 'props' } = this.props.scoringSettingRecord;
    const labelTitle = showType === 'props' ? '资料字段名称' : '行为事件名称';
    const nameTitle = showType === 'props' ? '资料字段ID' : '行为事件ID';

    let columns = [
      {
        title: labelTitle,
        dataIndex: 'label',
        width: '25%',
        key: 'label',
      },
      {
        title: nameTitle,
        dataIndex: 'name',
        width: '25%',
        key: 'name',
        render: (name) => {
          return <span>{name}</span>;
        },
      },
      {
        title: '规则数',
        dataIndex: 'ruleCount',
        width: '10%',
        key: 'ruleCount',
        render: (text, record) => {
          return <span>{(record.scoreDefinations && record.scoreDefinations.length) || 0}</span>;
        },
      },
      {
        title: '备注',
        dataIndex: 'description',
        width: '25%',
        key: 'description',
      },
      {
        title: '配置规则',
        dataIndex: 'config',
        width: '15%',
        render: (text, record) => {
          return (
            <Table.TableButton
              buttons={[
                {
                  text: isWrite && isEdit ? '配置规则' : '查看规则',
                  onClick: () => this.onEdit(record),
                  icon: 'edit',
                },
              ]}
            />
          );
        },
      },
    ];

    return columns;
  };

  onSave = () => {
    const { scoringSettingRecord, saveScoringSettingRecord } = this.props;
    saveScoringSettingRecord(scoringSettingRecord);
  };

  onApply = () => {
    const { scoringSettingRecord, saveScoringSettingRecord } = this.props;

    saveScoringSettingRecord(scoringSettingRecord, true);
  };

  render() {
    const {
      scoringSettingRecord = {
        showType: 'props',
        showMore: false,
        props: {},
        events: {},
        status: '',
      },
      rights,
    } = this.props;

    const { showMore, showType } = scoringSettingRecord;

    let factor = 0,
      meta = [];

    if (!scoringSettingRecord) {
      return null;
    } else {
      factor = scoringSettingRecord[showType].factor;
      meta = scoringSettingRecord[showType].meta;
    }

    if (meta.length == 0) {
      return null;
    }
    const isEdit = ['draft', 'pending'].indexOf(scoringSettingRecord.status) > -1;
    const editable = rights('settingCenter.customerSetting.write');
    const columns = this.getColumns(isEdit, editable);

    const datas = meta.filter((f) => showMore || f.hidden === false);

    return (
      <div className="ScoringSetting">
        <Row type="flex" justify="end" align="middle" style={{ display: 'none' }}>
          <Col span={14} style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <RadioGroup size="large" onChange={this.onChangeType}>
              <RadioButton checked={showType === 'props'} value="props">
                客户资料
              </RadioButton>
              <RadioButton
                checked={showType === 'events'}
                value="events"
                style={{ display: 'none' }}
              >
                行为事件
              </RadioButton>
            </RadioGroup>
          </Col>

          <Col span={10} style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <div>
              <span>权重:</span>
              <InputNumber
                disabled={!isEdit}
                style={{ width: '60px' }}
                min={0}
                max={10000}
                step={10}
                value={factor}
                onChange={this.onChangeFator}
              />
              %
            </div>
          </Col>
        </Row>

        <Table
          tableActions={[
            editable && {
              text: '设置应用',
              icon: 'setting',
              disabled: !isEdit,
              onClick: this.onApply,
            },
            {
              icon: 'save',
              text: '保存',
              disabled: !isEdit,
              onClick: this.onSave,
            },
            {
              href: `${urls.help}?helpPath=/hc/kb/article/1109480`,
              target: '_blank',
              icon: 'question-circle',
              className: 'cl-help',
              text: '相关说明',
            },
          ]}
          rowKey="name"
          columns={columns}
          dataSource={datas}
          pagination={false}
          footer={() => (
            <a onClick={() => this.props.toggleShowMore()}>{showMore ? '显示常用' : '显示全部'}</a>
          )}
        />
      </div>
    );
  }
}
