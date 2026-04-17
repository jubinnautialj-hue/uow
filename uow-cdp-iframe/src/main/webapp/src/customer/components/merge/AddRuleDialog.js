import {
  Card,
  Icon,
  Input,
  message,
  Modal,
  Radio,
  Row,
  Select,
  Form,
  Divider,
  Button,
} from '@convertlab/c-design';
import arrayMove from 'array-move';
import React, { Component } from 'react';
import { SortableContainer, SortableElement } from 'react-sortable-hoc';
import './AddRuleDialog.less';
import { service } from '@convertlab/ui-common';
const MetaService = service.meta.meta;
const CustomerService = service.user.customer;

const { Search } = Input;

const Item = ({ value, onDelete }) => (
  <Card className="cl-card-hoverable rule-item">
    {value}
    {onDelete && <Button type="link" icon="minus-circle" danger onClick={onDelete} />}
  </Card>
);

const SortableItem = SortableElement(({ value, sortIndex, deletePro }) => (
  <li className="sortable-item">
    <Item value={value} onDelete={() => deletePro(sortIndex)} />
  </li>
));

const SortableList = SortableContainer(({ items, deletePro }) => {
  return (
    <ul>
      {items.map((value, index) => (
        <SortableItem
          key={`item-${value}`}
          index={index}
          value={value}
          deletePro={deletePro}
          sortIndex={index}
        />
      ))}
      <Divider dashed />
      <li>
        <Item value="其他" />
      </li>
    </ul>
  );
});

const radioStyle = {
  display: 'block',
  height: '30px',
  lineHeight: '30px',
};

const dateOptions = [
  { key: 'early', value: '保留较早的时间' },
  { key: 'late', value: '保留较晚的时间' },
];

const numberOptions = [
  { key: 'max', value: '保留较大的数值' },
  { key: 'min', value: '保留较小的数值' },
  { key: 'sum', value: '两个数值相加' },
];

export default class AddRuleDialog extends Component {
  componentWillMount() {
    this.state = {
      items: [],
      loadingGroup: true,
      propsArray: [],
      inputValue: '',
      dateRadio: '',
      numberRadio: '',
    };
  }

  componentDidMount() {
    this.getProps();
  }

  getProps = () => {
    const { dialogTypeProps } = this.props;
    MetaService.customer.get().then((res) => {
      const propsArray = res.props.map((meta) => {
        if (meta.type === 'Text' || meta.innerType === 'String') {
          return { ...meta, ruleType: 'Text' };
        } else if (
          meta.type === 'Number' ||
          meta.innerType === 'Decimal' ||
          meta.innerType === 'Integer' ||
          meta.innerType === 'Byte'
        ) {
          return { ...meta, ruleType: 'Number' };
        } else if (meta.type === 'Date' || meta.type === 'DateTime') {
          return { ...meta, ruleType: 'Date' };
        } else {
          // console.log(meta)
          return meta;
        }
      });
      const excludeKeys = [
        'id',
        'idStr',
        'referrer',
        'referrerName',
        'campaignId',
        'campaignName',
        'lastUpdated',
        'dateJoin',
        'createFrom',
        'createFromName',
        'createMethod',
        'province',
        'city',
        'county',
        'dateCreated',
        'stage',
        'contentName',
      ];

      this.setState(
        {
          propsArray: propsArray.filter(
            (item) =>
              !excludeKeys.find((k) => k === item.name) &&
              item.ruleType &&
              item.name.indexOf('source') < 0
          ),
          loadingGroup: false,
        },
        () => {
          if (dialogTypeProps.propItem) {
            this.dealEditData(dialogTypeProps.propItem);
          }
        }
      );
    });
  };

  dealEditData = (propItem) => {
    const { propsArray } = this.state;
    const selectProp = propsArray.find((item) => item.name == propItem.name);
    this.setState({ selectProp });
    if (propItem.type == 'Text') {
      this.setState({ items: propItem.rule });
    } else {
      if (propItem.type == 'Date') {
        this.setState({ dateRadio: propItem.rule });
      } else {
        this.setState({ numberRadio: propItem.rule });
      }
    }
  };

  onSortEnd = ({ oldIndex, newIndex }) => {
    this.setState(({ items }) => ({
      items: arrayMove(items, oldIndex, newIndex),
    }));
  };

  getSelectRule = (name) => {
    const { propsArray } = this.state;
    // console.log(propsArray.find(item => item.name == name))
    this.setState({
      selectProp: propsArray.find((item) => item.name == name),
      items: [],
    });
  };

  changeInputValue = (e) => {
    this.setState({ inputValue: e.target.value });
  };

  addPro = (value) => {
    if (!value) {
      return;
    }
    const { items } = this.state;
    items.push(value);
    this.setState({ items, inputValue: '' });
  };

  deletePro = (index) => {
    const { items } = this.state;
    items.splice(index, 1);
    this.setState({ items });
  };

  addRule = () => {
    const { selectProp, items, dateRadio, numberRadio } = this.state;
    const { dialogTypeProps } = this.props;
    let rule, name, type;
    if (selectProp.ruleType == 'Text') {
      if (items.length == 0) {
        message.error('请输入属性值！');
        return;
      }
    }

    if (
      (selectProp.ruleType == 'Date' && !dateRadio) ||
      (selectProp.ruleType == 'Number' && !numberRadio)
    ) {
      message.error('请输入发送规则！');
      return;
    }
    rule =
      selectProp.ruleType == 'Text'
        ? items
        : selectProp.ruleType == 'Date'
        ? dateRadio
        : numberRadio;

    name = selectProp.name;
    type = selectProp.ruleType;

    if (dialogTypeProps.propItem) {
      let submitData = { rule };
      CustomerService.editCustomerMergePropRules(dialogTypeProps.propItem.id, submitData).then(
        (res) => {
          if (res.id) {
            message.success('修改成功！');
            this.props.closeDialog();
            this.props.getPropRules();
          } else {
            message.error(res.error.message);
          }
        }
      );
    } else {
      let submitData = { name, type, rule };
      console.log(submitData);
      CustomerService.addCustomerMergePropRules(submitData).then((res) => {
        if (res.id) {
          message.success('添加成功！');
          this.props.closeDialog();
          this.props.getPropRules();
        } else {
          message.error(res.error.message);
        }
      });
    }
  };

  render() {
    const {
      items,
      propsArray,
      loadingGroup,
      selectProp,
      inputValue,
      numberRadio,
      dateRadio,
    } = this.state;
    const { dialogTypeProps, closeDialog } = this.props;
    const isText = selectProp?.ruleType === 'Text';
    return (
      <Modal
        title={
          <span className="cl-icon-text">
            <Icon type="setting" />
            {dialogTypeProps.propItem ? '编辑' : '添加'}属性规则
          </span>
        }
        visible={true}
        onCancel={closeDialog}
        onOk={this.addRule}
        cancelText="取消"
        okText="确定"
      >
        <Form wrapperCol={{ span: 21 }} labelCol={{ span: 3 }}>
          <Form.Item label="客户属性">
            <Select
              loading={loadingGroup}
              optionFilterProp="children"
              showSearch
              searchPlaceholder="搜索"
              defaultValue={dialogTypeProps.propItem ? dialogTypeProps.propItem.name : ''}
              disabled={dialogTypeProps.propItem ? true : false}
              onChange={(name) => this.getSelectRule(name)}
            >
              {propsArray.map((v) => (
                <Option value={v.name}>{v.label}</Option>
              ))}
            </Select>
          </Form.Item>
          {selectProp && (
            <Form.Item
              label="合并规则"
              help={isText && '靠上面的属性值在客户合并时将优先保留'}
              labelLineHeight={isText ? '44px' : '28px'}
            >
              {selectProp.ruleType == 'Date' && (
                <Radio.Group value={dateRadio}>
                  {dateOptions.map((v) => (
                    <Radio
                      style={radioStyle}
                      value={v.key}
                      onChange={(e) => this.setState({ dateRadio: e.target.value })}
                    >
                      {v.value}
                    </Radio>
                  ))}
                </Radio.Group>
              )}
              {selectProp.ruleType == 'Number' && (
                <Radio.Group value={numberRadio}>
                  {numberOptions.map((v) => (
                    <Radio
                      style={radioStyle}
                      value={v.key}
                      onChange={(e) => this.setState({ numberRadio: e.target.value })}
                    >
                      {v.value}
                    </Radio>
                  ))}
                </Radio.Group>
              )}
              {isText && (
                <Row>
                  <Search
                    className="-line"
                    placeholder="请输入属性值"
                    enterButton="添加"
                    onChange={this.changeInputValue}
                    value={inputValue}
                    onSearch={(value) => this.addPro(value)}
                  />
                  <SortableList
                    hideSortableGhost={false}
                    items={items}
                    deletePro={(sortIndex) => this.deletePro(sortIndex)}
                    onSortEnd={this.onSortEnd}
                  />
                </Row>
              )}
            </Form.Item>
          )}
        </Form>
      </Modal>
    );
  }
}
