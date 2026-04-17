import React, { useState, useEffect } from 'react';
import { Row, Alert, Button } from '@convertlab/c-design';
import { ChromePicker } from 'react-color';
import './ColorPicker.less';
export default function ColorPicker({ value, onChange }) {
  const [visible, setVisible] = useState(false);
  useEffect(() => {
    if (visible) {
      const listener = (e) => {
        let dom = e.target;
        while (dom && dom.tagName !== 'BODY') {
          if (dom.classList.contains('chrome-picker')) {
            return;
          }
          dom = dom.parentElement;
        }

        setVisible(false);
      };
      document.addEventListener('click', listener, true);
      return () => document.removeEventListener('click', listener, true);
    }
  }, [visible]);

  return (
    <>
      <Row
        className="module-color-picker"
        type="flex"
        align="middle"
        onClick={() => setVisible(true)}
      >
        <div
          className="module-color-picker-placeholder"
          style={{
            backgroundColor: value,
          }}
        />
        {(value && value.indexOf('rgba') === 0) && (
          <Button
            icon="warning"
            type="link"
            danger
            size="small"
            tooltip={<Alert type="warning" showIcon message="部分邮件客户端不支持透明色" />}
          />
        )}
      </Row>
      {visible && (
        <div className="module-color-picker-chooser">
          <ChromePicker
            onChange={(color) => {
              const { r, g, b, a } = color.rgb;
              console.log(color)
              if (a === 0) {
                onChange('transparent');
              } else {
                if (a !== 1) {
                  onChange(`rgba(${r},${g},${b},${a})`);
                } else {
                  onChange(color.hex);
                }
              }
            }}
            color={value}
          />
        </div>
      )}
    </>
  );
}
