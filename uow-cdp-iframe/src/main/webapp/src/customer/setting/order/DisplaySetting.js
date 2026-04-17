import React, { Component } from 'react';
import { Row, Col, Checkbox, message, Button } from '@convertlab/c-design';
import { Modal } from '@convertlab/uilib';
import Draggable from 'react-draggable';
import { service } from '@convertlab/ui-common';
const MetaService = service.meta.meta;

export default class DisplaySetting extends Component {
  componentWillMount() {
    const { metaDeal, dialogType, data } = this.props;
    const selections = [];
    let showItem = [];
    const defaultOrder = ['dateOrder', 'store', 'orderNo'];
    const defaultOrderLine = ['productName', 'priceUnit', 'qty'];
    if (metaDeal.show[dialogType].length === 0) {
      if (dialogType === 'order') {
        showItem = defaultOrder;
      } else {
        showItem = defaultOrderLine;
      }
    } else {
      showItem = metaDeal.show[dialogType];
    }
    showItem.map((s, i) => {
      const item = data.find((d) => d.column === s);
      if (item) {
        item.positionY = i + 1;
        item.offset = i + 1;
        selections.push(item);
      }
    });
    this.state = {
      selections,
      x: 0,
      y: 0,
    };
    this.lastY = 0;
    this.offsetHeight = 22;
    this.isDraging = false;
  }

  onSetting = (e) => {
    if (e.length > 5) {
      return message.warn('最多选择五个');
    }
    const selections = e.map((s, i) => {
      s.positionY = i + 1;
      return s;
    });
    this.setState({ selections });
  };
  onDelete = (item) => {
    const selections = this.state.selections.filter((s) => s.column !== item.column);
    this.setState({ selections });
  };
  handleUI = (ui) => {
    const data = {
      thisOffset: Math.round((ui.y - this.lastY) / this.offsetHeight), //本次移动发生的偏移
    };
    return data;
  };
  onStart = (e, ui) => {
    this.lastY = ui.y;
    this.isDraging = true;
  };
  onDrag = (e, ui, item, index) => {
    const { selections } = this.state;
    const data = this.handleUI(ui);
    const { thisOffset } = data;
    selections.forEach((record, i) => {
      if (thisOffset > 0) {
        //向下
        if (i === index) {
          record.offset = record.positionY + thisOffset;
        } else if (i > index && i < index + thisOffset) {
          record.offset = record.positionY - 1;
        }
      } else {
        if (i === index) {
          record.offset = record.positionY + thisOffset;
        } else if (i < index && i > index + thisOffset - 1) {
          record.offset = record.positionY + 1;
        }
      }
    });
    this.setState({ selections });
  };
  onStop = (e, ui, item, index) => {
    const { selections } = this.state;
    selections
      .sort((a, b) => a.offset - b.offset)
      .map((d, i) => {
        d.positionY = i + 1;
      });
    this.setState({ selections });
  };
  onOk = () => {
    const { dialogType, onCancel, metaDeal } = this.props;
    const { selections } = this.state;
    if (selections.length === 0) {
      return message.error('至少选择一项');
    }
    const line = selections.map((s) => s.column);
    const data = metaDeal;
    data.show[dialogType] = line;
    MetaService.order
      .setDeal(data)
      .then((r) => {
        message.success('设置成功');
        onCancel();
      })
      .fail((err) => message.error('设置失败'));
  };

  render() {
    const { onCancel, data, dialogType } = this.props;
    const { selections } = this.state;
    const orderlinePool = ["lineId", "category", "productId", "productName", "skuId", "priceUnit", "qty", "priceSubPaid", "priceSubTotal", "brandName"]
    const orderPool = [
      "orderNo", "amountPaid", "amountDiscount", "amountTotal", "paymentTerm", "paymentNo", "store", "salesChannel", "dateOrder",
      "state", "type", "groupId", "contactName", "contactTel", "zipcode", "shippingMethod", "shippingProvince", "shippingStreet", "shippingCity",
      "shippingCounty", "shippingAddress", "discountType", "couponUsed", "couponCode", "couponName", "buyerMessage", "campaign", "remark", "currency"]
    const filterData = data.filter(item => {
      return dialogType === 'order' ? orderPool.includes(item.name) : orderlinePool.includes(item.name)
    })
    return (
      <div>
        <Modal
          title="显示设置"
          onCancel={onCancel}
          onOk={this.onOk}
          maskClosable={false}
          closable={true}
          okText="确定"
          cancelText="取消"
        >
          <div className="display-setting">
            <div>设置客户详情页订单栏目需要展现的字段及先后顺序</div>
            <Row gutter={16}>
              <Col span={12}>
                <div className="lists">
                  <div>选择需要展示的字段</div>
                  <div className="lists-items">
                    <Checkbox.Group value={selections} onChange={this.onSetting}>
                      {filterData.map((d) => (
                        <div key={d.column}>
                          <Checkbox value={d}>{d.label}</Checkbox>
                        </div>
                      ))}
                    </Checkbox.Group>
                  </div>
                </div>
              </Col>
              <Col span={12}>
                <div className="lists">
                  <div>已选字段</div>
                  <div className="lists-items">
                    {selections
                      .sort((a, b) => a.positionY - b.positionY)
                      .map((item, index) => (
                        <div key={item.column}>
                          <Draggable
                            onStart={this.onStart}
                            onDrag={(e, ui) => this.onDrag(e, ui, item, index)}
                            onStop={(e, ui) => this.onStop(e, ui, item, index)}
                            axis="y"
                            position={{ x: 0, y: 0 }}
                            defaultClassNameDragging="defaultClassNameDragging"
                          >
                            <Row type="flex" justify="space-between" align="middle">
                              <Col span={20}>
                                {index + 1} 、 {item.label}
                              </Col>
                              <Col span={4}>
                                <Button
                                  type="link"
                                  tooltip="删除"
                                  icon="close"
                                  danger
                                  onClick={() => this.onDelete(item)}
                                />
                              </Col>
                            </Row>
                          </Draggable>
                        </div>
                      ))}
                    {dialogType === 'order' && (
                      <Row type="flex" justify="space-between">
                        <Col span={20}>
                          {selections.length + 1} 、 {'实际支付金额'}
                        </Col>
                      </Row>
                    )}
                  </div>
                </div>
              </Col>
            </Row>
          </div>
        </Modal>
      </div>
    );
  }
}
