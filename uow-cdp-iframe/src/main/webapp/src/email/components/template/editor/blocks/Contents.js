import { Card, Icon, Row, Divider, Form } from '@convertlab/c-design';
import _ from 'lodash';
import React, { useContext } from 'react';
import { EditorContext } from '../../TemplateEditor';
import Block from './Blocks';

import { FormContextProvider, FormItem } from '../settings/ModuleSetting';
import { Text, textProps, TextSetting } from './Text';
import { Table, Td } from './Structures';
import { emailDividerProps, EmailDividerSetting, EmailDivider } from './EmailDivider';
import { imageProps, ImageSetting, Image } from './Image';
import { linkButtonProps, LinkButtonSetting, LinkButton } from './LinkButton';
import { socialProps, SocialSetting, Social } from './Social';
import PaddingSetting from '../settings/PaddingSetting';
import { getDragSource } from './Blocks';

const Preview = ({ title, icon }) => {
  return (
    <Card className="module-editor-selector-item">
      <Row type="flex" justify="center">
        <Icon type={icon} style={{ fontSize: 30 }} />
      </Row>
      <div style={{ marginTop: 5, textAlign: 'center' }}>{title}</div>
    </Card>
  );
};

const ContentMap = {
  Image: Image,
  Text: Text,
  LinkButton: LinkButton,
  EmailDivider: EmailDivider,
  Social: Social,
};

export const DraggableContent = getDragSource(
  'Content',
  ['componentType'],
  ({ title, icon, componentType, isDropped }) => {
    const Comp = ContentMap[componentType];
    return isDropped ? <Comp /> : <Preview title={title} icon={icon} />;
  }
);

for (const [name, content] of Object.entries(ContentMap)) {
  content.componentType = name;
}

const SettingMap = {
  Image: ImageSetting,
  // Text: TextSetting,
  LinkButton: LinkButtonSetting,
  EmailDivider: EmailDividerSetting,
  Social: SocialSetting,
};

export const contentProps = {
  Image: imageProps,
  Text: textProps,
  LinkButton: linkButtonProps,
  EmailDivider: emailDividerProps,
  Social: socialProps,
};

Object.values(contentProps).forEach((contentProp) => (contentProp.contentPadding = '5px'));

export function ContentSetting({ componentType, ...props }) {
  const ContentSettings = SettingMap[componentType];
  const { contentPadding = '0px' } = props.setting;
  const onValueChange = (key) => (value) => {
    console.log('key', value);
    props.onChange({ ...props.setting, [key]: value });
  };
  return (
    <FormContextProvider {...props}>
      <Form style={{ alignItems: 'unset' }} layout="vertical">
        {ContentSettings && (
          <>
            <ContentSettings {...props} />
            <Divider />
          </>
        )}
        <FormItem label="内容边距" dataIndex="contentPadding" firstLineText>
          <PaddingSetting value={contentPadding} onChange={onValueChange('contentPadding')} />
        </FormItem>
      </Form>
    </FormContextProvider>
  );
}

export function Content({ componentType, sIndex, rowIndex, colIndex, readOnly }) {
  const { setSetting, getSetting, current, data } = useContext(EditorContext);

  const isFocus =
    current.category === 'Content' &&
    sIndex === current.index &&
    rowIndex === current?.row &&
    colIndex === current?.col;

  let content;
  const style = { width: '100%' };
  if (componentType) {
    const Comp = ContentMap[componentType];
    const settingProps = getSetting({
      category: 'Content',
      index: sIndex,
      row: rowIndex,
      col: colIndex,
    });

    style.align = settingProps.align;
    style.padding = settingProps.contentPadding;

    content = (
      <Table
        style={{
          width: style.width,
          maxWidth: '100%',
        }}
      >
        <tr>
          <Td style={{ align: style.align, padding: style.padding }}>
            <Comp
              readOnly={readOnly}
              onChange={(setting) => {
                setSetting({
                  category: 'Content',
                  index: sIndex,
                  row: rowIndex,
                  col: colIndex,
                  setting,
                });
              }}
              isFocus={isFocus}
              settingProps={settingProps}
              globalSetting={data.setting}
            />
          </Td>
        </tr>
      </Table>
    );
  }

  return (
    <Block
      style={{ width: style.width }}
      readOnly={readOnly}
      category="Content"
      isFocus={isFocus}
      content={content}
      position={{ index: sIndex, row: rowIndex, col: colIndex }}
    />
  );
}
