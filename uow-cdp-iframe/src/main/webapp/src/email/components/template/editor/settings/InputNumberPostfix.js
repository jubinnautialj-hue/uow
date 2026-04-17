import React from 'react';
import { InputNumber } from '@convertlab/c-design';
export default function InputNumberPostfix({ value, onChange, postfix = 'px', ...props }) {
  return (
    <>
      <InputNumber
        className="-line-start"
        style={{ width: 70 }}
        value={value == '' || value == null ? value : parseInt(value)}
        onChange={(value) => {
          onChange(value == '' || value == null ? value : `${value}${postfix}`);
        }}
        {...props}
      />
      {` ${postfix}`}
    </>
  );
}
