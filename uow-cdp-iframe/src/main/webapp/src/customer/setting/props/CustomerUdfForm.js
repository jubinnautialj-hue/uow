/**
 * Created by huangling on 24/10/2017.
 */
import { Form, Input, message, Radio, Select } from '@convertlab/c-design';
import { service } from '@convertlab/ui-common';
import { Modal } from '@convertlab/uilib';
import React from 'react';
import { TextOptionsWithTrigger } from '../TextOptions';
const MetaService = service.meta.meta;

const TYPE = {
  TEXT: 'Text',
  DATETIME: 'DateTime',
  DATE: 'Date',
  BOOLEAN: 'Boolean',
  NUMBER: 'Number',
  INTEGER: 'Integer',
  STRING: 'String',
  LOOKUPREF: 'LookupRef',
};

const defaultUdf = {
  label: '',
  type: TYPE.TEXT,
  showDialog: false,
};

export default class CustomerUdfForm extends React.Component {
  constructor(props) {
    super(props);
    const { udf = defaultUdf } = props;
    let type = null;
    let date_type = TYPE.DATE;
    let boolean_default_value = false;

    if (udf.type === TYPE.DATETIME) {
      type = TYPE.DATE;
      date_type = TYPE.DATETIME;
    } else if (udf.type === TYPE.BOOLEAN) {
      if (udf.defaultValue == true || udf.defaultValue === 'true') {
        boolean_default_value = true;
      }
      type = TYPE.BOOLEAN;
    } else {
      type = udf.type;
    }

    this.state = {
      type: type,
      options: [],
      udf,
      date_type: date_type,
      label: udf.label,
      boolean_default_value: boolean_default_value,
      name: udf.name || 'c_',
      readonly: udf.label ? !udf.frontendEditable : false,
      loading: false,
      objId: udf.meta && udf.meta.refObjId,
    };
  }

  componentDidMount() {
    const { udf = defaultUdf } = this.props;
    if (udf.name) {
      if (udf.meta || (udf.type === TYPE.TEXT && (udf.udo || udf.isDropdown))) {
        this.state.loading = true;
        const type = `customer.${udf.attr || udf.name}`;

        MetaService.getPropsOptions(type, udf.meta).then((options) => {
          this.setState({
            options,
            loading: false,
          });
        });
      }
    }
  }

  onSaveOptions = (name, options) => {
    if (options) {
      return MetaService.setPropsOptions('customer.' + name, options);
    }
  };

  onCancel = () => this.props.onClose();

  onSubmit = () => {
    const { udf, label, type, date_type, boolean_default_value, readonly, objId } = this.state;

    let options;
    if (type === TYPE.TEXT && this.textOptions) {
      options = this.textOptions.onConfirm();
      if (!options) {
        return true;
      }
    }

    const { onSave, onClose } = this.props;

    if (!label || !label.trim()) {
      message.error('请输入属性名称');
      return true;
    }

    const data = {
      label: label.trim(),
      type,
      isDropdown: options && options.length > 0,
      inForm: true,
      filterable: true,
      frontendEditable: !readonly,
    };

    if (options && options.length > 0) {
      data.meta = {
        url: '/codelists',
      };
    }

    let promise;

    if (type === TYPE.DATE) {
      data.type = date_type;
    } else if (type === TYPE.BOOLEAN) {
      data.defaultValue = boolean_default_value;
    } else if (type === TYPE.LOOKUPREF) {
      data.meta = {
        refObjId: objId,
        refFieldId: 'bk',
      };
    }

    // udf.udo
    if (udf.name) {
      if (udf.isAttr) {
        promise = MetaService.udf.update({ ...udf, ...data });
      } else {
        promise = MetaService.udf
          .updateSystem({
            name: udf.name,
            frontendEditable: data.frontendEditable,
          })
          .then(() => {
            return Object.assign(udf, {
              frontendEditable: data.frontendEditable,
            });
          });
      }
    } else {
      Object.assign(data, {
        inDetailView: true,
        regular: true,
        order: 0,
      });

      promise = MetaService.udf.create(data);
    }

    promise.then((data) => {
      if (data.error) {
        message.error(data.error.message);
      } else {
        message.success('保存成功');
        onClose();
        this.onSaveOptions(data.name, options);
        onSave(data);
      }
    });
    return true;
  };

  onChangeType = (e) => this.setState({ type: e.target.value });
  onChangeLabel = (e) => this.setState({ label: e.target.value });
  onChangeName = (e) => this.setState({ name: 'c_' + e.target.value });
  onChangeEditable = (e) => this.setState({ readonly: e.target.value === 'yes' });
  onChangeDateType = (evt) => this.setState({ date_type: evt.target.value });
  onChangeBooleanDefaultValue = (evt) => this.setState({ boolean_default_value: evt.target.value });
  onChangeObjId = (evt) => this.setState({ objId: evt });
  render() {
    const { forMembership, leftCountMap = {}, lookupOptions, udoEnable } = this.props;
    const {
      type,
      label,
      options,
      date_type,
      loading,
      boolean_default_value,
      udf,
      readonly,
      objId,
    } = this.state;

    const isEdit = udf.name;
    const okDisabled = !label || !label.trim();
    return (
      <Modal
        title={`${isEdit ? '编辑' : '新建'}客户属性`}
        closable
        onOk={this.onSubmit}
        onCancel={this.onCancel}
        okText="保存"
        cancelText="取消"
        maskClosable={false}
        okDisabled={okDisabled}
      >
        <Form labelCol={{ span: 4 }} wrapperCol={{ span: 18 }}>
          <Form.Item
            label="属性类型"
            labelLineHeight="35px"
            help={leftCountMap[type] !== undefined && `还可以创建${leftCountMap[type]}个该类属性`}
          >
            <Radio.Group value={type} onChange={this.onChangeType} disabled={isEdit}>
              <Radio.Button value={TYPE.TEXT} disabled={leftCountMap[TYPE.TEXT] === 0}>
                文本
              </Radio.Button>
              <Radio.Button value={TYPE.NUMBER} disabled={leftCountMap[TYPE.NUMBER] === 0}>
                数值
              </Radio.Button>
              <Radio.Button value={TYPE.DATE} disabled={leftCountMap[TYPE.DATE] === 0}>
                日期
              </Radio.Button>
              {udoEnable && (
                <Radio.Button
                  value={TYPE.LOOKUPREF}
                  // disabled={leftCountMap[TYPE.LOOKUPREF] === 0}
                >
                  查找关系
                </Radio.Button>
              )}
              {udf.name && udf.type == 'Boolean' && (
                <Radio.Button value={TYPE.BOOLEAN}>是/否</Radio.Button>
              )}
            </Radio.Group>
          </Form.Item>
          {type === TYPE.DATE && (
            <Form.Item label="时间类型" labelLineHeight="35px">
              <Radio.Group value={date_type} onChange={this.onChangeDateType} disabled={isEdit}>
                <Radio.Button value={TYPE.DATE}>日期</Radio.Button>
                <Radio.Button value={TYPE.DATETIME}>日期和时间</Radio.Button>
              </Radio.Group>
              <div style={{ color: '#9a9a9a' }}>
                {date_type === TYPE.DATE && <div>如：1977-01-01</div>}
                {date_type === TYPE.DATETIME && <div>如：1977-01-01 23:59:59</div>}
              </div>
            </Form.Item>
          )}
          <Form.Item label="属性名称">
            <Input
              disabled={forMembership ? false : udf.udo || (!udf.isAttr && isEdit)}
              placeholder="请输入"
              value={label}
              onChange={this.onChangeLabel}
            />
          </Form.Item>
          {type === TYPE.LOOKUPREF && udoEnable && (
            <Form.Item label="关联关系">
              <Select disabled={isEdit} value={objId} onChange={this.onChangeObjId}>
                {lookupOptions.map((item) => (
                  <Select.Option value={item.objId} index={item.objId} key={item.objId}>
                    {item.name}
                  </Select.Option>
                ))}
              </Select>
            </Form.Item>
          )}
          {type === TYPE.BOOLEAN && (
            <Form.Item label="默认值" labelLineHeight="35px">
              <Radio.Group
                value={boolean_default_value}
                onChange={this.onChangeBooleanDefaultValue}
                disabled={forMembership ? false : isEdit}
              >
                <Radio.Button value={false}>否</Radio.Button>
                <Radio.Button value={true}>是</Radio.Button>
              </Radio.Group>
            </Form.Item>
          )}
          {type === TYPE.TEXT &&
            !loading &&
            !udf.udo &&
            ((udf.type !== 'CustomerSource' && udf.isAttr) || !isEdit) && (
              <Form.Item label=" ">
                <TextOptionsWithTrigger
                  options={options}
                  ref={(node) => (this.textOptions = node)}
                />
              </Form.Item>
            )}
          {type !== TYPE.LOOKUPREF && (
            <Form.Item label="是否只读" help="设置只读后，不支持在DM Hub系统中直接修改">
              <Radio.Group value={readonly ? 'yes' : 'no'} onChange={this.onChangeEditable}>
                <Radio value="no">可修改</Radio>
                <Radio value="yes">只读</Radio>
              </Radio.Group>
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
