import React, { Component } from 'react';
import {
  Input,
  InputNumber,
  DatePicker,
  message,
  Form,
  Divider,
  Spin,
  Modal,
} from '@convertlab/c-design';
import moment from 'moment';
var GoodsService = require('@convertlab/ui-common').service.goods.goods;
var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;

const FormItem = Form.Item;
const formItemLayout = {
  labelAlign: 'left',
  labelCol: {
    xs: { span: 24 },
    sm: { span: 24 },
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 24 },
  },
};

export default class EditGoodsDialog extends Component {
  state = {
    name: '',
    uuid: null,

    metas: [],
    itemDetail: {},
    loading: false,
    confirmLoading: false,
  };

  componentDidMount() {
    this.loadData();
  }

  loadData = async () => {
    const { id } = this.props;

    this.setState({
      loading: true,
    });

    let metas = await GoodsService.getGoodsMetas('goods');
    let columns = metas.rows.map((item) => item.name).join(',');
    let data = { columns };
    let itemDetail = await GoodsService.getGoodsDetail(id, data);

    this.setState({
      id,
      metas: metas.rows.filter((m) => m.inForm),
      itemDetail,
      loading: false,
    });
  };

  onOk = () => {
    const { onClose, onConfirm } = this.props;
    const { id, itemDetail } = this.state;

    this.setState({ confirmLoading: true });
    GoodsService.goods.update(itemDetail, id).then((res) => {
      if (!res.error) {
        message.success('修改成功');
        onClose && onClose();
        onConfirm(res);
      } else {
        message.error('修改失败');
      }
      this.setState({ confirmLoading: false });
    });
    return true;
  };

  saveState = (key, value) => {
    this.setState({ itemDetail: { ...this.state.itemDetail, ...{ [key]: value } } });
  };

  render() {
    const { loading, metas, itemDetail, confirmLoading } = this.state;
    const { onClose } = this.props;
    const metaList = metas.filter((r) => ['id', 'uuid'].indexOf(r.name) == -1);
    return (
      <Modal
        title={`编辑${GOODS_DISPLAY.name}`}
        okText="确认"
        cancelText="取消"
        onOk={this.onOk}
        onCancel={onClose}
        confirmLoading={confirmLoading}
        visible={true}
      >
        <Spin spinning={loading}>
          <FormItem label="唯一识别码" {...formItemLayout}>
            <Input value={itemDetail['uuid']} disabled={true} />
          </FormItem>
          <Divider />
          {metaList.map((meta) => (
            <FormItem label={meta.label} {...formItemLayout}>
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
                    this.saveState(meta.name, (value && value.format('YYYY-MM-DD')) || undefined)
                  }
                  style={{ width: '100%' }}
                />
              )}
              {meta.type == 'DateTime' && (
                <DatePicker
                  showTime={{ format: 'HH:mm:ss' }}
                  format="YYYY-MM-DD HH:mm:ss"
                  value={(itemDetail[meta.name] && moment(itemDetail[meta.name])) || undefined}
                  onChange={(value) => this.saveState(meta.name, value)}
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
