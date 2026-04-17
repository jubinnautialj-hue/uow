import { Radio, Row } from '@convertlab/c-design';
import React, { useState } from 'react';
import { DraggableContent } from './blocks/Contents';
import { DraggableStructure } from './blocks/Structures';
import './ModuleSelector.less';

export const TYPE = {
  STRUCTURE: 'Structure',
  CONTENT: 'Content',
};

const contentDefs = {
  Image: {
    title: '图片',
    icon: 'picture',
  },
  Text: {
    title: '文字',
    icon: 'font-size',
  },
  LinkButton: {
    title: '按钮',
    icon: 'play-square',
  },
  EmailDivider: {
    title: '分隔线',
    icon: 'vertical-align-middle',
  },
  Social: {
    title: '社交媒体',
    icon: 'cl:weixin',
  },
};

const structures = [
  {
    title: '单栏',
    widthList: [1],
  },
  {
    title: '两栏 1:1',
    widthList: [1, 1],
  },
  {
    title: '两栏 1:2',
    widthList: [1, 2],
  },
  {
    title: '两栏 2:1',
    widthList: [2, 1],
  },
  {
    title: '三栏',
    widthList: [1, 1, 1],
  },
  {
    title: '四栏',
    widthList: [1, 1, 1, 1],
  },
];

const classPrefix = 'module-editor-selector';
export default function ModuleSelector({ className }) {
  const [type, setType] = useState(TYPE.STRUCTURE);

  return (
    <div className={`${className} ${classPrefix}`}>
      <Radio.Group value={type} onChange={(e) => setType(e.target.value)} buttonStyle="solid">
        <Radio.Button value={TYPE.STRUCTURE}>结构</Radio.Button>
        <Radio.Button value={TYPE.CONTENT}>内容</Radio.Button>
      </Radio.Group>
      <Row type="flex" justify="space-around" className={`${classPrefix}-items`}>
        {type === TYPE.STRUCTURE &&
          structures.map((structure, index) => (
            <DraggableStructure key={index} index={index} {...structure} />
          ))}
        {type === TYPE.CONTENT &&
          Object.entries(contentDefs).map(([componentType, props]) => (
            <DraggableContent key={componentType} {...props} componentType={componentType} />
          ))}
      </Row>
    </div>
  );
}
