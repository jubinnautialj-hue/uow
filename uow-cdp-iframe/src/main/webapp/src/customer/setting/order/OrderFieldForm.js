import React, { Component } from 'react';
import { Form, Input, message, Radio, Select } from '@convertlab/c-design';
import { Modal } from '@convertlab/uilib';
import { TextOptionsWithTrigger } from '../TextOptions';
import { func } from 'prop-types';
const FormItem = Form.Item;
const MetaService = require('@convertlab/ui-common').service.meta.meta;

const Type = {
  TEXT: 'String',
  DATE: 'Date',
  DATETIME: 'DateTime',
  DOUBLE: 'Double',
  RELATE: 'Relate'
};

const LimitCountMap = {
  [Type.TEXT]: 20,
  [Type.DOUBLE]: 10,
  [Type.DATE]: 10,
  [Type.DATETIME]: 10,
  [Type.RELATE]: 2
};

const DialogType = {
  EDIT_HEAD_FIELD: 'head',
  EDIT_LINE_FIELD: 'line',
};

const DescMap = {
  [DialogType.EDIT_HEAD_FIELD]: '订单头',
  [DialogType.EDIT_LINE_FIELD]: '订单行',
};

const formItemLayout = {
  labelCol: {
    xs: { span: 24 },
    sm: { span: 4 },
  },
  wrapperCol: {
    xs: { span: 24 },
    sm: { span: 20 },
  },
};

export default class OrderFieldForm extends Component {
  componentWillMount() {
    const { type, name, label, column, objId = '', tblName = '' } = this.props.record;
    let innerType = type || Type.TEXT;
    if (innerType === Type.DATETIME) {
      innerType = Type.DATE;
    }
    this.state = {
      innerType: innerType,
      type: type || Type.TEXT,
      nameBefore: 'c_',
      name: name ? name.slice(2) : '',
      oldLabel: label,
      oldName: name,
      label: label,
      column: column,
      objId: objId,
      tblName: tblName
    };
  }

  componentDidMount() {
    const { meta, name, column, group } = this.props.record;
    if (name) {
      if (meta) {
        this.state.loading = true;
        MetaService.getPropsOptions(`make_order.${group}.${column}`, meta).then((options) => {
          this.setState({
            options,
            loading: false,
          });
        });
      }
    }
  }

  onSaveOptions = (data, options) => {
    if (options) {
      return MetaService.setPropsOptions(`make_order.${data.group}.${data.column}`, options);
    }
  };

  onOk = () => {
    const { dialogType, dialogAction } = this.props;
    const { type, oldLabel, oldName, label, nameBefore, name, column, objId, tblName } = this.state;

    // 确定时验证 ------ begin
    const isRelated = (type === 'Text' || type === 'Long' || type === 'Relate')
    if (!label || !name || !objId) {
      let labelValidateData = !label ? this.validateData('error', '请先输入字段名称') : this.validateData()
      let nameValidateData = !name ? this.validateData('error', '请先输入字段ID') : this.validateData()
      let objIdValidateData = !objId && isRelated ? this.validateData('error', '请先选择关联对象') : this.validateData()
      this.setState({
        labelValidate: labelValidateData,
        nameValidate: nameValidateData,
        objIdValidate: objIdValidateData,
      })
      //如果三个validateStatus其中有error，那么终止 onOK()函数
      if (labelValidateData.validateStatus || nameValidateData.validateStatus || objIdValidateData.validateStatus) {
        return true
      }
    }
    // 确定时验证 ------ end

    let options;
    if (type === Type.TEXT) {
      options = this.textOptions.onConfirm();
      if (!options) {
        return true;
      }
    }

    const data = {
      isSystem: false,
      isAttr: true,
      column: column,
      type: type,
      label: label,
      name: nameBefore + name,
      group: dialogType === DialogType.EDIT_HEAD_FIELD ? 'order' : 'item',
      showInFilter: true,
      showInExcel: true,
      showInFlow: type !== 'Date' && type !== 'DateTime',
    };
    if (type === Type.RELATE || type === 'Text' || type === 'Long') {
      data.objId = objId
      data.tblName = tblName
    }

    if (options && options.length > 0) {
      data.meta = {
        url: '/codelists',
      };
    }

    const checkLabel = label !== oldLabel;
    const checkName = name !== oldName;
    this.props.onOk({
      type: dialogType,
      action: dialogAction,
      data,
      checkLabel,
      checkName,
      callback: () => {
        this.onSaveOptions(data, options);
      },
    });

    return true;
  };

  validateData = (status, help) => {
    return {
      validateStatus: status,
      help
    }
  }
  onChangeInnerType = (e) => {
    const val = e.target.value;
    this.setState({ innerType: val, type: val });
  };

  onChangeType = (e) => this.setState({ type: e.target.value });
  onChangeUdoList = (e, option) => {
    const type = e === 'customer' ? 'Long' : 'Text'
    let objIdValidateData = !e ? this.validateData('error', '请先选择关联对象') : this.validateData()
    this.setState({
      objId: e,
      tblName: option.props.tblName,
      type,
      objIdValidate: objIdValidateData
    })
  }
  handleLabelChange = (e) => {
    let labelValidateData = !e.target.value ? this.validateData('error', '请先输入字段名称') : this.validateData()
    this.setState({
      label: e.target.value,
      labelValidate: labelValidateData,
    });
  }

  handleNameChange = (e) => {
    let nameValidateData = !e.target.value ? this.validateData('error', '请先输入字段ID') : this.validateData()
    this.setState({
      name: e.target.value,
      nameValidate: nameValidateData,
    });
  }


  render() {
    const {
      dialogType,
      dialogAction,
      countMap: { textCount, dateCount, doubleCount, relateCount },
      relateList = [],
      record,
      isShow
    } = this.props;
    const { type, innerType, nameBefore, options, loading, label, name, objId } = this.state;

    let typeHelp = '';
    let limitCount = 0;
    if (dialogAction === 'create') {
      const maxCount = LimitCountMap[innerType];
      if (innerType === Type.TEXT) {
        limitCount = maxCount - textCount;
      } else if (innerType === Type.DOUBLE) {
        limitCount = maxCount - doubleCount;
      } else if (innerType === Type.DATE) {
        limitCount = maxCount - dateCount;
      } else if (innerType === Type.RELATE || innerType === 'Text' || innerType === 'Long') {
        limitCount = maxCount - relateCount;
      }
      typeHelp = `还可以创建 ${limitCount} 个该类型字段`;
    }


    let showValidateStatus = (props) => {
      if (!this.state[`${props}Validate`]) {
        return ''
      }
      return this.state[`${props}Validate`].validateStatus
    }
    let showValidateHelp = (props) => {
      if (!this.state[`${props}Validate`]) {
        return ''
      }
      return this.state[`${props}Validate`].help
    }

    return (
      <Modal
        okDisabled={dialogAction === 'create' && limitCount <= 0}
        title={`${dialogAction === 'create' ? '新建' : '编辑'}${DescMap[dialogType]}字段`}
        maskClosable={false}
        onOk={this.onOk}
        onCancel={this.props.onCancel}
        okText="确定"
        cancelText="关闭"
      >
        <Form {...formItemLayout}>
          <FormItem label="类型" help={typeHelp} labelLineHeight="35px">
            <Radio.Group
              value={innerType}
              onChange={this.onChangeInnerType}
              disabled={dialogAction === 'update'}
            >
              <Radio.Button value={Type.TEXT}>文本</Radio.Button>
              <Radio.Button value={Type.DOUBLE}>数值</Radio.Button>
              <Radio.Button value={Type.DATE}>时间</Radio.Button>
              {isShow && <Radio.Button value={Type.RELATE}>查找关系</Radio.Button>}
            </Radio.Group>
          </FormItem>
          {innerType === Type.DATE && (
            <FormItem
              label="时间类型"
              help={type === Type.DATE ? '如：1997-01-01' : '如：1997-01-01 23:59:59'}
              style={{ marginTop: '15px' }}

            >
              <Radio.Group
                value={type}
                onChange={this.onChangeType}
                disabled={dialogAction === 'update'}
              >
                <Radio.Button value={Type.DATE}>日期</Radio.Button>
                <Radio.Button value={Type.DATETIME}>日期和时间</Radio.Button>
              </Radio.Group>
            </FormItem>
          )}
          <FormItem label="字段名称"
            required
            style={{ marginTop: '15px' }}
            validateStatus={showValidateStatus('label')}
            help={showValidateHelp('label')}
          >
            <Input
              style={{ width: '100%' }}
              value={this.state.label}
              onChange={(e) => this.handleLabelChange(e)}
            />
          </FormItem>
          {dialogAction === 'create' && (
            <FormItem label="字段ID"
              required
              style={{ marginTop: '15px' }}
              validateStatus={showValidateStatus('name')}
              help={showValidateHelp('name')}
            >
              <Input
                style={{ width: '100%' }}
                addonBefore={nameBefore}
                value={this.state.name}
                onChange={(e) => this.handleNameChange(e)}
              />
            </FormItem>
          )}
          {(innerType === Type.RELATE || innerType === 'Text' || innerType === 'Long') && (
            <FormItem label="关联对象"
              style={{ marginTop: '15px' }}
              required
              validateStatus={showValidateStatus('objId')}
              help={showValidateHelp('objId')}
            >
              <Select defaultValue={record.objId} onChange={(value, option) => this.onChangeUdoList(value, option)}>
                {relateList.map((item, index) => {
                  return (
                    <Option key={index} value={item.objId} tblName={item.tblName}>{item.name}</Option>
                  )
                })}
              </Select>
            </FormItem>
          )}
          {type === Type.TEXT && !loading && (
            <Form.Item label=" ">
              <TextOptionsWithTrigger options={options} ref={(node) => (this.textOptions = node)} />
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
