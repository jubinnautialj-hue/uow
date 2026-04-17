import { InputNumber } from '@convertlab/c-design';
import React from 'react';
import AlignSetting from '../settings/AlignSetting';
import BorderSetting from '../settings/BorderSetting';
import ColorPicker from '../settings/ColorPicker';
import { FormItem } from '../settings/ModuleSetting';
import PaddingSetting from '../settings/PaddingSetting';
import { Table, Td } from './Structures';
import { useHTMLEditor } from './useHTMLEditor';

export function LinkButtonSetting() {
  return (
    <>
      <FormItem label="背景色" dataIndex="backgroundColor">
        <ColorPicker />
      </FormItem>
      <FormItem label="圆角" dataIndex="radius">
        <InputNumber />
      </FormItem>
      <FormItem label="对齐" dataIndex="align">
        <AlignSetting />
      </FormItem>
      <FormItem label="按钮边距" dataIndex="padding" firstLineText>
        <PaddingSetting />
      </FormItem>
      <FormItem label="边框" dataIndex="border" firstLineText>
        <BorderSetting />
      </FormItem>
    </>
  );
}
export const linkButtonProps = {
  backgroundColor: '#3b95ff',
  textHtml: '<span style="color:#fff;">按钮</span>',
  radius: 4,
  align: 'center',
  padding: '5px 20px 5px 20px',
  border: {
    border: '0px solid #ffffff',
  },
};

export function LinkButton({ settingProps, onChange, ...props }) {
  const { backgroundColor, textHtml, radius, align, padding, border } = settingProps;

  const editor = useHTMLEditor({
    value: textHtml,
    style: {
      display: 'inline-block',
      backgroundColor,
      radius,
      padding,
      ...border,
      borderRadius: radius,
    },
    onChange: (textHtml) => onChange({ textHtml }),
    ...props,
  });

  return (
    <Table>
      <tr>
        <Td style={{ align }}>{editor}</Td>
      </tr>
    </Table>
  );
}
