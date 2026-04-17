import { Divider, Icon, Layout, Radio, Row, Spin, Form, Col } from '@convertlab/c-design';
import React, { useEffect, useState } from 'react';
import { BackButton } from '../../floweditorV2/components/BackTitleBar';
import { useEmailChannels } from '../components/template/BasicSetting';
import { filterXss } from '../constants/index';
import './Preview.less';
import { useTemplate } from './Template';

const TYPE = {
  DESKTOP: 'desktop',
  MOBILE: 'mobile',
};

export function PreviewEmailContent({ content, mode = TYPE.DESKTOP }) {
  const legalHtml = filterXss(content);
  return (
    <div className={`preview-mode-${mode}`} dangerouslySetInnerHTML={{ __html: legalHtml }}></div>
  );
}

export function Preview({ template, onBack }) {
  const [emailChannels] = useEmailChannels([]);
  const [mode, setMode] = useState(TYPE.DESKTOP);
  if (!template) {
    // 返回骨架屏会直接报错，不是很清到底为什么
    return <Spin loading={true} />;
  }
  const { content, name, subject, aliasName, fromName, channelId } = template;

  const domain = emailChannels.find((c) => c.id === channelId)?.domainName || '';

  return (
    <>
      <Row className="preview-title-bar">
        <Row type="flex" justify="space-between">
          <div className="preview-title-bar-left">
            <BackButton onClick={onBack} />
            <Divider type="vertical" />
            {name}
            <Divider type="vertical" className="full" />
            <Col span={12}>
              <Row type="flex">
                <Col style={{ color: '#5281b6', marginRight: 10 }}>邮件主题</Col>
                <Col span={20}>{subject}</Col>
              </Row>
              <Row type="flex">
                <Col style={{ color: '#5281b6', marginRight: 10 }}>发件人</Col>
                <Col span={20}>
                  <span>
                    {aliasName}
                    {`<${fromName}@${domain}>`}
                  </span>
                </Col>
              </Row>
            </Col>
          </div>
          <div className="preview-title-bar-right">
            <Divider type="vertical" className="full" />
            <Radio.Group
              onChange={(e) => setMode(e.target.value)}
              value={mode}
              buttonStyle="outline"
            >
              <Radio.Button value={TYPE.DESKTOP}>
                <Icon type="desktop" />
              </Radio.Button>
              <Radio.Button value={TYPE.MOBILE}>
                <Icon type="mobile" />
              </Radio.Button>
            </Radio.Group>
          </div>
        </Row>
      </Row>

      <Layout.Content>
        <PreviewEmailContent content={content} mode={mode} />
      </Layout.Content>
    </>
  );
}

export default function PreviewRoot({ params: { id }, router }) {
  const [template] = useTemplate({ id });

  useEffect(() => {
    document.title = '邮件预览';
  }, []);

  return <Preview template={template} onBack={() => router.push('list')} />;
}
