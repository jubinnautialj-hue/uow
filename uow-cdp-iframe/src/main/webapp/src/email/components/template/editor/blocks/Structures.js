import { Card, Divider, Radio, Row } from '@convertlab/c-design';
import React, { useContext, useState } from 'react';
import { EditorContext } from '../../TemplateEditor';
import BorderSetting from '../settings/BorderSetting';
import ColorPicker from '../settings/ColorPicker';
import { FormContextProvider, FormItem } from '../settings/ModuleSetting';
import PaddingSetting from '../settings/PaddingSetting';
import { getDragSource } from './Blocks';
import { Content } from './Contents';
import { func } from 'prop-types';

function ColumnSelector({ value, length, onChange }) {
  const options = [];
  if (length === 1) {
    options.push({ id: 0, label: '中' });
  } else if (length === 2) {
    options.push({ id: 0, label: '左' });
    options.push({ id: 1, label: '右' });
  } else if (length === 3) {
    options.push({ id: 0, label: '左' });
    options.push({ id: 1, label: '中' });
    options.push({ id: 2, label: '右' });
  } else if (length === 4) {
    options.push({ id: 0, label: '左' });
    options.push({ id: 1, label: '左中' });
    options.push({ id: 2, label: '右中' });
    options.push({ id: 3, label: '右' });
  }

  return (
    <Radio.Group value={value} onChange={(e) => onChange(e.target.value)}>
      {options.map(({ id, label }) => (
        <Radio.Button value={id}>{label}</Radio.Button>
      ))}
    </Radio.Group>
  );
}

function ColumnSetting({ value: columnSettings, onChange }) {
  const { backgroundColor, padding, border } = columnSettings;
  const onValueChange = (key) => (value) => onChange({ ...columnSettings, [key]: value });
  

  return (
    <>
      <FormItem label="列背景色">
        <ColorPicker value={backgroundColor} onChange={onValueChange('backgroundColor')} />
      </FormItem>
      <FormItem label="边距" firstLineText>
        <Row gutter={[10, 10]}>
          <PaddingSetting value={padding} onChange={onValueChange('padding')} />
        </Row>
      </FormItem>
      <FormItem label="边框" firstLineText>
        <BorderSetting value={border} onChange={onValueChange('border')} />
      </FormItem>
    </>
  );
}

export function StructureSetting(props) {
  const [index, setIndex] = useState(0);
  const columns = props.setting.columns;
  return (
    <FormContextProvider {...props}>
      {columns.length > 1 && (
        <>
          <FormItem label="内容背景色" dataIndex="backgroundColor">
            <ColorPicker />
          </FormItem>
          <FormItem label="设置列">
            <ColumnSelector value={index} length={columns.length} onChange={setIndex} />
          </FormItem>
          <Divider />
        </>
      )}
      <ColumnSetting
        value={columns[index]}
        onChange={(column) =>
          props.onChange({
            columns: columns.map((c, i) => (i === index ? column : c)),
          })
        }
      />
    </FormContextProvider>
  );
}

export const structureProps = {
  backgroundColor: '#fff',
  column: {
    backgroundColor: '#fff',
    padding: '0px',
    border: {
      border: '0px solid #fff',
    },
  },
};

export function Table({ children, style = {}, ...props }) {
  const { align, width, borderWidth = 0, backgroundColor } = style;
  return (
    <table
      role="presentation"
      aria-hidden="true"
      cellSpacing="0"
      cellPadding="0"
      {...props}
      border={borderWidth}
      align={align}
      width={typeof width === 'String' ? (width + '').replace('px', '') : width}
      bgcolor={backgroundColor}
      style={{ ...style, align, width, borderWidth }}
    >
      <tbody>{children}</tbody>
    </table>
  );
}

export function Td({ children, style = {} }) {
  const { backgroundColor, align, height, width, verticalAlign = 'top', fontFamily } = style;
  return (
    <td
      bgcolor={backgroundColor}
      align={align}
      height={height}
      valign={verticalAlign}
      width={typeof width === 'String' ? (width + '').replace('px', '') : width}
      style={{ ...style, backgroundColor, align, height, width, verticalAlign }}
    >
      {fontFamily ? (
        <span style={{ fontFamily: `${fontFamily} !important` }}>{children}</span>
      ) : (
          children
        )}
    </td>
  );
}

export function Structure({ widthList, index, readOnly }) {
  const {
    getSetting,
    data: {
      setting: { width },
      structures,
    },
  } = useContext(EditorContext);

  const { backgroundColor, columns } = getSetting({
    category: 'Structure',
    index,
  });

  const totalWidth = widthList.reduce((pre, current) => pre + current);
  const contents = structures[index].contents;
  return (
    <Table style={{ width, backgroundColor }}>
      <tr>
        {widthList.map((width, colIndex) => {
          const rowProps = columns[colIndex] || {};
          return (
            <Td
              style={{
                width: `${(width * 100) / totalWidth}%`,
                backgroundColor: rowProps.backgroundColor,
                ...rowProps.border,
                padding: rowProps.padding,
              }}
              key={`structure-${index}-${colIndex}`}
            >
              {(contents[colIndex].length ? contents[colIndex] : [null]).map(
                (contentData, rowIndex) => {
                  return (
                    <Content
                      key={`content-${colIndex}-${rowIndex}`}
                      contentData={contentData}
                      sIndex={index}
                      rowIndex={rowIndex}
                      colIndex={colIndex}
                      componentType={contentData?.componentType}
                      readOnly={readOnly}
                    ></Content>
                  );
                }
              )}
            </Td>
          );
        })}
      </tr>
    </Table>
  );
}

const Preview = ({ title, widthList }) => {
  return (
    <Card className="module-editor-selector-item">
      <Row type="flex" justify="center">
        {widthList.map((flex) => (
          <div className="module-editor-selector-item-block" style={{ flex }} />
        ))}
      </Row>
      <div style={{ marginTop: 5, textAlign: 'center' }}>{title}</div>
    </Card>
  );
};

export const DraggableStructure = getDragSource(
  'Structure',
  ['widthList', 'title'],
  ({ widthList, title, isDropped }) => {
    return isDropped ? (
      <Structure widthList={widthList} />
    ) : (
        <Preview widthList={widthList} title={title} />
      );
  }
);
