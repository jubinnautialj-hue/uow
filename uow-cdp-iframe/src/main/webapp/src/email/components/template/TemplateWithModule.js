import { Button, Col, Divider, message, Row, Spin, Steps, Typography, Layout } from '@convertlab/c-design';
import { IconButton } from '@convertlab/uilib';
import React, { useEffect, useRef, useState } from 'react';
import { BackButton } from '../../../floweditorV2/components/BackTitleBar';
import { getContentData } from '../../actions/email';
import { Preview } from '../../containers/Preview';
import BasicSetting from './BasicSetting';
import { saveData } from './EmailTitleBar';
import TemplateEditor from './TemplateEditor';
import './TemplateWithModule.less';
import { leaveConfirmationMessage, useDirty } from './useDirty';
const { Text } = Typography;
const { Step } = Steps;
const STEP = {
  BASIC: 0,
  CONTENT: 1,
};

const LOADING = {
  PREVIEW: 'preview',
  SAVE: 'save',
};

const TWM_CLASS_PREFIX = 'template-with-module';
export default function TemplateWithModule({ campaignData, onBack, template, showDialog, rights }) {
  const { id, externalId, meta, name, content, contentMeta } = template;
  const [loading, setLoading] = useState(false);
  const [dirty, setDirty] = useDirty({ checkDirty });
  // 重置颜色，否侧默认透明度为0
  const data = contentMeta ? JSON.parse(contentMeta) : {
    setting: {
      backgroundColor: '#ffffff',
      fontFamily: 'SimSun, 宋体, sans-serif',
      width: 600,
    },
    structures: [],
    version: 1.79,
  };

  if (data?.setting?.backgroundColor == "transparent") {
    data.setting.backgroundColor = "#ffffff";
  }

  const [htmlData, setHtmlData] = useState({
    content,
    data
  });
  const [currentStep, setCurrentStep] = useState(STEP.BASIC);
  const setting = useRef();
  const editor = useRef();

  function checkDirty() {
    if (dirty) {
      return true;
    }
    if (setting.current?.isDirty()) {
      return true;
    }
  }

  async function onSave(htmlData) {
    const { settings, saveTagAndCampaign } = await setting.current.onSave();

    const { content, links, saveContentTags } = getContentData(htmlData.content, meta.links, name);
    try {
      const result = await saveData(id, {
        ...settings,
        externalId,
        content,
        contentMeta: JSON.stringify(htmlData.data),
        meta: {
          links,
          editorType: 'module',
        },
      });

      setDirty(false);
      await saveContentTags();
      await saveTagAndCampaign(result.id);
      template.id = result.id;

      history.replaceState(
        null,
        null,
        location.href.replace(location.hash, `#/template/id=${result.id}/type=module`)
      );

      message.success('保存成功');
    } catch (e) {
      console.log(e);
    }

    setLoading(false);
  }

  useEffect(() => {
    if (loading) {
      const htmlData = editor.current.onSave();
      setHtmlData(htmlData);
      if (loading === LOADING.SAVE) {
        onSave(htmlData);
      }
    }
  }, [loading]);

  async function onNext() {
    if (!setting.current) {
      return;
    }

    const { settings } = await setting.current.onSave();
    if (!settings) {
      return;
    }

    Object.assign(template, settings);
    setCurrentStep(currentStep + 1);
  }

  if (!htmlData) {
    return null;
  }

  const editorContent = (
    <div
      className={`cl-layout-content-vertical ${TWM_CLASS_PREFIX}`}
      hidden={loading === LOADING.PREVIEW}
    >
      <Row
        type="flex"
        className={`${TWM_CLASS_PREFIX}-title-bar ${TWM_CLASS_PREFIX}-step${currentStep}`}
      >
        <Row type="flex" align="middle" justify="start" className={`${TWM_CLASS_PREFIX}-left`}>
          <BackButton
            text={template.name ? '' : '返回邮件列表'}
            popUp={{
              isValid: () => !checkDirty(),
              onConfirm: onBack,
              placement: 'leftBottom',
              title: leaveConfirmationMessage,
            }}
          />
          {template.name && (
            <>
              <Divider type="vertical" />
              <Text ellipsis title={template.name}>
                {template.name}
              </Text>
            </>
          )}
        </Row>
        <Divider type="vertical" className="full" />
        <div className={`${TWM_CLASS_PREFIX}-center`}>
          <Steps
            current={currentStep}
            progressDot
            onChange={(stepIndex) => {
              if (stepIndex === STEP.CONTENT) {
                onNext();
              } else {
                setCurrentStep(stepIndex);
              }
            }}
          >
            <Step title="设置基础参数" />
            <Step title="编辑内容" />
          </Steps>
        </div>
        <Divider type="vertical" className="full" />
        <Row
          type="flex"
          align="middle"
          justify="space-around"
          className={`${TWM_CLASS_PREFIX}-right`}
        >
          {[
            {
              icon: 'eye-o',
              text: '预览',
              onClick: () => setLoading(LOADING.PREVIEW),
              disabled: loading,
            },
            {
              icon: 'save',
              text: '保存',
              onClick: () => setLoading(LOADING.SAVE),
              disabled: loading,
            },
          ].map((btn) => (
            <IconButton {...btn} both />
          ))}
        </Row>
      </Row>
      <div className="cl-layout-content" hidden={currentStep !== STEP.BASIC}>
        <Row className="cl-layout-page">
          <Row type="flex" justify="center">
            <Col span={20} className="cl-panel">
              <BasicSetting
                buttons={currentStep === STEP.BASIC && [
                  <Button onClick={onBack}>取消</Button>,
                  <Button type="primary" onClick={onNext}>
                    下一步
                    </Button>
                ]
                }
                className="cl-panel-body"
                template={template}
                campaignData={campaignData}
                wrappedComponentRef={setting}
              />
              {/* <Row type="flex" justify="center" className="cl-panel-footer">
                {currentStep === STEP.BASIC && (
                  <>
                    <Button onClick={onBack}>取消</Button>
                    <Button type="primary" onClick={onNext}>
                      下一步
                    </Button>
                  </>
                )}
              </Row> */}
            </Col>
          </Row>
        </Row>
      </div>
      <div className="cl-layout-content" hidden={currentStep !== STEP.CONTENT}>
        <TemplateEditor
          ref={editor}
          classPrefix={TWM_CLASS_PREFIX}
          onChange={(content, data) => setHtmlData({ content, data })}
          setDirty={setDirty}
          readOnly={loading}
          data={htmlData.data}
          template={template}
          showDialog={showDialog}
          rights={rights}
        />
      </div>
    </div>
  );
  return (
    <Layout.Content style={{ padding: 0 }}>
      {loading === LOADING.PREVIEW && (
        <Preview
          template={{ ...template, content: htmlData.content }}
          onBack={() => setLoading(false)}
        />
      )}
      <Spin wrapperClassName="cl-layout-content-vertical" spinning={loading === LOADING.SAVE}>
        {editorContent}
      </Spin>
    </Layout.Content>
  );
}
