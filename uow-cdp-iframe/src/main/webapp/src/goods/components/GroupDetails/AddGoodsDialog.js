import React, { Component } from 'react';
import { Row, Col, message, Modal, Alert, Form } from '@convertlab/c-design';
import { GoodsConstraint } from '@convertlab/ui-common';
import { CommodityCategory } from '../../constants';

var Filters = require('@convertlab/ui-common').filter.Filters;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

export default class AddCustomerDialog extends Component {
  constructor(props) {
    super(props);
    this.state = {
      startService: false,
    };
  }

  onConfirm = () => {
    const filters = this.filters.onConfirm();
    if (!filters) return true;

    const props = this.goodsUserSetter.toConstraint();

    if (props.hasError) {
      message.error(props.errors[0].errMsg);
      return true;
    }

    const task_data = {
      listId: this.props.groupId,
      criteria: {
        filters,
        props,
      },
      taskType: 'add_goods',
    };

    this.setState({ startService: true });
    GoodsService.group
      .addGoods(task_data)
      .then((data) => {
        message.success(`添加${GOODS_DISPLAY.name}服务已启动，请稍候查看结果。`, 5);
        this.setState({ startService: false });
        this.props.onClose();
      })
      .catch(() => {
        message.error('创建任务失败');
        this.setState({ startService: false });
      });
    return true;
  };

  render() {
    const {
      filter: { metas, loading },
      onClose,
    } = this.props;
    const { startService } = this.state;

    return (
      <Modal
        title={`添加${GOODS_DISPLAY.name}与客户`}
        confirmLoading={startService}
        okText="确认"
        cancelText="取消"
        onOk={this.onConfirm}
        onCancel={onClose}
        visible={true}
        width={800}
      >
        <Alert
          className="mb20"
          message={
            <div>
              <p>
                • 可以将筛选的{GOODS_DISPLAY.name}
                以及关联的客户一次性加入一个已有的静态群组，或者保存到一个新建的静态群组
              </p>
              <p style={{ marginTop: 5 }}>
                • {GOODS_DISPLAY.name}存在满足以下条件的关联客户时，才会被添加至群组
              </p>
            </div>
          }
        />
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
          <Form.Item label={`选择${GOODS_DISPLAY.name}`}>
            {!loading && (
              <Filters
                ref={(node) => (this.filters = node)}
                categories={CommodityCategory} //第一层
                metas={metas} //第二层
                getFilter={() => ({
                  category: 'goods.prop',
                  property: 'name',
                  parameter: {
                    operator: 'not_empty',
                  },
                })}
              />
            )}
          </Form.Item>
          <Form.Item label={`选择关联客户`}>
            <GoodsConstraint
              name="限制关联的客户"
              ref={(node) => (this.goodsUserSetter = node)}
              propLabelKey="attr"
            />
          </Form.Item>
        </Form>
      </Modal>
    );
  }
}
