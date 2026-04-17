import { Card, Divider, Input, InputNumber, Row, Select, Form, Button } from '@convertlab/c-design';
import React from 'react';
import { DndProvider } from 'react-dnd';
import { HTML5Backend } from 'react-dnd-html5-backend';
import AlignSetting from '../settings/AlignSetting';
import { FormItem } from '../settings/ModuleSetting';
import { getDragSource, getDropTarget, Line } from './Blocks';
import './Social.less';
import { Table, Td } from './Structures';

const ImageTypes = ['ROUND', 'SQUARE', 'BLACK'];

const MEDIA_IMAGE_MAP = {
  WEIBO: {
    name: '微博',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/986410ec2676470fa05b1a6fb15a6a61',
      SQUARE: 'https://cdn.convertlab.com/image/31ff3163e15a40a4a9b44e0080fa0d7b',
      BLACK: 'https://cdn.convertlab.com/image/c9a8b19773424aaf9ffa729b6231f2e1',
    },
  },
  // TENCENT: {
  //   name: 'QQ',
  //   url: '',
  //   image: {
  //     ORIGIN: 'http://app2.mailpanda.com/js/pandaEdit/socialskin/circle-color/qq.png',
  //   },
  // },
  TMALL: {
    name: '天猫',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/5d83947226e04f8895cb396affbee444',
      SQUARE: 'https://cdn.convertlab.com/image/f59f01f42a9347e0b44899de8b7de641',
      BLACK: 'https://cdn.convertlab.com/image/c1a811f121a246798cef8090a20a3879',
    },
  },
  // TAOBAO: {
  //   name: '淘宝',
  //   url: '',
  //   image: {
  //     ORIGIN: 'http://app2.mailpanda.com/js/pandaEdit/socialskin/circle-color/taobao.png',
  //   },
  // },
  WECHAT: {
    name: '微信',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/e4e68390b52c4b3eac7737293140a8ae',
      SQUARE: 'https://cdn.convertlab.com/image/9b5ba02bba3e45bdba3be2c95d5a83c0',
      BLACK: 'https://cdn.convertlab.com/image/162f1f596e454fef988ee839c648f60b',
    },
  },
  DOUBAN: {
    name: '豆瓣',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/eb6579803af94a9c996cadb22bb8afdc',
      SQUARE: 'https://cdn.convertlab.com/image/e914425fc0b2483f945470d18c73ef85',
      BLACK: 'https://cdn.convertlab.com/image/efa4ba0fb7d44a848f01c60af9ec0e52',
    },
  },
  Facebook: {
    name: 'Facebook',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/0b8b6842a41e4b82aca127af7a0f97a3',
      SQUARE: 'https://cdn.convertlab.com/image/ff4b6d015ded4ea78a53efd1fade1895',
      BLACK: 'https://cdn.convertlab.com/image/8ba691dae74342b9bff96b3c9fef67f9',
    },
  },
  Instagram: {
    name: 'Instagram',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/7614b6fd736c42bb9f6b8fa68c503ae3',
      SQUARE: 'https://cdn.convertlab.com/image/8e9092fedad54eb0a46299535a313125',
      BLACK: 'https://cdn.convertlab.com/image/c0da71c2d55444c6838a7ec06cbbeb47',
    },
  },
  YouTube: {
    name: 'YouTube',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/1ba4b794c77446a7b8ae345855749952',
      SQUARE: 'https://cdn.convertlab.com/image/84ca94b95eec4b55b23fba3de822ebf9',
      BLACK: 'https://cdn.convertlab.com/image/ed4628db912144ddb8363f12ea072b7d',
    },
  },
  Twitter: {
    name: 'Twitter',
    url: '',
    image: {
      ROUND: 'https://cdn.convertlab.com/image/458b302db0d54345adc27a1d87cb6317',
      SQUARE: 'https://cdn.convertlab.com/image/751dbed5c120490fbd2f11983ccfbfe0',
      BLACK: 'https://cdn.convertlab.com/image/c640215a14704db2af877edc9667192a',
    },
  },
};

const mediaOptions = [];
for (const [id, option] of Object.entries(MEDIA_IMAGE_MAP)) {
  option.typeName = option.name;
  option.id = id;
  option.imageType = ImageTypes[0];
  mediaOptions.push(option);
}

function MediaEditor({ value, onChange, onDelete }) {
  const { typeName, url, name, image, imageType } = value;

  return (
    <Card
      title={
        <Row type="flex" align="middle">
          <img src={image[imageType]} />
          {typeName}
        </Row>
      }
      extra={<Button icon="close" danger type="link" onClick={onDelete} />}
      className="media-setting"
    >
      <Form.Item label="链接">
        <Input defaultValue={url} onChange={(e) => onChange({ url: e.target.value })} />
      </Form.Item>
      <Form.Item label="名称">
        <Input defaultValue={name} onChange={(e) => onChange({ name: e.target.value })} />
      </Form.Item>
    </Card>
  );
}

function MediaListEditor({ value, onChange }) {
  const category = 'Media';
  const DropLine = getDropTarget(category, Line);
  const DraggableMediaEditor = getDragSource(category, ['from'], MediaEditor);

  const onDrop = (to) => ({ from }) => {
    const index = to > from ? to : to + 1;
    const medias = value.splice(from, 1);
    value.splice(index, 0, medias[0]);
    onChange([...value]);
  };

  return (
    <>
      <Form.Item label="品牌列表">
        <DndProvider backend={HTML5Backend}>
          <Row>
            {value.map((media, i) => {
              return (
                <div style={{ position: 'relative' }} key={media.id}>
                  <DraggableMediaEditor
                    from={i}
                    value={media}
                    onChange={(props) =>
                      value.map((m) => (m.id == media.id ? Object.assign(m, props) : m))
                    }
                    onDelete={() => onChange(value.filter((b) => b.id !== media.id))}
                  />
                  <DropLine onDrop={onDrop(i)} type="after" />
                </div>
              );
            })}
          </Row>
        </DndProvider>
      </Form.Item>
      <Form.Item label="新增">
        <Select
          optionLabelKey="typeName"
          onChange={(id) => onChange(value.concat({ ...MEDIA_IMAGE_MAP[id] }))}
          placeholder="选择社交"
          style={{ width: '80%' }}
        >
          {mediaOptions
            .filter((o) => !value.find((m) => m.id === o.id))
            .map(({ typeName, id }) => (
              <Select.Option value={id}>{typeName}</Select.Option>
            ))}
        </Select>
      </Form.Item>
      <Form.Item label="风格">
        <Select
          placeholder="选择风格"
          value={value[0]?.imageType}
          onChange={(imageType) => onChange(value.map((media) => ({ ...media, imageType })))}
          style={{ width: '80%' }}
          optionLabelProp="label"
        >
          {ImageTypes.map((type) => {
            const label = (
              <Row type="flex" align="middle" style={{ height: 26 }}>
                {mediaOptions.slice(0, 4).map(({ image }) => (
                  <img style={{ height: '1em', marginRight: 5 }} src={image[type]} />
                ))}
              </Row>
            );
            return (
              <Select.Option value={type} label={label}>
                {label}
              </Select.Option>
            );
          })}
        </Select>
      </Form.Item>
    </>
  );
}

export function SocialSetting() {
  return (
    <>
      <FormItem dataIndex="mediaTypes">
        <MediaListEditor />
      </FormItem>
      <Divider />
      <FormItem label="间距" dataIndex="gutter">
        <InputNumber />
      </FormItem>
      <FormItem label="图标大小" dataIndex="size">
        <InputNumber />
      </FormItem>
      <FormItem label="对齐" dataIndex="align">
        <AlignSetting />
      </FormItem>
    </>
  );
}

export const socialProps = {
  mediaTypes: ['TMALL', 'WECHAT', 'WEIBO'].map((id) => ({ ...MEDIA_IMAGE_MAP[id] })),
  gutter: 5,
  size: 32,
  align: 'center',
};

export function Social({ settingProps, readOnly }) {
  const { mediaTypes, gutter, size, align } = settingProps;
  return (
    <Table>
      <tr>
        <Td style={{ align, pointerEvents: readOnly ? undefined : 'none' }}>
          {mediaTypes.map(({ url, image, imageType, name }, i) => (
            <a
              href={url}
              target="_blank"
              style={{
                marginRight: i === mediaTypes.length - 1 ? gutter / 2 : gutter,
                marginLeft: i === 0 ? gutter / 2 : 0,
              }}
              title={name || ''}
            >
              <img
                src={image[imageType]}
                width={size}
                height={size}
                style={{ width: size, height: size, objectFit: 'contain' }}
              />
            </a>
          ))}
        </Td>
      </tr>
    </Table>
  );
}
