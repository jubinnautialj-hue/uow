import React, { Component } from 'react';
import { Input, Radio, message, Row, Col } from '@convertlab/c-design';
import { Modal, Select, IconButton } from '@convertlab/uilib';
import { Form, Button } from '@convertlab/c-design';
import CampaignSelector from '../../../email/components/template/CampaignSelector';
import { ComputeCircle, computeUtil as Util, FilterDeptsAlert } from '@convertlab/ui-common';
var Filters = require('@convertlab/ui-common').filter.Filters;
var ListService = require('@convertlab/ui-common').service.meta.list;
const TextArea = Input.TextArea;
export default class SaveGroupDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      isStatic: false,
      action: 'view',
      name: '',
      groupId: '',
      groupName: '',
      groups: [],
      loading: false,
      isManualCalc: false,
    };
  }

  componentDidMount() {
    this.onSearchGroup();
  }

  onSave = () => {
    const { filters, onClose } = this.props;
    const { isStatic, name, groupId, description, isManualCalc } = this.state;

    if (isStatic) {
      const task_data = {
        listId: groupId,
        criteria: filters,
        taskType: 'copy_to',
        taskDef: {
          listId: groupId,
        },
      };

      ListService.createBatchTask(task_data)
        .then((data) => {
          // message.success('将当前满足条件的客户加入静态群组的任务已启动，请稍候查看结果。', 4);
          onClose();
        })
        .fail(() => {
          message.error('将当前满足条件的客户加入静态群组的任务创建失败');
        });
    } else {
      const saveData = {
        isStatic: false,
        name: name,
        filters,
        rows: 20,
        description,
        intervalType: 'manual',
        intervalDescription: '手动',
      };
      if (!isManualCalc) {
        const circles = this.circle?.onConfirm();

        if (!circles || (circles && circles.num < 1)) {
          return;
        }

        const { intervalType, intervalValue } = Util.dealCircles(circles);
        saveData.intervalType = intervalType;
        saveData.intervalValue = intervalValue;
        saveData.intervalDescription = circles.startStepName[0];
      }
      ListService.checkName(name).then((data) => {
        if (data.success) {
          ListService.create(saveData)
            .then((list) => {
              if (this.campaignSelector && this.campaignSelector.saveCampaign) {
                this.campaignSelector.saveCampaign(list.idStr).then(() => {
                  message.success('成功创建群组并且成功关联营销活动...');
                  onClose();
                });
              } else {
                message.success('智能群组保存成功');
                onClose();
              }
            })
            .catch((err) => message.error('Sorry, 保存失败,请联系管理员。'));
        } else {
          return message.error('该群组名称已存在');
        }
      });
    }
    return true;
  };

  onChangeName = (e) => this.setState({ name: e.target.value });

  onChangeGroupName = (e) => this.setState({ groupName: e.target.value });

  onChangeGroupType = (e) => this.setState({ isStatic: e.target.value });

  onSearchGroup = (q) => {
    if (this.timeout) {
      clearTimeout(this.timeout);
      this.timeout = null;
    }

    this.timeout = setTimeout(() => {
      this.setState({ loading: true });
      ListService.query({ q }).then((result) => {
        const groupMap = {};
        const groups = [];
        result.rows
          .filter((f) => f.isStatic)
          .concat(this.state.groups)
          .map((r) => {
            if (!groupMap[r.id]) {
              groupMap[r.id] = r;
              groups.push(r);
            }
          });

        this.setState({ groups, loading: false });
      });
    }, 300);
  };

  onChangeGroupId = (groupId) => {
    this.setState({ groupId });
  };

  onCreate = () => {
    this.setState({ action: 'new' });
  };

  onSaveStaticGroup = () => {
    const { groupName } = this.state;
    this.setState({ confirmLoading: true });

    ListService.checkName(groupName)
      .then((res) => {
        if (!res.success) {
          message.error('群组名称已经存在，请重新指定');
          this.setState({ confirmLoading: false });
          throw new Error();
        } else {
          return '';
        }
      })
      .then((result) => {
        return ListService.create({
          folderId: '',
          name: groupName,
          isStatic: true,
        });
      })
      .then((group) => {
        message.success('新建静态群组成功');
        this.onSearchGroup();
        this.setState({ action: 'view', groupName: '', groupId: group.id });
      })
      .fail((err) => {
        this.setState({ confirmLoading: false });
        err.message && message.error(err.message, 4);
      });
  };

  render() {
    const { title, onClose } = this.props;
    const {
      isStatic,
      name,
      groupId,
      groupName,
      groups,
      loading,
      action,
      isManualCalc,
    } = this.state;
    const okDisabled =
      (!isStatic && (!name || !name.trim())) ||
      (isStatic && (action == 'new' || (action == 'view' && !groupId)));
    return (
      <Modal
        width={900}
        title={title}
        onOk={this.onSave}
        okText="保存"
        onCancel={onClose}
        cancelText="取消"
        maskClosable={false}
        okDisabled={okDisabled}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label="群组类型">
            <Radio.Group value={isStatic} onChange={this.onChangeGroupType}>
              <Radio value={false}>智能群组</Radio>
              <Radio value={true}>静态群组</Radio>
            </Radio.Group>
          </Form.Item>
          <Form.Item label={' '}>
            {!isStatic ? (
              <div style={{ color: '#9a9a9a' }}>客户一旦满足该筛选条件，就将自动加入该群组</div>
            ) : (
              <div style={{ color: '#9a9a9a' }}>
                仅将当前满足条件的客户加入群组，后续其他客户满
                <br />
                足该筛选条件不会自动加入群组
              </div>
            )}
          </Form.Item>
          {!isStatic && (
            <>
              <Form.Item label="群组名称">
                <Input
                  value={name}
                  onChange={this.onChangeName}
                  placeholder="群组名称"
                  maxLength={60}
                />
              </Form.Item>
              <Form.Item label="群组描述">
                <TextArea
                  maxLength={300}
                  onChange={(e) => this.setState({ description: e.target.value })}
                  rows={4}
                />
              </Form.Item>
              <Form.Item label="关联营销活动" className="cl-form-item-first-line-input">
                <CampaignSelector
                  contentType="list"
                  ref={(node) => (this.campaignSelector = node)}
                />
              </Form.Item>
              <Form.Item
                label="计算周期"
                required
                labelLineHeight="35px"
                help={
                  isManualCalc
                    ? '不会定期重算，之后要获取满足规则的客户，需要手动点击重新计算'
                    : '根据下面设定的周期，群组会重新计算满足规则的客户'
                }
              >
                <Radio.Group
                  value={isManualCalc}
                  onChange={(e) => this.setState({ isManualCalc: e.target.value })}
                >
                  <Radio.Button value={true}>手动重算</Radio.Button>
                  <Radio.Button value={false}>定期重算</Radio.Button>
                </Radio.Group>
              </Form.Item>
              {!isManualCalc && (
                <Form.Item label=" ">
                  <ComputeCircle
                    titleSpan={4}
                    ref={(node) => (this.circle = node)}
                    limitType="list"
                    createMode={true}
                  />
                </Form.Item>
              )}
            </>
          )}
          {isStatic && (
            <Form.Item label="选择群组" className={'cl-form-item-first-line-input'}>
              {/* hack:
                这里的一系列吓人操作请参考：
                https://github.com/ant-design/ant-design/issues/13448#issuecomment-568745189
                https://github.com/ant-design/ant-design/issues/13448#issuecomment-607631189
              */}
              <Select
                // selectRef是uilib/Select上专为这里开的狗洞
                selectRef={(node) => {
                  this.selectRef = node;
                }}
                open={this.state.dropdownOpen}
                value={groupId}
                options={groups}
                loading={loading}
                optionLabelKey="name"
                showSearch
                onSearch={this.onSearchGroup}
                placeholder="请选择客户群组(输入群组名查询)"
                notFoundContent="找不到该群组"
                optionFilterProp="children"
                onChange={this.onChangeGroupId}
                onDropdownVisibleChange={(open) => {
                  if (!this.state.onBlurDisable) {
                    this.setState({ dropdownOpen: open });
                  }
                }}
                dropdownRender={(menu) => (
                  <div className="ant-select-extend">
                    {menu}
                    <div
                      onMouseEnter={() => {
                        this.setState({ onBlurDisable: true });
                      }}
                      onMouseLeave={() => {
                        this.setState({ onBlurDisable: false });
                      }}
                      className="antd-select-button-outer"
                    >
                      {action == 'view' && (
                        <Button
                          icon="plus-circle"
                          onClick={this.onCreate}
                          block
                        >
                          新建
                        </Button>
                      )}
                      {action == 'new' && (
                        <Row className="antd-select-button-outer-new-item"
                          type="flex"
                          align="middle"
                          style={{ width: '100%', padding: 10 }}
                        >
                          <Col className="antd-select-button-outer-new-item-input-col">
                            <Input
                              value={groupName}
                              onChange={this.onChangeGroupName}
                              placeholder="群组名称"
                              autoFocus
                            />
                          </Col>
                          <Col className="antd-select-button-outer-new-item-buttons-col">
                            <Button
                              type="link"
                              icon="close"
                              danger
                              onClick={() => {
                                this.setState({ action: 'view', groupName: '' });
                                this.setState({ onBlurDisable: false });
                                this.selectRef.rcSelect.inputRef.focus();
                              }}
                            />
                            <Button
                              type="link"
                              icon="check"
                              disabled={!groupName || !groupName.trim()}
                              onClick={() => {
                                this.onSaveStaticGroup();
                                this.setState({ onBlurDisable: false });
                                this.selectRef.rcSelect.inputRef.focus();
                              }}
                            />
                          </Col>
                        </Row>
                      )}
                    </div>
                  </div>
                )}
              />
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
