import React, { Component } from 'react';
import {
  Row,
  Input,
  InputNumber,
  DatePicker,
  message,
  Form,
  Divider,
  Spin,
  Modal,
} from '@convertlab/c-design';

var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;
const FormItem = Form.Item;
const formItemLayout = {
  labelCol: {
    xs: { span: 24 },
    sm: { span: 5 },
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 18, offset: 1 },
  },
};

export default class LinkUserDialog extends Component {
  state = {
    goodsId: '',
    userMates: [],
    itemDetail: {},
    loading: false,
  };

  componentDidMount() {
    this.loadData();
  }

  loadData = async () => {
    const { linkUser } = this.props;
    let metas = await GoodsService.getGoodsMetas('user');
    const userMates = metas.rows.filter((item) => item.inDetailView);
    this.setState({ userMates, itemDetail: linkUser });
  };

  saveState = (key, value) => {
    this.setState({ itemDetail: { ...this.state.itemDetail, ...{ [key]: value } } });
  };

  onOk = async () => {
    const { type, customerId, goodsUuid: uuid, onClose, onConfirm, list } = this.props;
    const { userMates = [], itemDetail = {}, goodsId } = this.state;

    const data = [];
    let goodsUuid;

    if (type != 'user') {
      if (!itemDetail['id']) {
        const goodsInfo = await GoodsService.getGoodsDetail(goodsId, {});
        if (!goodsInfo || !goodsInfo['uuid']) {
          message.error(`${GOODS_DISPLAY.name}内部ID不存在，请核对后重试`);
          return false;
        }
        data.push({
          ...itemDetail,
          goodsUuid: goodsInfo['uuid'],
          customerId: customerId,
        });
      } else {
        data.push({
          ...itemDetail,
          id: itemDetail['idStr'],
          customerId: itemDetail['customerIdStr'],
          goodsId: itemDetail['goodsIdStr'],
        });
      }
    } else {
      data.push({
        ...itemDetail,
        id: itemDetail['idStr'],
        customerId: itemDetail['customerIdStr']
          ? itemDetail['customerIdStr']
          : itemDetail['customerId'],
        goodsId: itemDetail['goodsIdStr'],
        goodsUuid: this.props.goodsUuid,
      });
    }

    if (!itemDetail['customerRole']) {
      message.error('角色不能为空');
      return false;
    }

    // if (
    //   list.find((item) => item.customerId === itemDetail['customerId']) &&
    //   type !== 'goods' &&
    //   !itemDetail['id']
    // ) {
    //   message.error('当前客户已关联');
    //   return false;
    // }

    // if (list.find((item) => item.goodsIdStr == goodsId) && type === 'goods' && !itemDetail['id']) {
    //   message.error('当前商品已关联');
    //   return false;
    // }

    let request;

    if (!itemDetail['id']) {
      request = GoodsService.relation.create(data);
    } else {
      request = GoodsService.relation.update(data);
    }
    this.setState({
      confirmLoading: true,
    });
    request
      .then((res) => {
        this.setState({
          confirmLoading: false,
        });
        if (!res.error) {
          if (res.rows.length > 0) {
            message.success('保存关联关系成功');
            onClose && onClose();
            setTimeout(onConfirm, 1000);
          } else {
            message.error('保存关联关系失败');
          }
        } else {
          message.error('保存关联关系失败');
        }
      })
      .catch((err) => {
        this.setState({
          confirmLoading: false,
        });
        message.error('保存关联关系失败');
      });
    //return true;
  };

  render() {
    const { userMates = [], itemDetail, loading, goodsId, confirmLoading } = this.state;
    const { type, goodsUuid, goodsMap = {}, onClose } = this.props;

    const isAdd = !(itemDetail['id'] || '');
    const goodsInfo =
      (itemDetail['goodsIdStr'] &&
        goodsMap[itemDetail['goodsIdStr']] &&
        goodsMap[itemDetail['goodsIdStr']]) ||
      {};
    return (
      <Modal
        className="link-user-dialog"
        title={isAdd ? `添加关联${type == 'user' ? '客户' : GOODS_DISPLAY.name}` : '修改关联关系'}
        okText="确认"
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
        visible={true}
        confirmLoading={confirmLoading}
      >
        <Spin spinning={loading}>
          <FormItem
            label={type == 'user' ? '客户' : GOODS_DISPLAY.name}
            {...formItemLayout}
            required={isAdd}
          >
            {isAdd ? (
              type == 'user' ? (
                <Input
                  placeholder="输入客户id"
                  value={itemDetail['customerId']}
                  onChange={(e) => this.saveState('customerId', e.target.value)}
                />
              ) : (
                <Input
                  placeholder={`输入${GOODS_DISPLAY.name}内部ID`}
                  value={goodsId}
                  onChange={(e) => this.setState({ goodsId: e.target.value })}
                />
              )
            ) : type == 'user' ? (
              <a
                href={`/application/customer/index.html#/list/id=${itemDetail['customerIdStr']}`}
                target="_blank"
              >
                <Row type="flex">
                  <div className="cl-avatar">
                    <span className="wechat-icon">
                      <img src={itemDetail['img'] || '/img/a4.jpg'} alt="" />
                    </span>
                  </div>
                  <div className="customer-name">
                    <p className="f-toe">{itemDetail['name'] || ''}</p>
                  </div>
                </Row>
              </a>
            ) : (
              <a
                href={`/application/goods/index.html#/list/id=${itemDetail['goodsIdStr']}`}
                target="_blank"
              >
                <Row type="flex">
                  <div className="goods-avatar">
                    <span className="wechat-icon">
                      <img src={goodsInfo['img'] || '/img/shangpin_default.jpg'} alt="" />
                    </span>
                  </div>
                  <div className="customer-name">
                    <p className="f-toe">{goodsInfo['name']}</p>
                  </div>
                </Row>
              </a>
            )}
          </FormItem>
          <Divider />
          {userMates.map((meta) => (
            <FormItem label={meta.label} {...formItemLayout} required={meta.name == 'customerRole'}>
              {meta.type == 'Text' && (
                <Input
                  value={itemDetail[meta.name]}
                  onChange={(e) => this.saveState(meta.name, e.target.value)}
                />
              )}
              {['Number', 'Long'].indexOf(meta.type) > -1 && (
                <InputNumber
                  value={itemDetail[meta.name]}
                  onChange={(value) => this.saveState(meta.name, value)}
                  style={{ width: '100%' }}
                />
              )}
              {meta.type == 'Date' && (
                <DatePicker
                  format="YYYY-MM-DD"
                  value={(itemDetail[meta.name] && moment(itemDetail[meta.name])) || undefined}
                  onChange={(value) =>
                    this.saveState(meta.name, value && value.format('YYYY-MM-DD'))
                  }
                  style={{ width: '100%' }}
                />
              )}
              {meta.type == 'DateTime' && (
                <DatePicker
                  showTime={{ format: 'HH:mm:ss' }}
                  format="YYYY-MM-DD HH:mm:ss"
                  value={(itemDetail[meta.name] && moment(itemDetail[meta.name])) || undefined}
                  onChange={(value) =>
                    this.saveState(meta.name, value && value.format('YYYY-MM-DDTHH:mm:ss') + 'Z')
                  }
                  style={{ width: '100%' }}
                />
              )}
            </FormItem>
          ))}
        </Spin>
      </Modal>
    );
  }
}
