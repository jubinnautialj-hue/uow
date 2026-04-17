import { ContentTagSelector, service, util, dialog } from '@convertlab/ui-common';
import { Form, Input, Radio, Row, Col, Icon, Select, Card } from '@convertlab/c-design';
import React, { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react';
import { queryChannels } from '../../actions/email';
import './BasicSetting.less';
import CampaignSelector from './CampaignSelector';
import { RegExps } from '../../constants';

const InsertVariableDialog = dialog.InsertVariableDialog;
const TagService = service.user.tag;
const {
  insertText,
  validation: { isValidEmail },
} = util;

const { TextArea } = Input;
const checkFromName = (_, value, callback) => {
  if (!value) {
    callback('发件人不能为空!');
  } else if (/^[A-Za-z0-9]+$/.test(value) == false) {
    callback('只能使用英文字母和数字');
  } else {
    callback();
  }
};

const checkReplyTo = (_, value, callback) => {
  if (value) {
    const addresses = value
      .trim()
      .split('\n')
      .map((address) => address.trim())
      .filter((a) => a);
    if (addresses.length > 3) {
      callback('最多填写3个回复地址');
    } else if (addresses.find((address) => !isValidEmail(address))) {
      callback('回复地址必须为有效的邮件地址');
    } else {
      callback();
    }
  } else {
    callback();
  }
};
const checkSubject = (_, value, callback) => {
  if (value) {
    const matches = value.match(RegExps.notShortLink);
    if (matches) {
      for (const match of matches) {
        value = value.replace(match, '');
      }

      if (!value) {
        callback('属性变量有可能为空');
      }
    }

    callback();
  } else {
    callback('邮件主题不能为空');
  }
};

const Setting = forwardRef(function BasicSetting(props, ref) {
  const {
    form: { getFieldDecorator, setFieldsValue, getFieldsValue, validateFields },
    template,
    campaignData,
    className,
    buttons
  } = props;
  const [emailChannels] = useEmailChannels([]);
  const [showVariableSetting, setShowVariableSetting] = useState(false);
  const initTags = useRef();
  const campaignSelector = useRef();
  const subjectDom = useRef();

  useEffect(() => {
    if (emailChannels.length > 0 && !template.channelId) {
      const { channelId } = emailChannels[0];
      setFieldsValue({ channelId });
    }
  }, [emailChannels]);

  function getSettingsData(data) {
    const { aliasName, fromName, subject, name, replyTo, type, channelId } = data;
    return {
      name,
      subject,
      fromName,
      aliasName,
      replyTo: replyTo
        ?.split('\n')
        .map((address) => address.trim())
        .filter((a) => a)
        .join(';'),
      channelId: channelId ? parseInt(channelId) : null,
      type,
    };
  }

  useImperativeHandle(ref, () => ({
    onSave: async () => {
      try {
        const values = await validateFields();

        return {
          settings: getSettingsData(values),
          saveTagAndCampaign: async (id) => {
            await Promise.all([
              campaignSelector.current.saveCampaign(id),
              saveTags(id, values.tags, values.name),
            ]);
          },
        };
      } catch (e) {
        console.log(e);
      }
      return {};
    },
    isDirty() {
      const data = getFieldsValue();
      if (initTags.current?.sort().join(',') !== data.tags?.sort().join(',')) {
        return true;
      }

      if (campaignSelector.current?.isDirty()) {
        return true;
      }

      const initData = getSettingsData(template);
      const currentData = getSettingsData(data);
      for (const [key, value] of Object.entries(initData)) {
        if (currentData[key] !== value) {
          return true;
        }
      }

      return false;
    },
  }));

  async function saveTags(id, tags, name) {
    if (!tags?.length) {
      return;
    }
    TagService.saveContentTagMaps({
      type: 'email_opened',
      contentId: id,
      contentName: name,
      tags: tags,
    });
  }

  async function getTags(id) {
    if (!id) {
      return;
    }
    const data = {
      type: 'email_opened',
      contentId: id,
    };

    const res = await TagService.getContentTagByContent(data);
    initTags.current = res || [];
    setFieldsValue({ tags: initTags.current });
  }

  useEffect(() => {
    getTags(template.id);
  }, []);

  return (
    <Card actions={buttons} type="actions-center" style={props.style}>
      <Row className={`basic-setting ${className}`}>
        <Form labelCol={{ span: 6 }} wrapperCol={{ span: 18 }}>
          <Form.Item label="邮件名称">
            {getFieldDecorator('name', {
              initialValue: template.name,
              rules: [
                { required: true, message: '邮件名称不能为空' },
                { max: 30, message: '邮件名称最多30个字符' },
              ],
            })(<Input placeholder="系统内部标识，用以区分不同的邮件" />)}
          </Form.Item>
          <Form.Item label="邮件类型">
            {getFieldDecorator('type', {
              initialValue: template.type,
              rules: [{ required: true }],
            })(
              <Radio.Group>
                <Radio value="notify">通知类</Radio>
                <Radio value="market">营销类</Radio>
              </Radio.Group>
            )}
          </Form.Item>
          <Form.Item label="关联营销活动" className="cl-form-item-first-line-input">
            <CampaignSelector
              {...campaignData}
              contentId={template.id}
              contentType="email"
              ref={campaignSelector}
            />
          </Form.Item>
          <Form.Item label="选择内容标签" className="cl-form-item-first-line-input">
            {getFieldDecorator('tags')(<ContentTagSelector />)}
          </Form.Item>
          <Form.Item label="邮件主题">
            {getFieldDecorator('subject', {
              initialValue: template.subject,
              rules: [{ required: true, validator: checkSubject }],
            })(
              <Input
                ref={subjectDom}
                addonAfter={<Icon type="user" onClick={setShowVariableSetting} />}
              />
            )}
          </Form.Item>
          <Form.Item label="发件人显示名">
            {getFieldDecorator('aliasName', {
              initialValue: template.aliasName,
              rules: [{ required: true, message: '发件人显示名不能为空' }],
            })(<Input />)}
          </Form.Item>
          <Form.Item label="发件人" className="cl-form-item-first-line-input">
            <Row type="flex" align="middle" gutter={[5]}>
              <Col style={{ width: 140, flex: 1, flexShrink: 0 }}>
                {getFieldDecorator('fromName', {
                  initialValue: template.fromName,
                  rules: [{ required: true, validator: checkFromName }],
                })(<Input className="-line-start"/>)}
              </Col>
              <Col> @</Col>
              <Col style={{ width: 150, flex: 1, flexShrink: 0 }}>
                {getFieldDecorator('channelId', {
                  initialValue: template.channelId,
                  rules: [{ required: true, message: '发件人域名不能为空' }],
                })(
                  <Select className="-line-start">
                    {emailChannels?.map(({ id, domainName }) => (
                      <Select.Option title={domainName} value={id}>
                        {domainName}
                      </Select.Option>
                    ))}
                  </Select>
                )}
              </Col>
            </Row>
          </Form.Item>
          <Form.Item label="回复地址" extra={`不填写则将直接回复至"发件人"`} >
            {getFieldDecorator('replyTo', {
              initialValue: template.replyTo?.split(';').join('\n'),
              rules: [{ validator: checkReplyTo }],
            })(<TextArea autosize={{ minRows: 3 }} placeholder="多个地址请换行分隔，至多填写3个" />)}
          </Form.Item>
        </Form>

        {showVariableSetting && (
          <InsertVariableDialog
            enabledTypes={['customer']}
            insert={(text) => {
              insertText(text, subjectDom.current?.input, (subject) => {
                setFieldsValue({ subject });
              });
            }}
            onClose={() => setShowVariableSetting(false)}
          />
        )}
      </Row>
    </Card>
  );
});

export default Form.create()(Setting);

export function useEmailChannels() {
  const [emailChannels, setEmailChannels] = useState([]);
  async function getChannels() {
    const emailChannels = await queryChannels();
    setEmailChannels(emailChannels);
  }

  useEffect(() => {
    getChannels();
  }, []);
  return [emailChannels, setEmailChannels];
}
