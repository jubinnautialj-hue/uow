import { Radio, Icon } from '@convertlab/c-design';
import React from 'react';
export default function AlignSetting({ value, onChange }) {
  return (
    <Radio.Group value={value} onChange={(e) => onChange(e.target.value)} buttonStyle="solid">
      {['left', 'center', 'right'].map((type) => (
        <Radio.Button value={type} style={{ width:"33%" }}>
          <Icon type={`align-${type}`} />
        </Radio.Button>
      ))}
    </Radio.Group>
  );
}
