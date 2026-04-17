import React from 'react';
import AlignSetting from '../settings/AlignSetting';
import ColorPicker from '../settings/ColorPicker';
import InputNumberPostfix from '../settings/InputNumberPostfix';
import { FormItem } from '../settings/ModuleSetting';
import { Table, Td } from './Structures';

export function EmailDividerSetting() {
  return (
    <>
      <FormItem label="粗细" dataIndex="height">
        <InputNumberPostfix min={1} />
      </FormItem>
      <FormItem label="线宽" dataIndex="width">
        <InputNumberPostfix postfix="%" min={1} max={100} />
      </FormItem>
      <FormItem label="颜色" dataIndex="color">
        <ColorPicker />
      </FormItem>
      <FormItem label="对齐" dataIndex="align">
        <AlignSetting />
      </FormItem>
    </>
  );
}

export const emailDividerProps = {
  height: 1,
  color: '#bbbbbb',
  width: '100%',
  align: 'center',
};

export function EmailDivider({ settingProps }) {
  const { height, color, width, align } = settingProps;

  return (
    <Table style={{ align, width }}>
      <tr>
        <Td>
          <div
            style={{
              height,
              backgroundColor: color,
              align,
            }}
          ></div>
        </Td>
      </tr>
    </Table>
  );
}
