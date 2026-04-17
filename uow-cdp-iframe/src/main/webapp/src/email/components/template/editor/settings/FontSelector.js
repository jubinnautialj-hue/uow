import React from 'react';
import { Select } from '@convertlab/c-design';

const FontOptions = [
  {
    label: 'Arial',
    id: 'Arial, Helvetica, sans-serif',
  },
  {
    label: 'Comic Sans MS',
    id: 'Comic Sans MS, cursive',
  },
  {
    label: 'Courier New',
    id: 'Courier New, Courier, monospace',
  },
  {
    label: 'Georgia',
    id: 'Georgia, serif',
  },
  {
    label: 'Lucida Sans Unicode',
    id: 'Lucida Sans Unicode, Lucida Grande, sans-serif',
  },
  {
    label: 'Tahoma',
    id: 'Tahoma, Geneva, sans-serif',
  },
  {
    label: 'Times New Roman',
    id: 'Times New Roman, Times, serif',
  },
  {
    label: 'Trebuchet MS',
    id: 'Trebuchet MS, Helvetica, sans-serif',
  },
  {
    label: 'Verdana',
    id: 'Verdana, Geneva, sans-serif',
  },
  {
    label: '宋体',
    id: 'SimSun, 宋体, sans-serif',
  },
  {
    label: '黑体',
    id: 'SimHei, 黑体, sans-serif',
  },
  {
    label: '楷体',
    id: 'KaiTi, 楷体, sans-serif',
  },
  {
    label: '幼圆',
    id: 'YouYuan, 幼圆, sans-serif',
  },
  {
    label: '微软雅黑',
    id: "'Microsoft YaHei', 微软雅黑, sans-serif",
  },
];
export default function FontSelector({ className, value, onChange }) {
  return (
    <Select
      className={className}
      style={{ width: 160 }}
      value={value}
      options={FontOptions}
      onChange={onChange}
    >
      {FontOptions.map(({ id, label }) => (
        <Select.Option value={id} title={label}>
          {label}
        </Select.Option>
      ))}
    </Select>
  );
}
