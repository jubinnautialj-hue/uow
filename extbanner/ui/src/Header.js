import React, { useEffect, useState } from 'react';
import PropTypes from 'prop-types';
import { MainMenu } from '@convertlab/ui-common';
import { Layout, Modal, message, Form, Button, Input, Select } from '@convertlab/c-design';
import { CHANNEL_TYPES } from './constants/index';
import SubMenu from './SubMenu';
import BannerService from './services/banner';
import './Header.less';

function Header({ children, ...props }) {
  var [menu, setMenu] = useState();
  var [channel, setChannel] = useState();
  useEffect(() => {
    BannerService.channelList().then(channels => {
      const bannerChannels = channels.rows.filter(item => item.channelType === '1');
      setMenu(bannerChannels.map(channel => ({
        key: channel.id,
        text: channel.name
      })));
    })
  }, []);
  useEffect(() => {
    if (menu?.[0])
      props.router.push(`channel/${menu[0].key}`);
  }, [menu]);
  return (
    <Layout>
      <Layout.Header>
        <MainMenu title={props.title} />
        {/* 在头部添加一个占位菜单项，因为菜单为空时会出错，需要调查 */}
        {menu && <SubMenu {...props} menus={[{ key: '.', text: '' }, ...menu]} />}
        <div name="action">
          {menu && <Button type="primary" icon="plus-circle" onClick={() => { setChannel({}); }}>添加</Button>}
        </div>
      </Layout.Header>
      {channel && <ChannelModal channel={channel}
        onOk={async (channel) => {
          // banner channelType为1
          channel.channelType = 1;
          channel = await BannerService.createChannel(channel);
          message.success("保存成功");
          menu.push({ key: channel.id, text: channel.name });
          setMenu(menu);
          setChannel(undefined);
        }}
        onCancel={() => { setChannel(undefined); }}
      />}
      {children}
    </Layout>
  );
}

class ChannelModal extends React.Component {
  constructor(props) {
    super(props);
    this.state = {
      channel: { ...props.channel }
    };
  }
  render() {
    var { channel } = this.state;
    return <Modal visible className="channel-modal" title="编辑渠道"
      onOk={async () => {
        var channel = this.state.channel;
        if (!channel.name) { message.error('渠道名称不能为空'); return; }
        if (!channel.channelId) { message.error('渠道ID不能为空'); return; }
        // if (!channel.channelType) { message.error('渠道类型不能为空'); return; }
        if (!(await BannerService.checkChannelId(channel.channelId)).isNotUsed) { message.error('渠道ID已经被使用'); return; }
        this.props.onOk(this.state.channel);
      }}
      onCancel={this.props.onCancel}
    >
      <Form type="horizontal" labelCol={{ span: 4 }} wrapperCol={{ span: 20 }}>
        <Form.Item label="渠道名称" required>
          <Input value={channel.name}
            onChange={e => {
              channel.name = e.target.value;
              this.setState(this.state);
            }}
          />
        </Form.Item>
        <Form.Item label="渠道ID" required>
          <Input value={channel.channelId}
            onChange={e => {
              channel.channelId = e.target.value;
              this.setState(this.state);
            }}
          />
        </Form.Item>
        {/* <Form.Item label="渠道类型" value={channel.channelType} required>
          <Select
            value={channel.channelType}
            onChange={value => {
              channel.channelType = value;
              this.setState(this.state);
            }}
          >{
            CHANNEL_TYPES.map(
              (option, i) => <Select.Option key={i} value={String(option.value)}>{option.name}</Select.Option>
            )
          }</Select>
        </Form.Item> */}
        <Form.Item label="渠道附加信息">
          <Input value={channel.attachInfo}
            onChange={e => {
              channel.attachInfo = e.target.value;
              this.setState(this.state);
            }}
          />
        </Form.Item>
      </Form>
    </Modal>;
  }
}

Header.propTypes = {
  children: PropTypes.element,
};

export default Header;
