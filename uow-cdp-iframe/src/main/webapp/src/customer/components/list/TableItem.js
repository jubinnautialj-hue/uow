import React, { Component } from 'react';
import moment from 'moment';
var Dict = require('@convertlab/ui-common').customer.setting.dict;
var UserService = require('@convertlab/ui-common').service.user.user;
var CustomerService = require('@convertlab/ui-common').service.user.customer;
var MetaService = require('@convertlab/ui-common').service.meta.meta;
var SourceService = require('@convertlab/ui-common').service.user.source;
var CampaignService = require('@convertlab/ui-common').service.app.campaign;
var ReportService = require('@convertlab/ui-common').service.report.report;
var SourceContentService = require('@convertlab/ui-common').service.user.sourceContent;
import { urls } from '@convertlab/ui-common';

import {
  Row,
  Col,
  Tag,
  Tooltip,
  Icon,
  Button,
  Checkbox,
  InputNumber,
  Popover,
  DatePicker,
  Input,
  message,
  Spin,
  Cascader,
} from 'antd';
import { Select } from '@convertlab/uilib';
import '../detail/ComboInput.less';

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

const isLocation = (type) => type === 'Province' || type === 'City' || type == 'County';

class ComboInput extends Component {
  componentDidMount() {
    this.addListener();
  }

  componentWillUnmount() {
    this.removeListener();
  }

  removeListener = () => {
    if (this.clickEvent) {
      document.removeEventListener('click', this.clickEvent);
    }

    if (this.enterEvent) {
      document.removeEventListener('keydown', this.enterEvent);
    }
  };

  addListener = () => {
    this.clickEvent = (e) => {
      if (
        !$(e.target).parents('.combo-input')[0] &&
        !$(e.target).parents('.ant-calendar-picker-container')[0] && // not in calender picker
        !$(e.target).parents('.ant-select-dropdown')[0] && // not in select picker
        !$(e.target).parents('.ant-cascader-menus')[0] && // not in cascader picker
        !e.target.classList.contains('ant-calendar-year-panel-year') && // not click cascader year
        !e.target.classList.contains('ant-calendar-month-panel-month') && // not click cascader month
        !e.target.classList.contains('ant-cascader-picker-clear') && // not click cascader cancel
        !e.target.parentNode?.classList.contains('ant-cascader-picker-clear') && // not click cascader cancel
        !(e.target.parentNode?.dataset?.icon === 'close-circle') // not click cascader cancel
      ) {
        this.props.onCancel();
        this.removeListener();
      }
    };

    this.enterEvent = (e) => {
      if (e.keyCode == 13) {
        if (this.props.onOk() !== true) {
          this.removeListener();
        }
      }
    };

    document.addEventListener('click', this.clickEvent);
    document.addEventListener('keydown', this.enterEvent);
  };

  onOk = (e) => {
    e.stopPropagation();
    this.props.onOk();
  };

  render() {
    const { children, info } = this.props;

    const btn = <div className="btn" onClick={this.onOk} />;
    return (
      <div className="combo-input">
        {children}
        {info ? <Tooltip title={info}>{btn}</Tooltip> : btn}
      </div>
    );
  }
}

export default class TableItem extends Component {
  componentWillMount() {
    this.state = {
      showEdit: false,
      editAsCustomer: false,
      value: this.getValue(),
    };
  }

  componentDidMount() {
    const { meta, propMap } = this.props;
    if (meta.name === 'ownerId') {
      meta.isDropdown = true;
    }
    if (!propMap[meta.name]) {
      this.loadOptions(meta);
    }
  }

  getValue = (props = this.props) => {
    const { meta, customer, itemValue } = props;
    customer.attr = customer.attr || {};
    const value = (meta.isAttr ? customer.attr[meta.name] : customer[meta.name]) || '';
    if (meta.type == 'Boolean') {
      if (typeof itemValue == 'boolean') {
        return itemValue;
      } else {
        return meta.defaultValue == true || meta.defaultValue === 'true';
      }
    } else if (meta.type === 'Date' || meta.type === 'DateTime') {
      return value || null;
    }

    return itemValue || value;
  };

  loadOptions = (meta) => {
    const { propMap } = this.props;
    this.setState({ loading: true });
    let promise;
    if (meta.isAttr || meta.udo || meta.meta) {
      promise = MetaService.getPropsOptions(`customer.${meta.name}`, meta.meta).then((data) => {
        propMap[meta.name] = data;
      });
    } else {
      switch (meta.name) {
        case 'country': {
          promise = MetaService.getCountryMeta().then((data) => {
            propMap[meta.name] = data.map((c) => ({ label: c.name, value: c.name }));
            propMap[meta.name].unshift({ label: '请选择', value: '' });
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
                  value: city.name,
                  children: city.area
                    ? city.area.map((a) => ({ label: a.name, value: a.value }))
                    : [],
                });
              });

              fullLocation.push(pd);
            });

            propMap.fullLocation = fullLocation;
          });
          break;
        }
        case 'type': {
          promise = CustomerService.type.query().then((data) => {
            propMap[meta.name] = data.map((type) => ({ label: type.name, value: type.value }));
          });
          break;
        }
        case 'source': {
          promise = SourceService.source.load().then((data) => {
            propMap[meta.name] = data.map((item) => ({ label: item.name, value: item.name }));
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
              propMap[meta.name] = options;
            });
          });
          break;
        }
        case 'ownerId': {
          promise = UserService.query().then((data) => {
            propMap[meta.name] = data.map((x) => ({ label: x.name, value: x.id }));
          });
          break;
        }
        case 'campaignId': {
          promise = CampaignService.campaign.list().then((data) => {
            propMap[meta.name] = data.map((x) => ({ label: x.title, value: x.uuid }));
          });
          break;
        }
        case 'stage': {
          promise = CustomerService.stages().then((data) => {
            propMap[meta.name] = data.map((x) => ({ label: x.name, value: x.key, stage: x.stage }));
            propMap[meta.name].unshift({ value: '_any', label: '--不限--' });
          });
          break;
        }
        case 'subscribeScene': {
          promise = MetaService.getSubscribeSceneList().then((data) => {
            propMap[meta.name] = data.map((type) => ({ label: type, value: type }));
          });
          break;
        }
      }
    }

    if (promise) {
      propMap[meta.name] = [];
      promise
        .then(() => this.setState({ loading: false }))
        .fail(() => {
          message.error(`获取${meta.name}列表失败`);
          this.setState({ loading: false });
          propMap[meta.name] = null;
        });
    } else {
      propMap[meta.name] = [];
      this.setState({ loading: false });
    }
  };

  showMetaValue = () => {
    let { meta, propMap, customer, itemValue } = this.props;

    try {
      switch (meta.name) {
        case 'createMethod':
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
        case 'tags':
          const tags = (itemValue && itemValue.split(',')) || [];
          const tagsLabel = tags.map(function (tag, i) {
            if (i > 6) return;
            return <Tag key={i}>{tag}</Tag>;
          });
          return <div>{tagsLabel}</div>;
        case 'gender':
          return Dict.getLabel(Dict.gender, itemValue);
        case 'stage':
          return Dict.getLabel(propMap.stage, itemValue);
        case 'membershipLevel':
          return Dict.getLabel(propMap.membershipLevel, itemValue);
        case 'source':
        case 'contentName':
          try {
            itemValue = decodeURIComponent(itemValue || '');
          } catch (e) {
            // if decode failed, do nothing
          }
        default:
          break;
      }
    } catch (e) {
      return '--';
    }

    if (meta.type === 'Boolean') {
      const value = itemValue === undefined ? meta.defaultValue : itemValue;
      if (value === undefined) {
        return;
      } else {
        return value === 'false' || !value ? '否' : '是';
      }
    } else if (meta.type === 'DateTime') {
      return itemValue ? moment(itemValue).format('YYYY-MM-DD HH:mm:ss') : null;
    } else if (meta.type === 'Date') {
      return itemValue ? moment(itemValue).format('YYYY-MM-DD') : null;
    } else if (propMap[meta.name]) {
      const item = propMap[meta.name].find((option) => option.value == itemValue);
      return (item && item.label) || itemValue;
    }
    return itemValue || '无';
  };

  onEdit = (editAsCustomer = false, event) => {
    this.setState({
      showEdit: true,
      editAsCustomer,
    });
  };

  onChangeBoolean = (value) => {
    this.setState({ value: value == true || value == 'true' });
  };
  onChangeValue = (e) => this.setState({ value: e.target.value });
  onChangeDate = (value) => this.setState({ value });
  onChangeSelect = (value) => this.setState({ value });
  onChangeNumber = (value) => this.setState({ value });
  onChangeCascade = (value) => this.setState({ value });

  getEditElement = () => {
    const { loading, value, editAsCustomer } = this.state;
    if (loading) {
      return;
    }
    const { meta, propMap, customer } = this.props;
    if (meta.isDropdown || meta.isDropDown) {
      if (isLocation(meta.type)) {
        if (!propMap.fullLocation && !propMap[meta.name]) {
          this.loadOptions(meta);
        }

        return (
          <Cascader
            value={
              value instanceof Array ? value : [customer.province, customer.city, customer.county]
            }
            showSearch
            options={propMap.fullLocation}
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
            maxLength="255"
          />
        );
      } else {
        if (!propMap[meta.name]) {
          this.loadOptions(meta);
        }
        return (
          <Select
            plain
            style={{ width: '100%' }}
            onChange={this.onChangeSelect}
            value={value}
            options={propMap[meta.name]}
            optionValueKey="value"
            dropdownMatchSelectWidth={false}
          />
        );
      }
    } else if (meta.type === 'Boolean') {
      return (
        <Select
          plain
          style={{ width: '100%' }}
          onChange={this.onChangeBoolean}
          value={value}
          options={[
            { id: true, label: '是' },
            { id: false, label: '否' },
          ]}
        />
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
      meta.type == 'Money' ||
      meta.type == 'Number'
      // ||(meta.type === 'Phone' && meta.name !== 'telephone')
    ) {
      return <InputNumber value={value} required={meta.required} onChange={this.onChangeNumber} />;
    } else if (meta.udo) {
      //udo 系统定义的属性可为下拉框或输入框
      if (!propMap[meta.name]) {
        this.loadOptions(meta);
      }
      if (propMap[meta.name] && propMap[meta.name].length) {
        return (
          <Select
            plain
            style={{ width: '100%' }}
            onChange={this.onChangeSelect}
            value={value}
            options={propMap[meta.name]}
            optionValueKey="value"
            dropdownMatchSelectWidth={false}
          />
        );
      } else {
        return (
          <Input
            type={TYPES[meta.type] || 'text'}
            value={value}
            required={meta.required}
            onChange={this.onChangeValue}
            maxLength="255"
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
          maxLength="255"
        />
      );
    }
  };

  onSave = () => {
    const { meta, updateCustomer, itemValue, updateTable } = this.props;
    let value = this.state.value;
    if (value == itemValue || (isLocation(meta.type) && value == getValue(meta.type, value))) {
      this.setState({ showEdit: false });
      return;
    }

    // TODO: validation number
    if (meta.required && (value == null || value == '')) {
      message.error(`请输入${meta.label}`);
      return true;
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

    let resValue;
    if (meta.isAttr) {
      customer.attr = { [meta.name]: value };
      resValue = value;
    } else {
      customer[meta.name] = value;
      if (isLocation(meta.type)) {
        customer.province = value[0] || '';
        customer.city = value[1] || '';
        customer.county = value[2] || '';
        resValue = value;
      } else {
        resValue = value;
      }
    }

    updateCustomer(customer).then((res) => {
      if (res) {
        updateTable(resValue, this.props.customer);
        this.setState({ showEdit: false });
      }
    });
  };

  renderEditableValue = () => {
    return (
      <Row gutter={4}>
        {this.showMetaValue()}
        <Icon type="edit" />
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

  render() {
    const { meta, editable: defaultEditable } = this.props;
    const { showEdit, loading } = this.state;
    const editable = defaultEditable && meta.frontendEditable;
    const label = meta.label;
    const title = this.showMetaValue() || '';
    let showTooltip = title.length > 16;
    const canCustomValue = meta.isDropdown && meta.inForm;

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
      valueComp = <div style={{ color: '#ccc' }}>{this.showMetaValue()}</div>;
    }

    return (
      <Row
        gutter={4}
        className={editable ? 'editable prop' : 'prop'}
        onClick={editable && !canCustomValue ? this.onEdit.bind(this, false) : null}
        type="flex"
        align="middle"
      >
        {showTooltip ? (
          <Tooltip title={title} placement="top">
            {valueComp}
          </Tooltip>
        ) : (
          valueComp
        )}
      </Row>
    );
  }
}
