/**
 * Created by huangling on 26/9/2017.
 */

import { Card, Layout, message, Row } from '@convertlab/c-design';
import React, { useRef, useState } from 'react';
import { getContentData } from '../../actions/email';
import BasicSetting from './BasicSetting';
import EmailTitleBar, { saveData } from './EmailTitleBar';
import HTMLEditor from './HTMLEditor';
import { useDirty } from './useDirty';

export default function TemplateWithHTML({ template, onBack, campaignData, showDialog, rights }) {
  const {
    id,
    externalId,
    aliasName = 'XXXX',
    fromName = 'xxxx',
    subject = 'XXXX',
    domainName = 'xxxx.com',
    content,
    name,
    meta,
  } = template;
  const [loading, setLoading] = useState(false);
  const [dirty, setDirty] = useDirty({ checkDirty });
  const [html, setHtml] = useState(content);

  const setting = useRef();

  function checkDirty() {
    if (dirty) {
      return true;
    }
    return setting.current?.isDirty();
  }

  async function onSave() {
    if (!setting.current || loading) {
      return;
    }

    const { settings, saveTagAndCampaign } = await setting.current.onSave();
    if (!settings) {
      return;
    }

    const { content, links, saveContentTags } = getContentData(html, meta?.links, settings.name);

    setLoading(true);

    try {
      const result = await saveData(id, {
        ...settings,
        externalId,
        content: content,
        meta: {
          links,
          editorType: 'html',
        },
      });

      setDirty(false);
      await saveContentTags();
      await saveTagAndCampaign(result.id);

      message.success('保存成功', 2, onBack);
    } catch (e) {}

    setLoading(false);
  }

  return (
    <Layout>
      <Layout.Header style={{ zIndex: 1 }}>
        <EmailTitleBar
          template={template}
          loading={loading}
          onBack={onBack}
          onSave={onSave}
          isDirty={checkDirty}
        />
      </Layout.Header>
      <Layout>
        <Layout.Sider width={460} slideable={false} collapsible={false}>
          <BasicSetting
            style={{ border: 'none', boxShadow: 'unset' }}
            template={template}
            campaignData={campaignData}
            wrappedComponentRef={setting}
          />
        </Layout.Sider>

        <Layout.Content>
          <Card>
            <Row>
              邮件主题：<strong>{subject}</strong>
            </Row>
            <Row>
              发件人: <strong>{`${aliasName}<${fromName}@${domainName}>`}</strong>
            </Row>
          </Card>
          <HTMLEditor
            showDialog={showDialog}
            rights={rights}
            content={content}
            name={name}
            links={meta.links}
            onChange={(html) => {
              setHtml(html);
              setDirty(true);
            }}
          />
        </Layout.Content>
      </Layout>
    </Layout>
  );
}
