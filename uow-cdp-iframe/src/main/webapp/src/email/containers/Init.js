/**
 * Created by huangling on 30/6/2017.
 */
import { Button, Row, Typography, Layout } from '@convertlab/c-design';
import React from 'react';

const { Paragraph } = Typography;

const desc = [
  'DM Hub 电子邮件将为您提供个性化、自动化的邮件发送服务。',
  '个性化：邮件支持定时定向发送，你可以将合适的邮件内容发送至合适的人群，也可以进行邮件的A/B testing。同时DM Hub支持在邮件中插入客户属性，客户在邮件正文中能看到与自己切实相关的信息，适用于信息通知与客户关怀等场景',
  '自动化：除了定时群发，你也可以在自动流程中选择发送邮件作为执行动作，当客户触发某个事件后自动发送邮件， 实时响应客户行为，提升营销效率',
];

export default (props) => {
  return (
    <Layout.Content>
      <Row type="flex" justify="center">
        <Row style={{ fontSize: '1.2em', width: 1000 }}>
          {desc.map((txt) => (
            <Paragraph>
              <Row>{txt}</Row>
            </Paragraph>
          ))}

          <Row type="flex" justify="center">
            <Button type="primary" onClick={props.goSetting}>
              申请开通
            </Button>
          </Row>
        </Row>
      </Row>
    </Layout.Content>
  );
};
