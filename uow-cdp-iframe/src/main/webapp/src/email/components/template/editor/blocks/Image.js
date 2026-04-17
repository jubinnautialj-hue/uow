import { dialog } from '@convertlab/ui-common';
import { Button, Icon, Input } from '@convertlab/c-design';
import React, { useState } from 'react';
import AlignSetting from '../settings/AlignSetting';
import InputNumberPostfix from '../settings/InputNumberPostfix';
import { FormItem } from '../settings/ModuleSetting';
import { Table, Td } from './Structures';
const SelectImageDialog = dialog.SelectImageDialog;
const LinkSetting = dialog.LinkSetting;

function SelectImageButton({ onChange, maxWidth, currentSetting }) {
  const [showSelector, setShowSelector] = useState(false);

  return (
    <>
      <Button type="primary" onClick={() => setShowSelector(true)}>
        选择图片
      </Button>
      {showSelector && (
        <SelectImageDialog
          onImgSelect={(imageUrl, { element }) => {
            const { naturalWidth, naturalHeight } = element;
            const { width, height } = currentSetting;
            if (width || height) {
              onChange({ imageUrl });
            } else if (maxWidth < naturalWidth) {
              onChange({
                imageUrl,
                width: maxWidth,
              });
            } else {
              onChange({
                imageUrl,
                width: naturalWidth,
                height: naturalHeight,
              });
            }
          }}
          onClose={() => setShowSelector(false)}
        />
      )}
    </>
  );
}

function ImageEditor({ value, ...props }) {
  return (
    <>
      <div>
        {value ? <img src={value} style={{ width: 100, height: 100 }} /> : <Icon type="picture" />}
      </div>
      <SelectImageButton {...props} />
    </>
  );
}

export function ImageSetting({ setting, onChange, globalSetting }) {
  return (
    <>
      <FormItem label="图片链接" dataIndex="imageUrl" firstLineText>
        <ImageEditor maxWidth={globalSetting.width} currentSetting={setting} onChange={onChange} />
      </FormItem>
      <FormItem label="宽度" dataIndex="width">
        <InputNumberPostfix />
      </FormItem>
      <FormItem label="高度" dataIndex="height">
        <InputNumberPostfix />
      </FormItem>
      <FormItem label="跳转链接" dataIndex="redirectUrl">
        <LinkSetting className="-line" />
      </FormItem>
      <FormItem label="对齐" dataIndex="align">
        <AlignSetting />
      </FormItem>
      <FormItem label="默认显示文字" dataIndex="alt">
        <Input />
      </FormItem>
    </>
  );
}

export const imageProps = {
  align: 'center',
};

export function Image({ settingProps, readOnly, globalSetting, onChange }) {
  const { imageUrl, align, height, width, redirectUrl, alt } = settingProps;
  if (imageUrl) {
    return (
      <Table style={{ width, pointerEvents: readOnly ? undefined : 'none' }}>
        <tr>
          <Td style={{ height, align }}>
            <a style={{ width, height }} href={redirectUrl}>
              <img
                src={imageUrl}
                alt={alt}
                aria-hidden="true"
                width={width}
                height={height}
                style={{ verticalAlign: 'top', width, height }}
              />
            </a>
          </Td>
        </tr>
      </Table>
    );
  } else if (readOnly) {
    return null;
  }

  return (
    <SelectImageButton
      maxWidth={globalSetting.width}
      currentSetting={settingProps}
      onChange={onChange}
    />
  );
}
