/**
 * Created by huangling on 11/07/2017.
 */

import {
  Button,
  Cascader,
  Col,
  DatePicker,
  Icon,
  Input,
  InputNumber,
  message,
  Popover,
  Row,
  Select,
  Spin,
  Tooltip,
  Form,
} from '@convertlab/c-design';
import { customer, service, urls } from '@convertlab/ui-common';
import moment from 'moment';
import React, { Component } from 'react';
import ComboInput from './ComboInput';
import './MetaItem.less';

const Dict = customer.setting.dict;
const UserService = service.user.user;
const CustomerService = service.user.customer;
const MetaService = service.meta.meta;
const SourceService = service.user.source;
const CampaignService = service.app.campaign;
const ReportService = service.report.report;
const SourceContentService = service.user.sourceContent;

const TYPES = {
  EMail: 'email',
  LongText: 'textarea',
};

const getValue = (type, value) => {
  switch (type) {
    case 'Province':
      return value[0];
    case 'City':
      return value[1];
    case 'County':
      return value[2];
  }
};

const isLocation = (type) => type === 'Province' || type === 'City' || type === 'County';

const PropMap = {
  gender: [
    { label: '未知', value: 0 },
    { label: '男', value: 1 },
    { label: '女', value: 2 },
  ],
  language: [
    { value: 'zh_CN', label: '简体中文' },
    { value: 'zh_TW', label: '繁体中文TW' },
    { value: 'zh_HK', label: '繁体中文HK' },
    { value: 'en', label: '英文' },
    { value: 'id', label: '印尼' },
    { value: 'ms', label: '马来' },
    { value: 'es', label: '西班牙' },
    { value: 'ko', label: '韩国' },
    { value: 'it', label: '意大利' },
    { value: 'ja', label: '日本' },
    { value: 'pl', label: '波兰' },
    { value: 'pt', label: '葡萄牙' },
    { value: 'ru', label: '俄国' },
    { value: 'th', label: '泰文' },
    { value: 'vi', label: '越南' },
    { value: 'ar', label: '阿拉伯语' },
    { value: 'hi', label: '北印度' },
    { value: 'he', label: '希伯来' },
    { value: 'tr', label: '土耳其' },
    { value: 'de', label: '德语' },
    { value: 'fr', label: '法语' },
  ],
};

const HideProps = {
  mobile: true,
  email: true,
  gender: true,
  mobileVerified: true,
  acceptSMS: true,
  emailVerified: true,
  acceptEmail: true,
  notAcceptSMS: true,
  notAcceptEmail: true,
  type: true,
};

export default class MetaItem extends Component {
  componentWillMount() {
    this.state = {
      showEdit: false,
      editAsCustomer: false,
      value: this.getValue(),
      decryptValue: '',
    };
    const { meta } = this.props;
    if (meta.name === 'ownerId') {
      meta.isDropdown = true;
    }
  }

  getValue = (props = this.props) => {
    const { meta, customer } = props;
    customer.attr = customer.attr || {};
    const value = (meta.isAttr ? customer.attr[meta.name] : customer[meta.name]) || '';
    if (meta.type == 'Boolean') {
      if (typeof meta.value == 'boolean') {
        return meta.value;
      } else {
        return meta.defaultValue == true || meta.defaultValue === 'true';
      }
    } else if (meta.type === 'Date' || meta.type === 'DateTime') {
      return value || null;
    }

    return meta.value == null ? value : meta.value;
  };

  loadOptions = (meta) => {
    if (this.state.loading) {
      return;
    }

    this.setState({ loading: true });
    let promise;
    if (meta.type === 'CustomerSource') {
      promise = SourceService.source.list(meta.name).then((data) => {
        PropMap[meta.name] = data
          .filter((d) => !d.isFolder)
          .map((item) => ({ label: item.name, value: item.name }));
      });
    } else if (meta.isAttr || meta.udo || meta.meta) {
      promise = MetaService.getPropsOptions(`customer.${meta.name}`, meta.meta).then((data) => {
        PropMap[meta.name] = data;
      });
    } else {
      switch (meta.name) {
        case 'country': {
          promise = MetaService.getCountryMeta().then((data) => {
            PropMap[meta.name] = data.map((c) => ({ label: c.name, value: c.name }));
            PropMap[meta.name].unshift({ label: '请选择', value: '' });
          });
          break;
        }
        case 'city':
        case 'county':
        case 'province': {
          promise = MetaService.getProvinceAndCity().then((data) => {
            const fullLocation = [];
            data.map((province) => {
              const p = {
                label: province.name,
                value: province.value,
                children: [],
              };

              const pd = {
                label: province.name,
                value: province.value,
                children: [],
              };

              province.city.map((city) => {
                p.children.push({ label: city.name, value: city.value });

                pd.children.push({
                  label: city.name,
                  value: city.value,
                  children: city.area?.map((a) => ({ label: a.name, value: a.value })) || [],
                });
              });

              fullLocation.push(pd);
            });

            PropMap.fullLocation = fullLocation;
          });
          break;
        }
        case 'type': {
          promise = CustomerService.type.query().then((data) => {
            PropMap[meta.name] = data.map((type) => ({ label: type.name, value: type.value }));
          });
          break;
        }
        case 'ownerId': {
          promise = UserService.query().then((data) => {
            PropMap[meta.name] = data.map((x) => ({ label: x.name, value: x.id }));
          });
          break;
        }
        case 'campaignId': {
          promise = CampaignService.campaign.list().then((data) => {
            PropMap[meta.name] = data.map((x) => ({ label: x.title, value: x.uuid }));
          });
          break;
        }
        case 'stage': {
          promise = CustomerService.stages().then((data) => {
            PropMap[meta.name] = data.map((x) => ({ label: x.name, value: x.key, stage: x.stage }));
            PropMap[meta.name].unshift({ value: '_any', label: '--不限--' });
          });
          break;
        }
        case 'contentName': {
          promise = ReportService.as_query_column_values({
            //兼容历史：事件来源内容
            columns: ['contentName'],
            params: {},
            table: 'customer_event',
          }).then((eventsData) => {
            SourceContentService.sourceContent.loadAll().then((systemData) => {
              const options = [];
              eventsData.data.map((d) => {
                options.push({
                  label: d.contentName,
                  value: d.contentName,
                });
              });
              systemData.data
                .filter((d) => !d.isFolder)
                .map((d) => {
                  options.push({
                    label: d.name,
                    value: d.name,
                  });
                });
              PropMap[meta.name] = options;
              this.setState({ sourceContents: options });
            });
          });
          break;
        }
        case 'subscribeScene': {
          promise = MetaService.getSubscribeSceneList().then((data) => {
            PropMap[meta.name] = data.map((type) => ({ label: type, value: type }));
          });
          break;
        }
      }
    }

    if (promise) {
      promise
        .then(() => this.setState({ loading: false }))
        .fail(() => {
          message.error(`获取${meta.name}列表失败`);
          this.setState({ loading: false });
          PropMap[meta.name] = [];
        });
    } else {
      message.error(`获取${meta.name}列表失败`);
      this.setState({ loading: false });
      PropMap[meta.name] = [];
    }
  };

  showMetaValue = () => {
    const { meta, customer } = this.props;

    if (PropMap[meta.name]) {
      const item = PropMap[meta.name].find((option) => option.value == meta.value);
      return (item && item.label) || meta.value;
    } else if (meta.meta) {
      this.loadOptions(meta);
      return;
    }

    if (meta.name === 'createMethod') {
      var prefix;
      var createMethod = customer.createMethod;
      if (createMethod === 'ImportFromWechat') {
        if (customer.createFromName) {
          prefix = `<${customer.createFromName}>微信公众号粉丝`;
        } else {
          prefix = '微信公众号粉丝';
        }
      } else if (createMethod === 'SubmitForm') {
        prefix = (
          <div>
            提交表单
            <a href={`${urls.dataMonitor}#/website/embedded/uuid=${customer.createFrom}`}>
              {`<${customer.createFromName}>`}
            </a>
          </div>
        );
      } else if (createMethod === 'WechatPageAuthorization') {
        prefix = (
          <div>
            访问微信授权页面
            {customer.createFromName ? (
              <a href={'/application/page/pages.html?uuid=' + customer.createFrom}>
                {`<${customer.createFromName}>`}
              </a>
            ) : null}
          </div>
        );
      } else {
        prefix = Dict.creationMethod[createMethod];
      }
      return prefix;
    }

    if (meta.type === 'Boolean') {
      const value = meta.value === undefined ? meta.defaultValue : meta.value;
      if (value === undefined) {
        return;
      } else {
        return value ? '是' : '否';
      }
    } else if (meta.type === 'DateTime' || meta.type === 'Date') {
      const format = meta.type === 'Date' ? 'YYYY-MM-DD' : 'YYYY-MM-DD HH:mm:ss';
      return meta.value ? moment(meta.value).format(format) : null;
    }

    if (meta.name === 'source' || meta.name === 'contentName') {
      meta.value = meta.value || '';
      try {
        meta.value = decodeURIComponent(meta.value);
      } catch (e) {
        // if decode failed, do nothing
      }
    }

    return meta.value;
  };

  onEdit = (editAsCustomer = false, event) => this.setState({ showEdit: true, editAsCustomer });

  onChangeBoolean = (value) => {
    this.setState({ value: value == true || value == 'true' });
  };
  onChangeValue = (e) => this.setState({ value: e.target.value });
  onChangeDate = (value) => {
    // 在DatePicker里从空值选择一个时间会带上现在的毫秒数，暂时在这一处修复
    // todo: 如果在DatePicker里改变了这个特性把这里删除
    this.setState({ value: value ? value.millisecond(0) : null });
  }
  onChangeSelect = (value) => this.setState({ value });
  onChangeNumber = (value) => this.setState({ value });
  onChangeCascade = (value) => this.setState({ value });

  getEditElement = () => {
    const { loading, value, editAsCustomer } = this.state;
    if (loading) {
      return;
    }
    const { meta, customer } = this.props;
    if (meta.isDropdown || meta.isDropDown) {
      if (isLocation(meta.type)) {
        if (!PropMap.fullLocation) {
          this.loadOptions(meta);
        }

        return (
          <Cascader
            value={
              value instanceof Array ? value : [customer.province, customer.city, customer.county]
            }
            showSearch
            options={PropMap.fullLocation}
            onChange={this.onChangeCascade}
            style={{ width: '100%' }}
            placeholder="请选择"
          />
        );
      } else if (editAsCustomer) {
        return (
          <Input
            type={TYPES[meta.type] || 'text'}
            value={value}
            required={meta.required}
            onChange={this.onChangeValue}
          />
        );
      } else {
        if (!PropMap[meta.name]) {
          this.loadOptions(meta);
        }
        return (
          <Select
            mode="combobox"
            style={{ width: '100%' }}
            onChange={this.onChangeSelect}
            value={value + ''}
            allowClear
          >
            {PropMap[meta.name]?.map(({ value, label }) => (
              <Select.Option value={value + ''} title={label}>
                {label}
              </Select.Option>
            ))}
          </Select>
        );
      }
    } else if (meta.type === 'Boolean') {
      return (
        <Select style={{ width: '100%' }} onChange={this.onChangeBoolean} value={value}>
          <Select.Option value={true}>是</Select.Option>
          <Select.Option value={false}>否</Select.Option>
        </Select>
      );
    } else if (meta.type === 'Date' || meta.type === 'DateTime') {
      return (
        <DatePicker
          defaultValue={value ? moment(value) : null}
          showTime={meta.type === 'DateTime'}
          format={meta.type === 'DateTime' ? 'YYYY-MM-DD HH:mm:ss' : 'YYYY-MM-DD'}
          onChange={this.onChangeDate}
          style={{ width: '100%' }}
        />
      );
    } else if (
      meta.type === 'Money' ||
      meta.type === 'Number' ||
      (meta.type === 'Phone' && meta.name !== 'telephone')
    ) {
      return <InputNumber value={value} required={meta.required} onChange={this.onChangeNumber} />;
    } else if (meta.udo) {
      //udo 系统定义的属性可为下拉框或输入框
      if (!PropMap[meta.name]) {
        this.loadOptions(meta);
      }
      if (PropMap[meta.name] && PropMap[meta.name].length) {
        return (
          <Select style={{ width: '100%' }} onChange={this.onChangeSelect} value={value}>
            {PropMap[meta.name]?.map(({ value, label }) => (
              <Select.Option value={value} title={label}>
                {label}
              </Select.Option>
            ))}
          </Select>
        );
      } else {
        return (
          <Input
            type={TYPES[meta.type] || 'text'}
            value={value}
            required={meta.required}
            onChange={this.onChangeValue}
          />
        );
      }
    } else {
      return (
        <Input
          type={TYPES[meta.type] || 'text'}
          value={value}
          required={meta.required}
          onChange={this.onChangeValue}
        />
      );
    }
  };

  onSave = () => {
    const { updateCustomer } = this.props;
    let value = this.state.value;
    const meta = { ...this.props.meta };
    if (value == meta.value || (isLocation(meta.type) && value == getValue(meta.type, value))) {
      this.setState({ showEdit: false });
      return;
    }

    if (meta.required && (value == null || value == '')) {
      message.error(`请输入${meta.label}`);
      return true;
    } else if (meta.innerType === 'Integer' && parseInt(value) != value) {
      message.error(`${meta.label}必须为整数`);
      return true;
    } else if (meta.type === 'Number' && Number(value) != value) {
      message.error(`${meta.label}必须为数字`);
      return true;
    }

    if (meta.name === 'contentName' && !this.state.sourceContents.find((s) => s.value === value)) {
      SourceContentService.createBatch([{ name: value, isSystem: false }]);
    }
    const customer = {};

    if (meta.type === 'DateTime') {
      value = value ? moment(value).utc().format('YYYY-MM-DDTHH:mm:ss.SSS') + 'Z' : null;
    } else if (meta.type === 'Date') {
      value = value ? moment(value).format('YYYY-MM-DD') : null;
    } else if (meta.type === 'Number') {
      if (!value && value !== 0) {
        value = null;
      }
    } else if (meta.type == 'Boolean') {
      value = value == 'true' || value == true;
    } else if (meta.name === 'gender') {
      value = parseInt(value);
    } else if (meta.name == 'stage' && value == '_any') {
      value = null;
    }

    if (meta.isAttr) {
      customer.attr = { [meta.name]: value };
      meta.value = value;
    } else {
      customer[meta.name] = value;
      if (isLocation(meta.type)) {
        customer.province = value[0] || '';
        customer.city = value[1] || '';
        customer.county = value[2] || '';
        meta.value = getValue(meta.type, value);
      } else {
        meta.value = value;
      }
    }

    const result = updateCustomer(customer);

    if (result) {
      if (result.then) {
        result.then((result) => {
          if (!result) {
            this.setState({ showEdit: false });
            $.extend(this.props.meta, meta);
          }
        });
      }
    } else {
      this.setState({ showEdit: false });
      $.extend(this.props.meta, meta);
    }
  };

  renderEditableValue = () => {
    const value = this.showMetaValue();

    return (
      <Row className="cl-icon-text" type="flex" justify="end" align="middle">
        <Col span={1} style={{ lineHeight: '12px', height: 12, marginRight: 20 }}>
          <Icon type="edit" />
        </Col>
        <Col className="customer-message-value">{value === 0 ? '0' : value}</Col>
      </Row>
    );
  };

  renderEdit = () => {
    const { meta } = this.props;
    const info =
      meta.type === 'Province' || meta.type === 'City' || meta.type == 'County'
        ? '对省份、城市、区县中的任何一个属性产生修改，三个属性会同时被修改'
        : '';
    return (
      <ComboInput
        onOk={this.onSave}
        info={info}
        onCancel={() =>
          this.setState({
            showEdit: false,
            value: this.getValue(),
          })
        }
      >
        {this.getEditElement()}
      </ComboInput>
    );
  };

  getDecryptValue = (value) => {
    this.props.decrypt(value).then((data) => {
      if (!data || data.error) {
        message.warn('解密失败');
        this.setState({ decryptValue: '' });
      } else {
        this.setState({ decryptValue: data.decryptValue });
      }
    });
  };

  render() {
    const { meta, editable: defaultEditable } = this.props;
    const { showEdit, loading, decryptValue } = this.state;
    const editable = defaultEditable && meta.frontendEditable;
    const label = meta.label;
    const title = this.showMetaValue() || '';
    let showTooltip = title.length > 8;
    const canCustomValue = meta.isDropdown && meta.inForm && !isLocation(meta.type);

    let valueComp;
    if (loading) {
      valueComp = <Spin />;
    } else if (showEdit) {
      valueComp = this.renderEdit();
    } else if (editable) {
      valueComp = this.renderEditableValue();
      if (canCustomValue) {
        showTooltip = false;
        valueComp = (
          <Popover
            title={title}
            placement="right"
            trigger="hover"
            content={
              <div>
                <Button onClick={this.onEdit.bind(this, false)}>下拉选项修改</Button>
                <Button
                  style={{ marginLeft: 10 }}
                  type="primary"
                  onClick={this.onEdit.bind(this, true)}
                >
                  自定义内容
                </Button>
              </div>
            }
          >
            {valueComp}
          </Popover>
        );
      }
    } else {
      valueComp = this.showMetaValue();
    }

    if (HideProps[meta.name]) {
      return null;
    } else {
      return (
        <Form.Item
          label={label}
          onClick={editable && !canCustomValue ? this.onEdit.bind(this, false) : null}
          className={editable ? 'editable' : ''}
        >
          <Row type="flex" justify="end">
            <Col span={22}>
              {decryptValue ? (
                decryptValue
              ) : showTooltip ? (
                <Tooltip title={title} placement="right">
                  {valueComp}
                </Tooltip>
              ) : (
                valueComp
              )}
            </Col>

            <Col style={{ position: 'absolute', right: -17 }}>
              {this.props.decrypt && !decryptValue && this.state.value && (
                <Icon
                  type="cl:mima"
                  className="editor"
                  onClick={(e) => {
                    e.stopPropagation();
                    this.getDecryptValue(this.state.value);
                  }}
                />
              )}
            </Col>
          </Row>
        </Form.Item>
      );
    }
  }
}

MetaItem.HideProps = HideProps;
MetaItem.PropMap = PropMap;
