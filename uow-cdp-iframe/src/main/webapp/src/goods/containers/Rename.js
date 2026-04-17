import React, { Component } from 'react';
import { connectComponent } from '../store/reduxUtility';
import { Card, Radio, Button, Input, Icon, Form, Layout, message } from '@convertlab/c-design';
import './Rename.less';

var { GOODS_DISPLAY } = require('@convertlab/ui-common').util;
var GoodsService = require('@convertlab/ui-common').service.goods.goods;

const ICON_LIST = [
  'cl:shangpin',
  'cl:kaquan',
  'cl:shangcheng',
  'cl:jiating',
  'cl:xiaohai',
  'cl:nan',
  'cl:nv',
  'cl:dianqi',
  'cl:jiaoyu',
  'cl:shu',
  'cl:qitashenfen',
  'cl:gongsi',
  'cl:liwu',
  'cl:lingshou',
  'cl:wupin',
];

class Rename extends Component {
  constructor(props) {
    super(props);

    this.state = {
      type: GOODS_DISPLAY.type,
      name: GOODS_DISPLAY.name,
      icon: GOODS_DISPLAY.icon,
    };
  }

  componentWillMount() {
    this.renderMainMenu();
  }

  renderMainMenu = () => {
    const { setMainMenu } = this.props;
    let title = `重命名对象`;

    setMainMenu({
      title,
    });
  };

  onChangeType = (e) => {
    this.setState({
      type: e.target.value,
    });
  };

  onChangeName = (e) => {
    this.setState({
      name: e.target.value,
    });
  };

  onChangeIcon = (icon) => {
    this.setState({
      icon,
    });
  };

  onSave = () => {
    const { type, name, icon } = this.state;
    let params = [
      {
        name,
        icon,
        type,
      },
    ];
    if (type === 'system') {
      params = [
        {
          name: '在用商品',
          icon: 'cl:shangpin',
          type,
        },
      ];
    }

    this.setState({ saving: true });
    GoodsService.setRename(params).then((res) => {
      this.setState({ saving: false });

      if (!res.error) {
        message.info('设置成功, 新的名称将在刷新页面之后生效', 5);
      } else {
        message.error('设置失败');
      }
    });
  };

  render() {
    const { type, name, icon, saving } = this.state;

    const formLayout = {
      labelCol: { span: 6 },
      wrapperCol: { span: 18 },
    };

    return (
      <Layout.Content className="rename-container">
        <Card className="mb20">
          <p>
            在用商品建立了客户和商品之间多对多的关联关系，但是企业在实际业务场景中和客户存在多对多关联关系的不一定是商品，可能是家庭或门店，这时就可以通过重命名“在用商品”对象名称来设置一个更符合业务场景的对象名称
          </p>
        </Card>
        <Card
          title="在用商品对象名称"
          className="rename-main"
          actions={[
            <Button loading={saving} type="primary" onClick={() => this.onSave()}>
              保存
            </Button>,
          ]}
        >
          <Form {...formLayout}>
            <Form.Item label="创建方式">
              <Radio.Group
                onChange={this.onChangeType}
                value={type}
                className="rename-type"
                className="cl-radio-group-vertical"
              >
                <Radio value="system">使用系统默认名称（在用商品）</Radio>
                <Radio value="custom">自定义新名称</Radio>
              </Radio.Group>
            </Form.Item>
            {type === 'custom' && (
              <div className="fade-in-right">
                <Form.Item label="名称">
                  <Input
                    placeholder="请输入"
                    value={name}
                    onChange={this.onChangeName}
                    className="rename-input"
                  />
                </Form.Item>
                <Form.Item label="图标">
                  {ICON_LIST.map((value) => {
                    return (
                      <Icon
                        onClick={() => this.onChangeIcon(value)}
                        className={icon === value ? 'goods-icon active' : 'goods-icon'}
                        type={value}
                        key={value}
                      />
                    );
                  })}
                </Form.Item>
              </div>
            )}
          </Form>
        </Card>
      </Layout.Content>
    );
  }
}

export default connectComponent({
  component: Rename,
  stateProps: ['goods'],
  actionProps: ['setMainMenu'],
});
