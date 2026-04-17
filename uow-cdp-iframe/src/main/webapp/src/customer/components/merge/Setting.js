import React, { Component } from 'react';
import {
  Alert,
  Card,
  Icon,
  Layout,
  message,
  Table,
  Typography,
  Button,
} from '@convertlab/c-design';
import { service, urls } from '@convertlab/ui-common';
import AddRuleDialog from '../merge/AddRuleDialog';
import { tableData } from './const';
import RuleList from './ruleList';

const CustomerService = service.user.customer;
const MetaService = service.meta.meta;

const { Text, Paragraph } = Typography;

const DIALOG_TYPE = {
  ADD_RULE: 'add_rule',
};

export default class MergeSetting extends Component {
  componentWillMount() {
    this.state = {
      showTable: true,
      mergeRules: [],
    };
    this.getPropRules();
  }

  getPropRules = () => {
    Promise.all([MetaService.customer.get(), CustomerService.getCustomerMergePropRules()]).then(
      ([meta, res]) => {
        const mergeRules = res.rows.map((item, index) => {
          let label = meta.props.find((v) => v.name == item.name).label;
          return { ...item, label: label, index: index + 1 };
        });
        // console.log(mergeRules)
        this.setState({ mergeRules });
      }
    );
  };

  openAddDiag = () => {
    this.setState({
      dialogVisible: true,
      dialogType: DIALOG_TYPE.ADD_RULE,
      dialogTypeProps: {},
    });
  };

  renderDialog = () => {
    const { dialogType, dialogTypeProps } = this.state;
    switch (dialogType) {
      case DIALOG_TYPE.ADD_RULE:
        return (
          <AddRuleDialog
            dialogTypeProps={dialogTypeProps}
            closeDialog={this.closeDialog}
            getPropRules={this.getPropRules}
          />
        );
    }
  };

  closeDialog = () =>
    this.setState({
      dialogVisible: false,
      dialogType: null,
      dialogTypeProps: {},
    });

  editPropRule = (propItem) => {
    this.setState({
      dialogVisible: true,
      dialogType: DIALOG_TYPE.ADD_RULE,
      dialogTypeProps: {
        propItem: propItem,
      },
    });
  };

  deletePropRule = (propItem) => {
    // console.log(propItem)
    CustomerService.removeCustomerMergePropRules(propItem.id).then((res) => {
      if (res.id) {
        message.success('删除成功!');
        this.getPropRules();
      }
    });
  };

  render() {
    this.columns = [
      {
        title: '客户属性',
        key: 'attr',
        dataIndex: 'attr',
      },
      {
        title: '合并规则',
        key: 'rule',
        dataIndex: 'rule',
      },
    ];
    const { showTable, mergeRules } = this.state;
    return (
      <Layout.Content>
        <Alert
          showIcon
          style={{ width: 960, margin: '0 auto 20px' }}
          message={
            <span>
              两个客户发生合并时，系统会自动对客户的相关信息进行处理。客户属性的合并逻辑如下，其他相关信息的合并逻辑
              <a href={`${urls.help}?helpPath=/hc/kb/article/1135295/`} target="_blank">
                参考文档
              </a>
              <br />
              系统中操作客户合并时，单个操作合并时可以指定保留的客户属性值。批量操作时，默认将最后更新时间较早的客户合并到最后更新时间较晚的客户
            </span>
          }
          type="warning"
        />

        <Card
          style={{ width: 960, margin: 'auto' }}
          title={
            <Text>
              将<Text type="danger">客户A</Text>合并到
              <Text type="danger">客户B</Text>时，客户属性的合并逻辑：
            </Text>
          }
        >
          <Paragraph>
            <Text>
              合并后客户属性的值默认以客户B为准，仅当其属性值为空时，才取另外一个客户的属性值。部分属性有例外，如下表所示
            </Text>
            <Button
              type="link"
              onClick={() => {
                this.setState({ showTable: !this.state.showTable });
              }}
            >
              {showTable ? '收起' : '展开'}
              <Icon type={showTable ? 'caret-up' : 'caret-down'} />
            </Button>
            {showTable && (
              <div className="cl-collapse">
                <Table
                  rowKey="attr"
                  dataSource={tableData}
                  columns={this.columns}
                  pagination={false}
                />
              </div>
            )}
          </Paragraph>
          <Paragraph>针对某些客户属性，你也可以单独指定规则：</Paragraph>
          <div className="cl-collapse">
            <Button block onClick={this.openAddDiag} icon="plus-circle" type="dashed">
              添加属性并合并规则
            </Button>
            {mergeRules.length > 0 && (
              <RuleList
                mergeRules={mergeRules}
                editPropRule={(propItem) => this.editPropRule(propItem)}
                deletePropRule={(propItem) => this.deletePropRule(propItem)}
              />
            )}
          </div>
        </Card>
        {this.renderDialog()}
      </Layout.Content>
    );
  }
}
